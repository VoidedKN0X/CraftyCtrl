package com.vknxworks.craftyctrl.ui.lock

import androidx.compose.ui.platform.LocalResources
import android.widget.Toast
import android.app.Application
import android.content.Context
import android.hardware.biometrics.BiometricPrompt
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vknxworks.craftyctrl.ui.components.CtrlButton
import com.vknxworks.craftyctrl.ui.theme.CtrlColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewModelScope
import com.vknxworks.craftyctrl.data.AppSettings
import com.vknxworks.craftyctrl.data.CredentialStore
import com.vknxworks.craftyctrl.data.lock.Lock
import com.vknxworks.craftyctrl.data.lock.LockVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.repeatOnLifecycle
import javax.crypto.Cipher
import androidx.compose.ui.res.stringResource
import com.vknxworks.craftyctrl.R

/** Shortest PIN that can be set now. */
const val PIN_MIN = LockVault.PIN_MIN
/** Shortest PIN the lock screen accepts, so a 4- or 5-digit PIN from before 2.5.0 still unlocks once. */
const val PIN_MIN_LEGACY = 4
const val PIN_MAX = LockVault.PIN_MAX

/** Only class 3 ("strong") biometrics: camera-only face unlock can be fooled by a photo. */
fun biometricAvailable(context: Context): Boolean =
    BiometricManager.from(context).canAuthenticate(BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS

/** The FragmentActivity behind [this] context, looking through wrappers such as a dialog's. */
fun Context.findFragmentActivity(): FragmentActivity? {
    var c: Context? = this
    while (c != null) {
        if (c is FragmentActivity) return c
        c = (c as? android.content.ContextWrapper)?.baseContext
    }
    return null
}

/**
 * The fingerprint prompt that is open right now, if any. Some phones drop a prompt without ever answering
 * (for example one asked for while the app was still coming back on screen). Asking again always replaces
 * it and late answers from a replaced prompt are ignored, so such a prompt can never block fingerprint
 * unlock until the app is closed.
 */
private object OpenPrompt {
    var signal: CancellationSignal? = null
    var generation = 0
}

/**
 * Shows a strong-biometric prompt for [cipher], a vault Keystore key that only works right after a real
 * match. [onSuccess] gets the unlocked cipher; a faked "success" without a match can't use it. Asking
 * while another prompt is still marked as open replaces that one.
 */
fun showVaultPrompt(
    activity: FragmentActivity,
    title: String,
    cipher: Cipher,
    subtitle: String? = null,
    onDismissed: (systemCancelled: Boolean) -> Unit = {},
    onSuccess: (Cipher) -> Unit,
) {
    // Android silently ignores a prompt requested while the screen is in the background, so the
    // caller must only ask while it's showing; report that it didn't open so it can try again.
    if (activity.supportFragmentManager.isStateSaved) {
        onDismissed(true)
        return
    }
    // Replaces a prompt that is still marked as open; its late answer (if any) is ignored below.
    OpenPrompt.signal?.let { runCatching { it.cancel() } }
    val generation = ++OpenPrompt.generation
    val signal = CancellationSignal()
    OpenPrompt.signal = signal
    // True once, and only for the newest prompt.
    fun finish(): Boolean {
        if (generation != OpenPrompt.generation || OpenPrompt.signal !== signal) return false
        OpenPrompt.signal = null
        return true
    }
    try {
        val prompt = BiometricPrompt.Builder(activity)
            .setTitle(title)
            .apply { if (subtitle != null) setSubtitle(subtitle) }
            .setAllowedAuthenticators(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .setNegativeButton(activity.getString(R.string.lock_use_pin), activity.mainExecutor) { _, _ ->
                if (finish()) onDismissed(false)
            }
            .build()
        prompt.authenticate(
            BiometricPrompt.CryptoObject(cipher),
            signal,
            activity.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    if (!finish()) return
                    result.cryptoObject?.cipher?.let(onSuccess)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (!finish()) return
                    // Cancelled by the system (the app was hidden, the screen turned off, ...) rather than by the user.
                    onDismissed(errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED)
                }
            },
        )
    } catch (e: Exception) {
        finish()
        throw e
    }
}

/**
 * Waits until the app is really back on screen: resumed, with its window focused. A fingerprint prompt asked
 * for earlier (while the app is still coming back from the background) is dropped by the system, on some
 * phones without any answer, which used to leave fingerprint unlock not working until the app was closed.
 */
suspend fun awaitOnScreen(lifecycle: Lifecycle, windowInfo: WindowInfo) {
    lifecycle.currentStateFlow.first { it.isAtLeast(Lifecycle.State.RESUMED) }
    snapshotFlow { windowInfo.isWindowFocused }.first { it }
}

/**
 * Whether the app is locked; survives rotation, not process death (which locks again). Locking wipes
 * the vault key and the token the screens use; the screens themselves stay underneath, so open pages
 * and unsaved edits survive the lock.
 */
class AppLockViewModel(app: Application) : AndroidViewModel(app) {
    val settings = AppSettings(app)
    val vault = Lock.vault(app)
    private val store = CredentialStore(app)

    /** A PIN is set: in the vault, or an old PIN not moved into the vault yet. */
    val lockOn: Boolean get() = vault.enabled || settings.pinSet
    /** The old PIN from before 2.5.0 is still in use; the next correct PIN moves it into the vault. */
    val legacy: Boolean get() = !vault.enabled && settings.pinSet

    var locked by mutableStateOf(lockOn)
        private set
    /** A string resource: why the last try didn't unlock. */
    var pinError by mutableStateOf<Int?>(null)
        private set
    var checking by mutableStateOf(false)
        private set
    var lockoutRemaining by mutableLongStateOf(0L)
        private set

    /** The old PIN was shorter than 6 digits: a new one has to be chosen before the app opens. */
    var mustChoosePin by mutableStateOf(false)
        private set
    private var oldPin: String? = null

    /** The phone can't use the key behind the PIN, so no PIN opens the lock (see [LockVault.checkPinKey]). */
    var keyLost by mutableStateOf(vault.pinKeyLost)
        private set
    /** Opened with the fingerprint because of that: a PIN has to be chosen before the app shows anything. */
    var renewing by mutableStateOf(false)
        private set
    /** The fingerprint was asked for and can't open the lock either. */
    var fingerprintFailed by mutableStateOf(false)

    /** Asks the secure hardware itself, without any PIN; true when the key is lost. */
    suspend fun checkKey(): Boolean {
        if (!legacy) keyLost = withContext(Dispatchers.Default) { vault.checkPinKey() } == LockVault.PinKey.Lost
        return keyLost
    }

    /** The PIN chosen after the fingerprint opened a lock whose key was lost. Throws when it couldn't be saved. */
    suspend fun renewPin(pin: String) {
        check(withContext(Dispatchers.Default) { vault.changePin(pin) }) { "locked" }
        renewing = false
        keyLost = false
        // Locked while the PIN was being saved: the new PIN counts, and it is asked for now.
        if (vault.isOpen) unlocked()
    }

    /** The phone's owner chose to reset a lock whose key is lost: a new PIN comes first, then the old lock goes. */
    var resetting by mutableStateOf(false)
        private set

    fun startLostReset() {
        if (keyLost) resetting = true
    }

    /**
     * The PIN chosen for that. It takes the place of the old one in one step. Panels, alerts and settings stay; the
     * logins were sealed with the lost lock and can't be read any more, so CraftyCtrl asks to sign in again.
     */
    suspend fun resetLostLock(pin: String) {
        check(resetting)
        withContext(Dispatchers.Default) { Lock.enable(getApplication<Application>(), pin) }
        resetting = false
        keyLost = false
        fingerprintFailed = false
        if (vault.isOpen) unlocked()
    }

    private var backgroundedAt = 0L

    /**
     * Goes up every time you come back to the app after really leaving it, so the lock screen offers the
     * fingerprint again on every return.
     */
    var returns by mutableIntStateOf(0)
        private set

    init {
        refreshLockout()
    }

    /** Set when the lock screen has already shown the biometric prompt, so rotation doesn't show it twice. */
    var biometricShown = false

    /** Set when the biometric key was invalidated by a new fingerprint; the PIN is needed. */
    var biometricInvalidated by mutableStateOf(false)

    private fun lockoutLeft(): Long = if (vault.enabled) vault.lockoutRemaining() else settings.lockoutRemaining()

    /** The current trip away was started by the app itself (file picker, a link, settings). */
    private var exemptTrip = false

    fun onBackground() {
        backgroundedAt = SystemClock.elapsedRealtime()
        // Left without choosing a PIN: closed again, and the fingerprint opens it next time as well.
        if (renewing) {
            renewing = false
            vault.close()
        }
        resetting = false
        // The app opened a file picker, a link or settings itself: that trip doesn't count as leaving
        // (unless you stay away long, see onForeground).
        exemptTrip = Lock.consumeExpectedTrip()
        if (exemptTrip) return
        // Coming back should offer the fingerprint again.
        biometricShown = false
        // "Immediately" locks before the app is hidden, so its content and key are gone right away.
        if (lockOn && settings.lockAfterSeconds == 0) lockNow()
    }

    fun onForeground() {
        val since = backgroundedAt
        val exempt = exemptTrip
        backgroundedAt = 0L
        exemptTrip = false
        if (since != 0L) {
            returns++
            biometricShown = false
        }
        val after = settings.lockAfterSeconds
        if (!lockOn || locked || since == 0L || after < 0) return
        val away = SystemClock.elapsedRealtime() - since
        // A trip the app started still locks if you stay away long: after 5 minutes, or the chosen time if longer.
        val limit = if (exempt) maxOf(after * 1000L, 5 * 60_000L) else after * 1000L
        if (away >= limit) lockNow()
    }

    /** The settings came back with a PIN from before 2.5.0 in them, which nothing asked for yet. */
    fun lockIfOldPin() {
        if (legacy) lockNow()
    }

    fun lockNow() {
        if (lockOn && !locked) {
            locked = true
            biometricShown = false
            PinRequests.request = null
            vault.close()
            Lock.liveToken = null
        }
    }

    private fun unlocked() {
        settings.failedAttempts = 0
        pinError = null
        mustChoosePin = false
        oldPin = null
        Lock.liveToken = store.token()
        locked = false
    }

    /** Fingerprint unlock: the prompt's cipher has to decrypt the vault key. */
    fun unlockWithBiometric(cipher: Cipher) {
        when {
            !vault.unlockWithBiometric(cipher) -> fingerprintRefused()
            vault.pinKeyLost -> renewing = true
            else -> unlocked()
        }
    }

    fun fingerprintRefused() {
        val lost = vault.pinKeyLost
        if (lost) fingerprintFailed = true
        pinError = when {
            lost && vault.fingerprintsChanged -> R.string.lock_lost_fingerprint_changed
            lost -> R.string.lock_lost_fingerprint_failed
            else -> R.string.lock_fingerprint_failed
        }
    }

    fun say(message: Int?) {
        pinError = message
    }

    fun submitPin(pin: String, onWrong: () -> Unit) {
        // Asks the stored lockout (monotonic clock), not the on-screen countdown, which may not have caught up yet.
        if (checking || lockoutLeft() > 0) return
        viewModelScope.launch {
            checking = true
            if (!legacy) {
                // Slow on purpose (it makes guessing slow too), so off the main thread.
                val result = withContext(Dispatchers.Default) { vault.unlockWithPin(pin) }
                checking = false
                if (result == LockVault.PinResult.Ok) {
                    unlocked()
                } else if (result == LockVault.PinResult.NotTried) {
                    pinError = if (checkKey()) null else R.string.lock_no_answer
                    onWrong()
                } else {
                    refreshLockout()
                    pinError = if (checkKey()) null else R.string.lock_wrong_pin
                    onWrong()
                }
                return@launch
            }
            // The old PIN hash: count the attempt before checking it, so closing the app mid-check can't skip the count.
            val fails = withContext(Dispatchers.IO) {
                (settings.failedAttempts + 1).also { settings.failedAttempts = it }
            }
            val ok = withContext(Dispatchers.Default) { settings.checkPin(pin) }
            if (ok) {
                settings.failedAttempts = 0
                if (pin.length >= PIN_MIN && !Lock.isObvious(pin)) {
                    // Moves the PIN into the vault and seals the token with it.
                    val moved = withContext(Dispatchers.Default) { runCatching { Lock.migrate(getApplication<Application>(), pin) }.isSuccess }
                    checking = false
                    if (moved) unlocked() else { pinError = R.string.lock_update_failed; onWrong() }
                } else {
                    checking = false
                    oldPin = pin
                    pinError = null
                    mustChoosePin = true
                }
                return@launch
            }
            checking = false
            if (fails >= MAX_TRIES) {
                // 30 s, doubling for every further batch of wrong PINs, capped at 15 minutes.
                val wait = (30_000L shl ((fails - MAX_TRIES) / MAX_TRIES).coerceAtMost(5)).coerceAtMost(900_000L)
                settings.startLockout(wait)
                refreshLockout()
            }
            pinError = R.string.lock_wrong_pin
            onWrong()
        }
    }

    /** The new PIN chosen after an old short one; moves the lock into the vault with it. Throws when it couldn't. */
    suspend fun chooseNewPin(pin: String) {
        check(oldPin != null)
        withContext(Dispatchers.Default) { Lock.migrate(getApplication<Application>(), pin) }
        unlocked()
    }

    /** Typing again clears "Wrong PIN". */
    fun clearError() {
        pinError = null
    }

    /** "Forgot PIN?": erases everything CraftyCtrl keeps; Android closes the app. */
    fun forget() = Lock.reset(getApplication<Application>())

    private var ticker: kotlinx.coroutines.Job? = null

    private fun refreshLockout() {
        val remaining = lockoutLeft()
        lockoutRemaining = remaining.coerceAtLeast(0)
        if (remaining > 0 && ticker?.isActive != true) {
            ticker = viewModelScope.launch {
                while (true) {
                    val left = lockoutLeft()
                    lockoutRemaining = left.coerceAtLeast(0)
                    if (left <= 0) break
                    delay(500)
                }
            }
        }
    }

    private companion object {
        const val MAX_TRIES = 5
    }
}

/** The lock screen: PIN pad, fingerprint, and "Forgot PIN?" (the same look and flow as every Ctrl app). */
@Composable
fun LockScreen(vm: AppLockViewModel, onForgot: () -> Unit) {
    if (vm.mustChoosePin) {
        // Unlocked with an old 4- or 5-digit PIN: choose a new one (twice) before the app opens.
        PinSetupScreen(
            vault = vm.vault,
            title = stringResource(R.string.lock_choose_title),
            intro = stringResource(R.string.lock_migrate_intro, PIN_MIN),
            verifyCurrent = false,
            cancellable = false,
            onDone = { pin -> vm.chooseNewPin(pin) },
            onCancel = {},
        )
        return
    }
    if (vm.renewing) {
        PinSetupScreen(
            vault = vm.vault,
            title = stringResource(R.string.lock_renew_title),
            intro = stringResource(R.string.lock_renew_intro, PIN_MIN),
            verifyCurrent = false,
            cancellable = false,
            onDone = { pin -> vm.renewPin(pin) },
            onCancel = {},
        )
        return
    }
    if (vm.resetting) {
        PinSetupScreen(
            vault = vm.vault,
            title = stringResource(R.string.lock_renew_title),
            intro = stringResource(R.string.lock_choose_intro, PIN_MIN),
            verifyCurrent = false,
            cancellable = false,
            onDone = { pin -> vm.resetLostLock(pin) },
            onCancel = {},
        )
        return
    }
    val context = LocalContext.current
    val texts = LocalResources.current
    // The lock screen lives in its own window (a dialog), whose context wraps the activity rather
    // than being it, so look through the wrappers.
    val activity = remember(context) { context.findFragmentActivity() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val shake = remember { Animatable(0f) }
    var pin by remember { mutableStateOf("") }
    var forgetting by remember { mutableStateOf(false) }
    var askingReset by remember { mutableStateOf(false) }
    val promptTitle = stringResource(R.string.lock_reset_prompt_title)
    val promptSubtitle = stringResource(R.string.lock_reset_prompt_subtitle)
    var tryPin by remember { mutableStateOf(false) }
    var asking by remember { mutableStateOf(false) }
    // With the PIN's key lost the fingerprint is the way in, also when a PIN would be due.
    val pinDue = !vm.keyLost && vm.vault.biometricEnabled && vm.vault.pinRequired()
    val canBio = !vm.legacy && !vm.biometricInvalidated && vm.vault.biometricEnabled && !pinDue &&
        activity != null && biometricAvailable(context)

    val askBiometric: () -> Unit = {
        if (canBio && activity != null) {
            val cipher = runCatching { vm.vault.biometricUnlockCipher() }.getOrNull()
            if (cipher == null) {
                // A fingerprint was added or removed (or the PIN is due): ask for the PIN.
                if (vm.keyLost) vm.fingerprintRefused() else vm.biometricInvalidated = vm.vault.fingerprintsChanged
            } else {
                runCatching {
                    showVaultPrompt(
                        activity,
                        texts.getString(R.string.lock_fingerprint_title),
                        cipher,
                        subtitle = texts.getString(R.string.lock_fingerprint_subtitle),
                        // Not shown, or closed by the system: offer it again next time the app is on screen.
                        onDismissed = { system -> if (system) vm.biometricShown = false },
                    ) { unlocked -> vm.unlockWithBiometric(unlocked) }
                }.onFailure { vm.biometricShown = false }
            }
        }
    }
    // Ask only once the lock screen is actually in front: resumed, and with its window focused (the return
    // animation is over). The lock can engage while the app is going to the background, and a prompt
    // requested before then is dropped by the system. Offered again every time you come back.
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    val windowInfo = LocalWindowInfo.current
    LaunchedEffect(lifecycle, canBio, vm.returns) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // Asked before any PIN: a phone update can make the key behind it useless. Then you choose what to do.
            val lost = vm.checkKey()
            if (!vm.biometricShown) {
                awaitOnScreen(lifecycle, windowInfo)
                if (!vm.biometricShown && !lost) {
                    vm.biometricShown = true
                    askBiometric()
                }
            }
        }
    }
    // Back leaves the app rather than reaching the screens underneath.
    BackHandler { activity?.moveTaskToBack(true) }

    val wrong: () -> Unit = {
        pin = ""
        // With the key still lost, back to the page that says why no PIN works.
        tryPin = false
        scope.shakePin(shake, haptics)
    }
    // Submits automatically once the PIN reaches its saved length.
    val savedLength = if (vm.legacy) vm.settings.pinLength else vm.vault.pinLength
    val min = if (vm.legacy) PIN_MIN_LEGACY else PIN_MIN

    if (vm.keyLost && !tryPin) {
        LostKeyScreen(
            fingerprint = canBio,
            fingerprintFailed = vm.fingerprintFailed,
            error = vm.pinError?.let { stringResource(it) },
            asking = asking,
            onFingerprint = { vm.say(null); askBiometric() },
            onAgain = {
                asking = true
                vm.say(null)
                scope.launch {
                    if (vm.checkKey()) vm.say(R.string.lock_key_still_lost)
                    asking = false
                }
            },
            onPin = { vm.say(null); tryPin = true },
            onForgot = { forgetting = true },
            onReset = if (com.vknxworks.craftyctrl.ui.screenLockSet(context)) ({ askingReset = true }) else null,
        )
    } else PinPadScreen(
        title = stringResource(R.string.signal_locked),
        message = when {
            vm.lockoutRemaining > 0 -> lockoutText(vm.lockoutRemaining)
            vm.pinError != null -> stringResource(vm.pinError!!)
            vm.legacy -> stringResource(R.string.lock_legacy_pin)
            vm.biometricInvalidated -> stringResource(R.string.lock_fingerprint_changed)
            pinDue -> stringResource(R.string.lock_pin_due)
            else -> stringResource(R.string.lock_enter_pin)
        },
        isError = vm.pinError != null || vm.lockoutRemaining > 0 || vm.biometricInvalidated,
        pin = pin,
        shake = shake.value,
        checking = vm.checking,
        enabled = vm.lockoutRemaining == 0L && !vm.checking,
        onDigit = { d ->
            if (pin.length < PIN_MAX) {
                vm.clearError()
                pin += d
                if (pin.length == savedLength) vm.submitPin(pin, wrong)
            }
        },
        onBackspace = { pin = pin.dropLast(1) },
        onConfirm = { if (pin.length >= min) vm.submitPin(pin, wrong) },
        showConfirm = pin.length >= min && pin.length != savedLength,
        minDots = if (vm.legacy) maxOf(PIN_MIN_LEGACY, savedLength) else PIN_MIN,
        onFingerprint = if (canBio) askBiometric else null,
        bottom = {
            // With the PIN's key lost, "Forgot PIN?" would erase what the fingerprint can still save.
            if (vm.keyLost) TextButton(onClick = { vm.say(null); tryPin = false }) { Text(stringResource(R.string.lock_cancel)) }
            else LockScreenButtons(showFingerprint = canBio, onFingerprint = askBiometric, onForgot = { forgetting = true }, fingerprintOnPad = true)
        },
    )
    if (askingReset) {
        ResetLockDialog(onDismiss = { askingReset = false }) {
            askingReset = false
            // Never without the screen lock: then nobody confirms this.
            if (com.vknxworks.craftyctrl.ui.screenLockSet(context)) com.vknxworks.craftyctrl.ui.verifyUser(
                activity,
                promptTitle,
                promptSubtitle,
                onSuccess = vm::startLostReset,
            )
        }
    }
    if (forgetting) {
        ForgotPinDialog(
            body = stringResource(R.string.lock_forgot_body),
            confirm = stringResource(R.string.lock_forgot_confirm),
            onDismiss = { forgetting = false },
        ) {
            forgetting = false
            // Only the phone's owner may reset the app lock: confirm with the phone's own screen lock (or a
            // strong fingerprint) first. A phone without a screen lock keeps this confirmation alone.
            com.vknxworks.craftyctrl.ui.verifyUser(
                activity,
                promptTitle,
                promptSubtitle,
                onSuccess = onForgot,
            )
        }
    }
}

/** No PIN opens the lock, because the phone lost the key behind it: says so and offers what does help. */
@Composable
private fun LostKeyScreen(
    fingerprint: Boolean,
    fingerprintFailed: Boolean,
    error: String?,
    asking: Boolean,
    onFingerprint: () -> Unit,
    onAgain: () -> Unit,
    onPin: () -> Unit,
    onForgot: () -> Unit,
    /** Set when the phone has a screen lock to confirm with. */
    onReset: (() -> Unit)?,
) {
    KeepOutOfScreenshots()
    Surface(Modifier.fillMaxSize(), color = CtrlColors.Background, contentColor = CtrlColors.Text) {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            LockBadge()
            Text(stringResource(R.string.signal_locked), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Text(
                stringResource(R.string.lock_key_lost) + " " +
                    stringResource(
                        when {
                            fingerprint && !fingerprintFailed -> R.string.lock_key_lost_fingerprint
                            onReset != null -> R.string.lock_key_lost_reset
                            else -> R.string.lock_key_lost_forgot
                        },
                    ),
                color = CtrlColors.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 360.dp),
            )
            if (error != null) Text(error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            if (fingerprint) CtrlButton(onFingerprint, Modifier.widthIn(max = 360.dp).fillMaxWidth()) { Text(stringResource(R.string.lock_use_fingerprint)) }
            TextButton(onClick = onAgain, enabled = !asking) { Text(stringResource(R.string.lock_try_again)) }
            TextButton(onClick = onPin) { Text(stringResource(R.string.lock_try_pin)) }
            // Only when the fingerprint doesn't do: these lose something.
            if (!fingerprint || fingerprintFailed) {
                if (onReset != null) TextButton(onClick = onReset) { Text(stringResource(R.string.lock_reset_keep)) }
                else TextButton(onClick = onForgot) { Text(stringResource(R.string.lock_forgot)) }
            }
        }
    }
}

/** Turning the lock on or off, or changing the PIN, from Settings: a PIN screen on top of the app. */
@Composable
fun PinRequestScreen(request: PinRequest, vm: AppLockViewModel) {
    val context = LocalContext.current
    val app = context.applicationContext
    val texts = LocalResources.current
    val done = { PinRequests.request = null }
    when (request) {
        PinRequest.ENABLE -> PinSetupScreen(
            vault = vm.vault,
            title = stringResource(R.string.lock_choose_title),
            intro = stringResource(R.string.lock_choose_intro, PIN_MIN),
            verifyCurrent = false,
            cancellable = true,
            onDone = { pin -> withContext(Dispatchers.Default) { Lock.enable(app, pin) }; done() },
            onCancel = done,
        )
        PinRequest.CHANGE -> PinSetupScreen(
            vault = vm.vault,
            title = stringResource(R.string.lock_change_title),
            intro = stringResource(R.string.lock_change_intro, PIN_MIN),
            verifyCurrent = true,
            cancellable = true,
            onDone = { pin -> withContext(Dispatchers.Default) { check(vm.vault.changePin(pin)) }; done() },
            onCancel = done,
        )
        PinRequest.DISABLE -> PinSetupScreen(
            vault = vm.vault,
            title = stringResource(R.string.lock_disable_title),
            intro = stringResource(R.string.lock_disable_intro),
            verifyCurrent = true,
            verifyOnly = true,
            cancellable = true,
            onDone = { withContext(Dispatchers.Default) { Lock.disable(app) }; done() },
            onCancel = done,
        )
        // With the PIN first: an app left open must not let somebody else's finger in for good.
        PinRequest.FINGERPRINT -> PinSetupScreen(
            vault = vm.vault,
            title = stringResource(R.string.lock_fingerprint_enable_title),
            intro = "",
            verifyCurrent = true,
            verifyOnly = true,
            cancellable = true,
            checkPin = vm.vault::allowFingerprint,
            failed = R.string.lock_fingerprint_setup_failed,
            onDone = {
                val activity = checkNotNull(context.findFragmentActivity())
                // A fresh key each time, bound to the fingerprints the phone knows now. Android can refuse the prompt.
                val cipher = checkNotNull(withContext(Dispatchers.Default) { vm.vault.biometricEnrolCipher() })
                showVaultPrompt(activity, texts.getString(R.string.lock_fingerprint_enable_title), cipher, subtitle = texts.getString(R.string.lock_fingerprint_enable_subtitle)) { unlocked ->
                    if (!vm.vault.finishBiometricEnrol(unlocked)) Toast.makeText(context, R.string.lock_fingerprint_setup_failed, Toast.LENGTH_SHORT).show()
                }
                done()
            },
            onCancel = done,
        )
    }
}

/**
 * The lock and PIN screens are always kept out of screenshots, recordings and casting, like sign-in. Other apps'
 * floating windows are hidden over them and they are hidden from apps that misuse accessibility.
 */
@Composable
internal fun KeepOutOfScreenshots() {
    com.vknxworks.craftyctrl.ui.SecureScreen()
    // And no other apps' floating windows over it, hidden from apps that misuse accessibility (screen readers still work).
    SensitiveWindowEffect(sensitiveData = true)
}
