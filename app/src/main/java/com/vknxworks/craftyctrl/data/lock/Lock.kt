package com.vknxworks.craftyctrl.data.lock

import android.content.Context
import android.os.SystemClock
import com.vknxworks.craftyctrl.data.AppSettings
import com.vknxworks.craftyctrl.data.CredentialStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Process-wide app lock state shared by the lock screen, Settings and the API client.
 *
 * The API token the screens use lives only in [liveToken]. It's filled when the app unlocks (or right
 * away when the lock is off) and wiped when it locks, so the screens underneath the lock keep their
 * state but can't reach Crafty while the app is locked.
 */
object Lock {
    @Volatile private var vaultInstance: LockVault? = null

    fun vault(context: Context): LockVault =
        vaultInstance ?: synchronized(this) {
            vaultInstance ?: LockVault(context.applicationContext, "craftyctrl").also { vaultInstance = it }
        }

    /** Whether a login written now is sealed with the lock's key: one for every [CredentialStore], which asks while it writes. */
    val sealNow = SealNow { vaultInstance?.enabled == true }

    private val tokenState = MutableStateFlow<String?>(null)

    /** [liveToken] as a flow, so screens can wait for the app to unlock and refresh straight away. */
    val tokenFlow: StateFlow<String?> = tokenState.asStateFlow()

    private val tokenLock = Any()

    /** Counts every change of [liveToken], so the read at start can tell whether something else set it meanwhile. */
    private var tokenWrites = 0

    /** Open while the saved token is still being read at start (see [readTokenAtStart]). */
    @Volatile private var startRead: java.util.concurrent.CountDownLatch? = null

    /**
     * The token the open screens use; null while the app is locked or signed out. Reading it waits for the
     * read at start to finish first, so nothing ever sees "no token" only because that read wasn't done yet.
     */
    var liveToken: String?
        get() {
            startRead?.let { pending -> runCatching { pending.await() } }
            return tokenState.value
        }
        set(value) {
            synchronized(tokenLock) {
                tokenWrites++
                val unlocking = tokenState.value == null && value != null
                // Connections from before the lock may have died while the phone slept or the network
                // changed; start fresh so the first request after unlocking doesn't hang on one.
                if (unlocking) com.vknxworks.craftyctrl.data.CraftyApi.dropIdleConnections()
                tokenState.value = value
            }
        }

    /**
     * Reads the saved token with [read] on a background thread when the app starts (it asks the phone's
     * Keystore, which can be slow) and puts it in [liveToken], exactly as if it had been read on the spot:
     * anything that asks for [liveToken] before the read is done waits for it, and screens that wait on
     * [tokenFlow] carry on when it arrives. If the token was set in another way meanwhile (unlocking, signing
     * in or out, locking), that newer value stays and what was read is dropped.
     */
    fun readTokenAtStart(read: () -> String?) {
        val pending = java.util.concurrent.CountDownLatch(1)
        val stamp = synchronized(tokenLock) {
            startRead = pending
            tokenWrites
        }
        Thread({
            try {
                val token = runCatching(read).getOrNull()
                synchronized(tokenLock) {
                    if (tokenWrites == stamp) liveToken = token
                }
            } finally {
                pending.countDown()
                if (startRead === pending) startRead = null
            }
        }, "token-read").start()
    }

    /** The app lock is on: a PIN is set (in the vault, or the old PIN hash not migrated yet). */
    fun isOn(context: Context): Boolean = vault(context).enabled || AppSettings(context).pinSet

    // ---------------------------------------------------------------- trips to other apps

    @Volatile private var expectReturnAt = 0L

    /**
     * The app itself is opening another app (file picker, a link, battery settings). That trip doesn't
     * count as leaving, so the app doesn't lock while you're there.
     */
    fun expectReturn() {
        expectReturnAt = SystemClock.elapsedRealtime()
    }

    /** True (once) when the app is being left within 5 seconds of [expectReturn]. */
    fun consumeExpectedTrip(): Boolean {
        val at = expectReturnAt
        expectReturnAt = 0L
        return at > 0 && SystemClock.elapsedRealtime() - at < 5_000
    }

    // ---------------------------------------------------------------- turning it on and off

    /** Turns the lock on with [pin] (6–12 digits). Call off the main thread. */
    fun enable(context: Context, pin: String) {
        val vault = vault(context)
        val store = CredentialStore(context)
        vault.setUp(pin)
        store.sealToken()
        store.syncBackgroundCopy(AppSettings(context).alertsEnabled)
    }

    /**
     * Finishes moving from the old PIN hash to the vault after the old PIN was confirmed: the vault
     * is made with [pin], the token sealed, and the old hash and fingerprint key deleted.
     */
    fun migrate(context: Context, pin: String) {
        enable(context, pin)
        AppSettings(context).clearPin()
        deleteLegacyBiometricKey()
    }

    /** Turns the lock off (after the PIN was confirmed, so the vault is open). Call off the main thread. */
    fun disable(context: Context) {
        val store = CredentialStore(context)
        // When it stays on: sealed again at once.
        sealNow.turnOff(vault(context), sealAgain = { store.sealToken() }) { store.unsealToken() }
        // After the lock: when that stays on, the alerts still need their copy.
        store.syncBackgroundCopy(false)
        AppSettings(context).clearPin()
        deleteLegacyBiometricKey()
    }

    private val resetScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * "Forgot PIN?": the PIN can't be recovered, and skipping it would make the lock pointless, so everything the app
     * keeps in its own storage is erased with it (Android does that in one go and closes the app). Nothing changes on
     * the panel.
     * It is written down before anything goes and finished at the next start when it is cut off ([LockReset]).
     */
    fun reset(context: Context) {
        val app = context.applicationContext
        resetScope.launch {
            val vault = vault(app)
            // The push address stops working before it's forgotten here.
            try {
                vault.startReset(LockReset.ERASE)
            } catch (_: java.io.IOException) {
                // Not even written down (a full storage): nothing has changed.
                LockReset.tellFailed(app)
                return@launch
            }
            runCatching { com.vknxworks.craftyctrl.push.Push.unregister(app) }
            val ok = LockReset.run(vault, LockReset.ERASE, eraseAll = { LockReset.eraseApp(app) }) { error("CraftyCtrl erases everything") }
            if (!ok) LockReset.tellFailed(app)
        }
    }

    /** At the start, before anything is shown: finishes a reset that was cut off. */
    fun finishReset(context: Context) {
        if (vault(context).unfinishedReset != null) reset(context)
    }

    /** Older versions used a separate Keystore key just to check the fingerprint. */
    private fun deleteLegacyBiometricKey() {
        runCatching {
            java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                .deleteEntry("craftyctrl_biometric_unlock_key")
        }
    }

    /** PINs that are too easy to guess: one digit repeated, or a straight run up or down. */
    fun isObvious(pin: String): Boolean =
        pin.toSet().size == 1 || "0123456789012".contains(pin) || "9876543210987".contains(pin)
}
