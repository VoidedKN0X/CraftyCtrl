package com.vknxworks.craftyctrl.ui.lock

import androidx.compose.ui.layout.layout
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.vknxworks.craftyctrl.ui.components.CtrlButton
import com.vknxworks.craftyctrl.ui.theme.CtrlColors
import com.vknxworks.craftyctrl.ui.theme.CtrlType
import com.vknxworks.craftyctrl.ui.theme.JetBrainsMono
import com.vknxworks.craftyctrl.ui.theme.SystemSans
import com.vknxworks.craftyctrl.ui.components.CtrlDialog
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.vknxworks.craftyctrl.data.lock.LockVault
import com.vknxworks.craftyctrl.R
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

// The look and flow of the shared Ctrl series app lock (as in MemoCtrl): the lock screen, choosing,
// changing and confirming the app PIN. Each app keeps its own colours through its theme.

/** What a PIN screen on top of the app is for. */
enum class PinRequest { ENABLE, CHANGE, DISABLE, FINGERPRINT }

/** The PIN screen shown on top of the app (from Settings), or null. Cleared when the app locks. */
object PinRequests {
    var request by mutableStateOf<PinRequest?>(null)
}

/** PINs that are too easy to guess: one digit repeated, or a straight run up or down. */
fun isObviousPin(pin: String): Boolean =
    pin.toSet().size == 1 || "0123456789012".contains(pin) || "9876543210987".contains(pin)

internal tailrec fun Context.lockActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.lockActivity()
    else -> null
}

/** The wrong-PIN shake and buzz. */
internal fun CoroutineScope.shakePin(shake: Animatable<Float, AnimationVector1D>, haptics: HapticFeedback) {
    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    launch { for (x in listOf(18f, -14f, 10f, -6f, 0f)) shake.animateTo(x, tween(45)) }
}

/** "Too many tries" with the seconds left. */
@Composable
fun lockoutText(ms: Long) = stringResource(R.string.lock_too_many, ((ms + 999) / 1000).toInt())

@Composable
fun LockBadge() {
    Box(
        Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(CtrlColors.Accent),
        contentAlignment = Alignment.Center,
    ) { Icon(Icons.Outlined.Lock, null, Modifier.size(30.dp), tint = CtrlColors.OnAccent) }
}

/** The "Use fingerprint" and "Forgot PIN?" buttons under the lock screen's PIN pad. */
@Composable
fun LockScreenButtons(showFingerprint: Boolean, onFingerprint: () -> Unit, onForgot: () -> Unit, fingerprintOnPad: Boolean = false) {
    if (showFingerprint && !fingerprintOnPad) {
        TextButton(onClick = onFingerprint) {
            Icon(Icons.Outlined.Fingerprint, null)
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.lock_use_fingerprint))
        }
    }
    TextButton(onClick = onForgot) { Text(stringResource(R.string.lock_forgot), color = CtrlColors.Muted) }
}

/** "Reset the lock, keep settings", for a lock whose secure key is lost. */
@Composable
fun ResetLockDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    CtrlDialog(
        sensitive = true,
        lockDialog = true,
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.lock_reset_keep)) },
        text = { Text(stringResource(R.string.lock_reset_keep_body), Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.lock_reset_keep_confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.lock_cancel)) } },
    )
}

/** Asks twice before "Forgot PIN?" erases what the app keeps. [body] says what goes and what stays. */
@Composable
fun ForgotPinDialog(body: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    // The second question: for good?
    var sure by remember { mutableStateOf(false) }
    CtrlDialog(
        sensitive = true,
        lockDialog = true,
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (sure) R.string.lock_erase_sure_title else R.string.lock_forgot_title)) },
        text = { Text(if (sure) stringResource(R.string.lock_erase_sure_body) else body, Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = {
            TextButton(onClick = { if (sure) onConfirm() else sure = true }) {
                Text(if (sure) confirm else stringResource(R.string.lock_erase_continue), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.lock_cancel)) } },
    )
}

/**
 * Choosing a PIN (twice), changing it (current, then new twice) or confirming it to turn the lock off.
 * [onDone] runs in a coroutine; a failure shows "Couldn't save the PIN".
 */
@Composable
fun PinSetupScreen(
    vault: LockVault,
    title: String,
    intro: String,
    verifyCurrent: Boolean,
    cancellable: Boolean,
    onDone: suspend (String) -> Unit,
    onCancel: () -> Unit,
    verifyOnly: Boolean = false,
    checkPin: (String) -> LockVault.PinResult = vault::unlockWithPin,
    failed: Int = if (verifyOnly) R.string.lock_off_failed else R.string.lock_save_failed,
) {
    val activity = LocalContext.current.lockActivity()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val shake = remember { Animatable(0f) }
    // 0 = current PIN, 1 = new PIN, 2 = repeat new PIN
    var step by remember { mutableIntStateOf(if (verifyCurrent) 0 else 1) }
    var pin by remember { mutableStateOf("") }
    var first by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<Int?>(null) }
    var busy by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    // Only checking the current PIN waits; choosing a new one after the fingerprint opened the lock does not.
    var lockout by remember { mutableLongStateOf(if (verifyCurrent) vault.lockoutRemaining() else 0L) }

    LaunchedEffect(lockout > 0) {
        while (lockout > 0) {
            delay(500)
            lockout = vault.lockoutRemaining()
        }
    }

    BackHandler {
        if (busy) return@BackHandler
        if (cancellable) onCancel() else activity?.moveTaskToBack(true)
    }

    fun wrong(text: Int) {
        message = text
        pin = ""
        scope.shakePin(shake, haptics)
    }

    fun finish(newPin: String) {
        busy = true
        saving = true
        scope.launch {
            runCatching { onDone(newPin) }.onFailure {
                busy = false
                saving = false
                wrong(failed)
            }
        }
    }

    fun next() {
        if (busy || lockout > 0) return
        when (step) {
            0 -> {
                if (pin.length < LockVault.PIN_MIN) return
                val entered = pin
                busy = true
                scope.launch {
                    // Slow on purpose (it makes guessing slow too), and counts towards the wrong-PIN wait.
                    val result = withContext(Dispatchers.Default) { checkPin(entered) }
                    busy = false
                    if (result == LockVault.PinResult.Ok) {
                        pin = ""
                        message = null
                        if (verifyOnly) finish(entered) else step = 1
                    } else {
                        lockout = vault.lockoutRemaining()
                        wrong(if (result == LockVault.PinResult.NotTried) R.string.lock_no_answer else R.string.lock_wrong_pin)
                    }
                }
            }
            1 -> {
                if (pin.length < LockVault.PIN_MIN) return
                if (isObviousPin(pin)) {
                    wrong(R.string.lock_too_easy)
                    return
                }
                first = pin
                pin = ""
                message = null
                step = 2
            }
            else -> {
                if (pin != first) {
                    first = ""
                    step = 1
                    wrong(R.string.lock_mismatch)
                    return
                }
                finish(pin)
            }
        }
    }

    PinPadScreen(
        title = title,
        message = when {
            saving -> stringResource(R.string.lock_saving)
            lockout > 0 -> lockoutText(lockout)
            message != null -> stringResource(message!!)
            step == 0 -> stringResource(R.string.lock_current_pin)
            step == 1 -> intro
            else -> stringResource(R.string.lock_repeat_pin)
        },
        isError = !saving && (lockout > 0 || message != null),
        pin = pin,
        shake = shake.value,
        checking = busy,
        enabled = !busy && lockout == 0L,
        onDigit = { d -> if (pin.length < LockVault.PIN_MAX) { message = null; pin += d } },
        onBackspace = { pin = pin.dropLast(1) },
        onConfirm = ::next,
        showConfirm = pin.length >= LockVault.PIN_MIN,
        confirmLabel = stringResource(if (step == 2 || (step == 0 && verifyOnly)) R.string.lock_done else R.string.lock_next),
        bottom = { if (cancellable) TextButton(onClick = onCancel, enabled = !busy) { Text(stringResource(R.string.lock_cancel)) } },
    )
}

/** The PIN pad screen every lock screen and PIN step uses (Ctrl / Signal layout). */
@Composable
fun PinPadScreen(
    title: String,
    message: String,
    isError: Boolean,
    pin: String,
    shake: Float,
    checking: Boolean,
    enabled: Boolean,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onConfirm: () -> Unit,
    showConfirm: Boolean,
    confirmLabel: String = stringResource(R.string.lock_ok),
    minDots: Int = LockVault.PIN_MIN,
    onFingerprint: (() -> Unit)? = null,
    bottom: @Composable () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    // The PIN pad is never in screenshots, screen recordings or casting, whatever the app's setting says:
    // a recording would show which keys were pressed.
    KeepOutOfScreenshots()
    Surface(Modifier.fillMaxSize(), color = CtrlColors.Background, contentColor = CtrlColors.Text) {
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding()) {
            // Low and wide (the phone on its side): the digits next to the dots, or they would be below the edge.
            val low = maxHeight < 480.dp && maxWidth > maxHeight
            val gap = if (low) 8.dp else 12.dp
            val head: @Composable () -> Unit = {
                if (!low) {
                    Spacer(Modifier.height(48.dp))
                    LockBadge()
                    Spacer(Modifier.height(28.dp))
                }
                Text(stringResource(R.string.signal_lock_brand).uppercase(), style = CtrlType.Label.copy(letterSpacing = 0.18.em), color = CtrlColors.Muted)
                Spacer(Modifier.height(8.dp))
                Text(
                    title,
                    fontFamily = SystemSans,
                    fontSize = 36.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.035).em,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isError) CtrlColors.Error else CtrlColors.Muted,
                    textAlign = TextAlign.Center,
                    minLines = 2,
                    modifier = Modifier.widthIn(max = 340.dp).keepsHeight(),
                )
                Spacer(Modifier.height(28.dp))
                Box(Modifier.height(20.dp).offset { IntOffset(shake.roundToInt(), 0) }, contentAlignment = Alignment.Center) {
                    if (checking) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = CtrlColors.AccentText)
                    else Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        repeat(maxOf(pin.length, minDots)) { i ->
                            val shape = RoundedCornerShape(5.dp)
                            if (i < pin.length) {
                                Box(Modifier.size(14.dp).clip(shape).background(CtrlColors.Accent))
                            } else {
                                Box(Modifier.size(14.dp).border(2.dp, CtrlColors.PinEmpty, shape))
                            }
                        }
                    }
                }
            }
            val keys: @Composable () -> Unit = {
                Column(Modifier.widthIn(max = 420.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
                    listOf("123", "456", "789").forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            row.forEach { d ->
                                DigitKey(d.toString(), enabled, Modifier.weight(1f)) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDigit(d)
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
                        // Left key: fingerprint on the lock screen, otherwise the confirm key.
                        if (onFingerprint != null) {
                            OutlineKey(stringResource(R.string.lock_use_fingerprint), enabled, Modifier.weight(1f), onFingerprint) {
                                Icon(Icons.Outlined.Fingerprint, null, Modifier.size(26.dp))
                            }
                        } else {
                            OutlineKey(confirmLabel, enabled && showConfirm, Modifier.weight(1f), onConfirm) {
                                Text(confirmLabel, fontFamily = SystemSans, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 16.sp, stepSize = 1.sp))
                            }
                        }
                        DigitKey("0", enabled, Modifier.weight(1f)) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDigit('0')
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .height(LocalKeyHeight.current)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(enabled = enabled && pin.isNotEmpty(), role = Role.Button, onClick = onBackspace),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.Backspace,
                                stringResource(R.string.lock_delete),
                                Modifier.size(24.dp),
                                tint = CtrlColors.Muted.copy(alpha = if (enabled && pin.isNotEmpty()) 1f else 0.4f),
                            )
                        }
                    }
                    // With fingerprint on the left key, a PIN that's long enough is confirmed here.
                    if (onFingerprint != null && showConfirm) {
                        CtrlButton(onClick = onConfirm, enabled = enabled, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text(confirmLabel) }
                    }
                }
                Spacer(Modifier.height(if (low) 4.dp else 12.dp))
                bottom()
            }
            if (low) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) { head() }
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) { CompositionLocalProvider(LocalKeyHeight provides 56.dp) { keys() } }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 32.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    head()
                    Spacer(Modifier.height(40.dp))
                    keys()
                }
            }
        }
    }
}

/** As tall as the tallest it was at this width: a long message that goes away at the first digit doesn't move the keys under your finger. */
@Composable
internal fun Modifier.keepsHeight(): Modifier {
    val was = remember { TallestAtWidth() }
    return layout { content, room ->
        val p = content.measure(room)
        layout(p.width, was.with(room.maxWidth, p.height)) { p.place(0, 0) }
    }
}

internal class TallestAtWidth {
    private var width = -1
    private var height = 0

    fun with(atWidth: Int, tall: Int): Int {
        height = if (atWidth == width) maxOf(height, tall) else tall
        width = atWidth
        return height
    }
}


/** How tall the keys are: lower when the phone is on its side. */
private val LocalKeyHeight = compositionLocalOf { 68.dp }

@Composable
private fun DigitKey(label: String, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .height(LocalKeyHeight.current)
            .background(CtrlColors.Surface, shape)
            .border(1.dp, CtrlColors.CardBorder, shape)
            // After the background: drawn inside the clip, it was gone once a pressed key had been disabled and enabled again.
            .clip(shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            fontFamily = JetBrainsMono,
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium,
            color = CtrlColors.Text.copy(alpha = if (enabled) 1f else 0.4f),
        )
    }
}

/** A keypad key outlined in the accent colour (fingerprint, or the confirm key). */
@Composable
private fun OutlineKey(description: String, enabled: Boolean, modifier: Modifier, onClick: () -> Unit, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    val tint = if (enabled) CtrlColors.AccentText else CtrlColors.AccentText.copy(alpha = 0.35f)
    Box(
        modifier
            .height(LocalKeyHeight.current)
            .clip(shape)
            .border(1.dp, tint, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides tint) { content() }
    }
}
