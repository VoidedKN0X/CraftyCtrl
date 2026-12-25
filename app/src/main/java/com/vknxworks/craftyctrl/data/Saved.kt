package com.vknxworks.craftyctrl.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vknxworks.craftyctrl.data.lock.TwicePrefs
import com.vknxworks.craftyctrl.push.UnifiedPush

/**
 * What CraftyCtrl may not take for empty when it can't be read: the sign-in, the settings, the confirmed certificates, the
 * panels accepted without encryption, and the push registration. Each is kept twice ([TwicePrefs]). When both copies of
 * one can't be read, the app asks what to do before it does anything else, and nothing is written meanwhile.
 */
object Saved {
    private val NAMES = listOf(CredentialStore.PREFS, AppSettings.PREFS, CertPins.PREFS, CleartextPolicy.PREFS, UnifiedPush.PREFS)

    private fun all(context: Context) = NAMES.map { TwicePrefs.of(context.applicationContext, it) }

    /** For the page that says so; [unreadable] for the rest. */
    var shown by mutableStateOf(false)
        private set

    fun unreadable(context: Context): Boolean = all(context).any { it.unreadable }.also { if (shown != it) shown = it }

    /** Reads what couldn't be read again. True when everything is there. Off the main thread. */
    fun tryAgain(context: Context): Boolean {
        all(context).forEach { it.reload() }
        return ready(context)
    }

    /** The user's own choice: what can't be read is put aside and starts empty; the rest stays. Off the main thread. */
    fun startOver(context: Context): Boolean {
        all(context).forEach { it.startNew() }
        return ready(context)
    }

    private fun ready(context: Context): Boolean {
        if (all(context).any { it.unreadable }) return false
        CleartextPolicy.init(context)
        CertPins.init(context)
        return true
    }
}
