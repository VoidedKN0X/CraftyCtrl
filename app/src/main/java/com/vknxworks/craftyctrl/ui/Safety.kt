package com.vknxworks.craftyctrl.ui

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.mutableStateMapOf
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.vknxworks.craftyctrl.data.CraftyApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.vknxworks.craftyctrl.R
import com.vknxworks.craftyctrl.str
import com.vknxworks.craftyctrl.plural

/** The phone has a screen lock (PIN, pattern or password) that can confirm it's the owner. */
fun screenLockSet(context: android.content.Context): Boolean = runCatching {
    context.getSystemService(android.app.KeyguardManager::class.java)?.isDeviceSecure == true
}.getOrDefault(false)

/**
 * Asks for the phone's fingerprint, face or other biometric (or its PIN, pattern or password)
 * before something that stops a server. Phones with no screen lock can't verify anyone, so
 * [onSuccess] runs after the normal confirmation dialog alone and [onNoLock] says so.
 */
fun verifyUser(
    activity: FragmentActivity?,
    title: String,
    subtitle: String?,
    onSuccess: () -> Unit,
    onNoLock: () -> Unit = {},
) {
    // Without the activity there's no way to show the prompt; refuse rather than skip the check.
    if (activity == null) return
    val allowed = BIOMETRIC_STRONG or DEVICE_CREDENTIAL
    if (BiometricManager.from(activity).canAuthenticate(allowed) != BiometricManager.BIOMETRIC_SUCCESS) {
        onNoLock()
        onSuccess()
        return
    }
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .apply { subtitle?.let { setSubtitle(it) } }
        .setAllowedAuthenticators(allowed)
        .setConfirmationRequired(false)
        .build()
    BiometricPrompt(
        activity,
        ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
        },
    ).authenticate(info)
}

/** A delayed restart or stop with chat warnings counting down to it. */
data class Countdown(val action: PowerAction, val endsAt: Long, internal val job: Job)

/**
 * Runs warning countdowns outside any one screen, so leaving the server page doesn't cancel them.
 * They do stop if Android closes the app, so the warning tells players the time, not a promise.
 */
object Countdowns {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val active = mutableStateMapOf<String, Countdown>()

    private val marks = listOf(1800, 900, 600, 300, 120, 60, 30, 10, 5, 4, 3, 2, 1)

    fun start(api: CraftyApi, serverId: String, action: PowerAction, seconds: Int, note: String?, onError: (String) -> Unit) {
        cancel(api, serverId, announce = false)
        val restart = action == PowerAction.RESTART
        val endsAt = System.currentTimeMillis() + seconds * 1000L
        val job = scope.launch {
            try {
                suspend fun say(text: String) = runCatching { api.sendCommand(serverId, "say $text") }
                val extra = note?.takeIf { it.isNotBlank() }?.let { " $it" }.orEmpty()
                say(str(if (restart) R.string.say_restarting_in else R.string.say_stopping_in, human(seconds)) + extra)
                for (m in marks.filter { it < seconds }) {
                    delay((endsAt - m * 1000L) - System.currentTimeMillis())
                    say(str(if (restart) R.string.say_restarting_in else R.string.say_stopping_in, human(m)))
                }
                delay((endsAt - System.currentTimeMillis()).coerceAtLeast(0))
                api.action(serverId, action.apiName)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(e.message ?: str(R.string.action_failed_x, action.label))
            } finally {
                active.remove(serverId)
            }
        }
        active[serverId] = Countdown(action, endsAt, job)
    }

    fun cancel(api: CraftyApi, serverId: String, announce: Boolean = true) {
        val c = active.remove(serverId) ?: return
        c.job.cancel()
        if (announce) {
            val text = str(if (c.action == PowerAction.RESTART) R.string.say_restart_cancelled else R.string.say_shutdown_cancelled)
            scope.launch { runCatching { api.sendCommand(serverId, "say $text") } }
        }
    }

    fun human(s: Int): String = when {
        s >= 60 && s % 60 == 0 -> plural(R.plurals.x_minutes, s / 60, s / 60)
        s > 60 -> str(R.string.x_min_x_s, s / 60, s % 60)
        else -> plural(R.plurals.x_seconds, s, s)
    }
}
