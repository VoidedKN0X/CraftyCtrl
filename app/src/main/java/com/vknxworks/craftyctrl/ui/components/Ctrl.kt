@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.vknxworks.craftyctrl.ui.components
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.onFocusedBoundsChanged
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.runtime.DisposableEffect
import android.view.WindowManager
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.vknxworks.craftyctrl.ui.theme.LocalCtrlColors
import androidx.compose.ui.unit.offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vknxworks.craftyctrl.ui.theme.IslandShapes
import com.vknxworks.craftyctrl.ui.theme.glass
import com.vknxworks.craftyctrl.ui.theme.glassBarFill
import com.vknxworks.craftyctrl.ui.theme.islandToggle
import com.vknxworks.craftyctrl.ui.theme.islandTrack
import com.vknxworks.craftyctrl.ui.theme.islandBar
import com.vknxworks.craftyctrl.ui.theme.islandInset

import com.vknxworks.craftyctrl.ui.theme.pulseBackground
import androidx.compose.ui.draw.shadow
import com.vknxworks.craftyctrl.ui.theme.PulseColors
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBoxScope
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.vknxworks.craftyctrl.R
import com.vknxworks.craftyctrl.ui.IslandTab
import com.vknxworks.craftyctrl.ui.pressScale
import com.vknxworks.craftyctrl.ui.theme.CtrlColors
import com.vknxworks.craftyctrl.ui.theme.CtrlType
import com.vknxworks.craftyctrl.ui.theme.SystemSans
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible

// The "Ctrl / Signal" building blocks shared by every Ctrl app: top bars, cards, hero card, list rows,
// bottom bar, switch, buttons, text fields, dialogs and sheets.

val CardShape = RoundedCornerShape(22.dp)
val HeroShape = RoundedCornerShape(26.dp)
val ControlShape = RoundedCornerShape(16.dp)
val SquareShape = RoundedCornerShape(14.dp)
val BadgeShape = RoundedCornerShape(10.dp)
private val DialogShape = RoundedCornerShape(26.dp)
private val SheetShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)

/** The 1 dp hairline round every card. */
val CtrlCardBorder: BorderStroke
    @Composable @ReadOnlyComposable get() = BorderStroke(1.dp, CtrlColors.CardBorder)

/** Room the floating bottom bar takes above the navigation bar (64 bar + 12 margin + a little air). */
val CtrlBottomBarSpace: Dp = 84.dp

// ---------------------------------------------------------------- text

/** "CRAFTY/CTRL" with the slash in the accent colour. */
@Composable
fun CtrlWordmark(name: String, modifier: Modifier = Modifier) {
    androidx.compose.material3.Text(name.lowercase().replaceFirstChar { it.uppercase() } + "Ctrl", modifier = modifier, style = androidx.compose.material3.MaterialTheme.typography.titleSmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** Section label: JetBrains Mono 11, upper case, wide tracking, muted. */
@Composable
fun CtrlLabel(text: String, modifier: Modifier = Modifier, color: Color = CtrlColors.Muted) {
    Text(text, style = CtrlType.Label, color = color, modifier = modifier, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

// ---------------------------------------------------------------- top bars

/** A 44 dp rounded-square button with a hairline border, used for back, close and header actions. */
@Composable
fun CtrlIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = CtrlColors.Text,
) {
    Box(
        modifier
            .size(44.dp)
            .clip(SquareShape)
            .background(CtrlColors.Surface)
            .border(1.dp, CtrlColors.ControlBorder, SquareShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .alpha(if (enabled) 1f else 0.4f),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription, Modifier.size(20.dp), tint = tint) }
}

@Composable
fun CtrlBackButton(onClick: () -> Unit, enabled: Boolean = true) {
    CtrlIconButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back), onClick, enabled = enabled)
}

/**
 * The profile picture at the top right: a 44 dp rounded square with initials (or the placeholder figure),
 * and a small accent square at the corner while connected. Opens the profile page.
 */
@Composable
fun CtrlAvatar(username: String?, onClick: () -> Unit, connected: Boolean = true) {
    val label = stringResource(R.string.account_and_settings)
    val initials = username?.trim()?.takeIf { it.isNotEmpty() }?.let { initialsOf(it) }
    Box(Modifier.size(44.dp)) {
        Box(
            Modifier
                .size(44.dp)
                .clip(SquareShape)
                .background(CtrlColors.Surface)
                .border(1.dp, CtrlColors.ControlBorder, SquareShape)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            if (initials == null) {
                Icon(Icons.Outlined.AccountCircle, null, Modifier.size(22.dp), tint = CtrlColors.Text)
            } else {
                Text(initials, fontFamily = SystemSans, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CtrlColors.Text)
            }
        }
        if (connected) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(3.dp, 3.dp)
                    .size(10.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(CtrlColors.Background)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(CtrlColors.Accent),
            )
        }
    }
}

/** Up to two initials: "alice" -> "AL", "Alice Smith" -> "AS". */
fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("[\\s._-]+")).filter { it.isNotEmpty() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        else -> name.trim().take(2).uppercase()
    }
}

/** Main-screen top bar: the wordmark on the left, actions and the profile picture on the right. No fill. */
@Composable
fun CtrlMainTopBar(
    name: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CtrlWordmark(name, Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** Sub-screen top bar: a square back button and the title in the system font, on the background (no fill). */
@Composable
fun CtrlTopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .pulseBackground()
            .statusBarsPadding()
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        navigationIcon()
        Spacer(Modifier.width(14.dp))
        Box(Modifier.weight(1f)) {
            CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) {
                ProvideTextStyle(MaterialTheme.typography.titleLarge) { title() }
            }
        }
        CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
        }
    }
}

// ---------------------------------------------------------------- cards

/** Secondary card: surface fill, 1 dp border, 22 dp corners. An optional mono label heads it. */
@Composable
fun CtrlCard(
    title: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    content: @Composable () -> Unit,
) {
    val colors = CardDefaults.cardColors(containerColor = Color.Transparent, contentColor = CtrlColors.Text)
    val body: @Composable () -> Unit = {
        Column(Modifier.padding(padding).islandInset(padding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (title != null) CtrlLabel(title)
            content()
        }
    }
    if (onClick != null) {
        Card(onClick = onClick, shape = IslandShapes.Island, colors = colors, border = null, modifier = modifier.fillMaxWidth().glass()) { body() }
    } else {
        Card(shape = IslandShapes.Island, colors = colors, border = null, modifier = modifier.fillMaxWidth().glass()) { body() }
    }
}

/**
 * The hero card, for the one most important thing on a screen: accent fill, near-black content,
 * a mono label row on top and (usually) a giant number below.
 */
@Composable
fun CtrlHeroCard(
    label: String,
    modifier: Modifier = Modifier,
    trailingLabel: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = CtrlType.Label.copy(fontWeight = FontWeight.SemiBold), color = CtrlColors.Text, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (trailingLabel != null) {
                    Text(trailingLabel, style = CtrlType.Label.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp), color = CtrlColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            content()
        }
    }
}

/** The giant readout: "23" with a smaller "%" (or "/ 20") after it. */
@Composable
fun HeroNumber(value: String, unit: String? = null, color: Color = LocalContentColor.current) {
    Text(
        buildAnnotatedString {
            append(value)
            if (unit != null) withStyle(SpanStyle(fontSize = 28.sp, letterSpacing = 0.sp)) { append(unit) }
        },
        style = CtrlType.Hero,
        color = color,
        maxLines = 1, overflow = TextOverflow.Ellipsis, autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = CtrlType.Hero.fontSize * 0.6f, maxFontSize = CtrlType.Hero.fontSize, stepSize = 1.sp),
    )
}

/** Hero bar sparkline: the newest few bars at full strength. */
@Composable
fun HeroBars(values: List<Float>, max: Float = 100f, modifier: Modifier = Modifier, color: Color = CtrlColors.Text, count: Int = 24) {
    val shown = values.takeLast(count)
    Row(modifier.fillMaxWidth().height(34.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
        repeat(count - shown.size) { Box(Modifier.weight(1f).fillMaxHeight(0.06f).clip(RoundedCornerShape(2.dp)).background(color.copy(alpha = 0.18f))) }
        shown.forEachIndexed { i, v ->
            val f = (v / max).coerceIn(0.06f, 1f)
            val recent = i >= shown.size - 4
            Box(Modifier.weight(1f).fillMaxHeight(f).clip(RoundedCornerShape(2.dp)).background(color.copy(alpha = if (recent) 1f else 0.55f)))
        }
    }
}

/** A metric card: mono label, a 30 sp value with a muted unit, and an optional progress bar. */
@Composable
fun CtrlMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    fraction: Float? = null,
    barColor: Color = CtrlColors.Text,
    caption: String? = null,
) {
    Column(
        modifier.clip(CardShape).padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CtrlLabel(label)
        // The number gets smaller before anything is cut off: "540.0 GB / 1.0 TB" in a half-width card read
        // "540.0 GB / 1…". The line keeps the full size's height, so two cards side by side stay level.
        Box(Modifier.fillMaxWidth().height(with(LocalDensity.current) { CtrlType.Metric.lineHeight.toDp() }), contentAlignment = Alignment.BottomStart) {
            Text(
                buildAnnotatedString {
                    append(value)
                    if (unit != null) withStyle(SpanStyle(fontSize = 14.sp, color = CtrlColors.Muted, letterSpacing = 0.sp)) { append(unit) }
                },
                style = CtrlType.Metric,
                color = CtrlColors.Text,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = CtrlType.Metric.fontSize, stepSize = 1.sp),
            )
        }
        if (fraction != null) CtrlProgress(fraction, color = barColor)
        if (caption != null) {
            Text(caption, style = MaterialTheme.typography.bodySmall, color = CtrlColors.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** 6 dp progress bar with 3 dp corners. */
@Composable
fun CtrlProgress(fraction: Float, modifier: Modifier = Modifier, color: Color = CtrlColors.Text) {
    val f by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(500), label = "progress")
    Box(modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(percent = 50)).background(CtrlColors.Track)) {
        Box(Modifier.fillMaxWidth(f).fillMaxHeight().clip(RoundedCornerShape(percent = 50)).background(color))
    }
}

/** 8 dp status square with 2 dp corners. */
@Composable
fun StatusSquare(color: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(modifier.size(size).clip(RoundedCornerShape(2.dp)).background(color))
}

/**
 * A plain list row: muted mono meta on the left, the title (and an optional line under it), then a mono
 * status in the accent colour (active) or grey, with a status square. A 1 dp divider runs along the top.
 */
@Composable
fun CtrlListRow(
    title: String,
    modifier: Modifier = Modifier,
    meta: String? = null,
    subtitle: String? = null,
    status: String? = null,
    statusColor: Color = CtrlColors.Inactive,
    divider: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    // At very large text the left column only showed the start of the meta (":255…"): it goes in front of the second line.
    val large = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.5f
    val second = if (large) listOfNotNull(meta, subtitle?.takeIf { it.isNotBlank() }).joinToString(" · ") else subtitle
    val lines = if (large) 2 else 1
    Column(modifier.fillMaxWidth()) {
        if (divider) Box(Modifier.fillMaxWidth().height(1.dp).background(CtrlColors.Divider))
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (meta != null && !large) {
                Text(meta, style = CtrlType.MonoSmall, color = CtrlColors.Muted, maxLines = 1, modifier = Modifier.widthIn(min = 30.dp, max = 72.dp), overflow = TextOverflow.Ellipsis)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontFamily = SystemSans, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = CtrlColors.Text, maxLines = lines, overflow = TextOverflow.Ellipsis)
                if (!second.isNullOrBlank()) {
                    Text(second, style = CtrlType.MonoSmall, color = CtrlColors.Muted, maxLines = lines, overflow = TextOverflow.Ellipsis)
                }
            }
            if (status != null) {
                Text(status.uppercase(), style = CtrlType.MonoStatus, color = statusColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                StatusSquare(statusColor)
            }
        }
    }
}

// ---------------------------------------------------------------- bottom bar

/**
 * Floating bottom bar: 64 dp tall, 20 dp from the sides and 12 dp above the navigation bar, 22 dp corners,
 * the surface colour at 92 %, 1 dp border. The selected tab is an accent rounded rectangle with icon and
 * label; the others are icons only.
 */
@Composable
fun CtrlBottomBar(
    tabs: List<IslandTab>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(percent = 50)
    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(
            Modifier
                // Pulse: a floating pill only as wide as its tabs, translucent, with a soft shadow.
                .shadow(24.dp, shape, ambientColor = Color.Black.copy(alpha = 0.4f), spotColor = Color.Black.copy(alpha = 0.4f))
                .height(60.dp)
                .clip(shape)
                .islandBar(shape)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            tabs.forEach { t ->
                val isSel = t.index == selected
                val bg by animateColorAsState(if (isSel) PulseColors.TabFill else Color.Transparent, label = "tabBg")
                val tint by animateColorAsState(if (isSel) PulseColors.TabInk else CtrlColors.Muted, label = "tabTint")
                val src = remember { MutableInteractionSource() }
                Row(
                    // The selected tab's label gives way first (big fonts, display size, long translations): the
                    // other tabs keep their 48 dp and are never squeezed out of the bar.
                    (if (isSel) Modifier.weight(1f, fill = false) else Modifier)
                        .then(if (isSel) Modifier else Modifier.width(48.dp))
                        .height(48.dp)
                        .pressScale(src, 0.9f)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(bg)
                        .clickable(src, indication = null, role = Role.Tab) {
                            if (!isSel) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(t.index)
                        }
                        .semantics { contentDescription = t.label }
                        .padding(horizontal = if (isSel) 14.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    BadgedBox(badge = {
                        if (t.badge > 0) Badge(containerColor = CtrlColors.Error, contentColor = PulseColors.TabInk) { Text(if (t.badge > 99) "99+" else "${t.badge}") }
                    }) {
                        Icon(t.icon, null, Modifier.size(if (isSel) 18.dp else 20.dp), tint = tint)
                    }
                    if (isSel) TabLabel(t.label, androidx.compose.ui.text.TextStyle(fontFamily = SystemSans, fontSize = 14.sp, fontWeight = FontWeight.SemiBold), tint)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- controls

/**
 * Rounded-rectangle switch: 52 x 32 dp track with 10 dp corners and 4 dp padding, a 24 dp knob with 7 dp corners.
 * On: accent track, near-black knob. Off: dark track, grey knob. Announced as a switch.
 */
@Composable
fun CtrlSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val knobX by animateDpAsState(if (checked) 20.dp else 0.dp, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium), label = "knob")
    // In light mode the darker accent: a white knob on the pale one is hard to see.
    val on = if (LocalCtrlColors.current.isDark) CtrlColors.Accent else CtrlColors.AccentText
    val track by animateColorAsState(if (checked) on else CtrlColors.SwitchOff, label = "track")
    val knob by animateColorAsState(if (checked) Color.White else CtrlColors.Inactive, label = "knobColor")
    Box(
        modifier
            .minimumInteractiveComponentSize()
            .then(
                if (onCheckedChange != null) {
                    Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = islandToggle(onCheckedChange))
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(52.dp, 32.dp)
                .alpha(if (enabled) 1f else 0.4f)
                .clip(RoundedCornerShape(percent = 50))
                .islandTrack(checked, track)
                .padding(4.dp),
        ) {
            Box(Modifier.offset(x = knobX).size(24.dp).clip(RoundedCornerShape(percent = 50)).background(knob))
        }
    }
}

/** Primary button: accent fill, near-black text, 16 dp corners. */
@Composable
fun CtrlButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = ControlShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = PulseColors.Strong,
            contentColor = PulseColors.OnStrong,
            disabledContainerColor = CtrlColors.Raised,
            disabledContentColor = CtrlColors.Inactive,
        ),
        contentPadding = contentPadding,
        content = content,
    )
}

/** Secondary button: surface fill with a 1 dp border, 16 dp corners. */
@Composable
fun CtrlSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    colors: ButtonColors? = null,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = ControlShape,
        colors = colors ?: ButtonDefaults.outlinedButtonColors(
            containerColor = CtrlColors.Surface,
            contentColor = CtrlColors.Text,
            disabledContainerColor = CtrlColors.Surface,
            disabledContentColor = CtrlColors.Inactive,
        ),
        border = BorderStroke(1.dp, CtrlColors.ControlBorder),
        contentPadding = contentPadding,
        content = content,
    )
}

/** Text field: surface fill, 1 dp border, 16 dp corners; accent border and cursor while focused. */
@Composable
fun CtrlTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    // Kept for older call sites; Signal text fields always use 16 dp corners (no pills).
    @Suppress("UNUSED_PARAMETER") shape: Shape? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        shape = ControlShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CtrlColors.Surface,
            unfocusedContainerColor = CtrlColors.Surface,
            disabledContainerColor = CtrlColors.Surface,
            errorContainerColor = CtrlColors.Surface,
            focusedBorderColor = CtrlColors.AccentText,
            unfocusedBorderColor = CtrlColors.ControlBorder,
            disabledBorderColor = CtrlColors.CardBorder,
            cursorColor = CtrlColors.AccentText,
            focusedLabelColor = CtrlColors.AccentText,
            unfocusedLabelColor = CtrlColors.Muted,
            focusedLeadingIconColor = CtrlColors.Muted,
            unfocusedLeadingIconColor = CtrlColors.Muted,
            focusedTrailingIconColor = CtrlColors.Muted,
            unfocusedTrailingIconColor = CtrlColors.Muted,
            focusedPlaceholderColor = CtrlColors.Inactive,
            unfocusedPlaceholderColor = CtrlColors.Inactive,
        ),
    )
}

// ---------------------------------------------------------------- dialogs and sheets

/** Room above something that is only there now and then: none while it is empty. */
private fun Modifier.gapWhenShown(gap: Dp): Modifier = layout { measurable, constraints ->
    val space = gap.roundToPx()
    val shown = measurable.measure(constraints.offset(vertical = -space))
    if (shown.height == 0) layout(shown.width, 0) {} else layout(shown.width, shown.height + space) { shown.place(0, space) }
}

/** A title takes at most a quarter of the window, and scrolls beyond that: with the largest text and the phone on its side it left no room for the text below. */
@Composable
private fun titleWithRoom(title: @Composable () -> Unit, hasText: Boolean): @Composable () -> Unit {
    if (!hasText) return title
    val most = with(LocalDensity.current) { (LocalWindowInfo.current.containerSize.height / 4).toDp() }
    return { Box(Modifier.heightIn(max = most).verticalScroll(rememberScrollState())) { title() } }
}

/**
 * With the keyboard open, a question keeps to the room above it: Android only moved it up as far as the field, and the
 * buttons stayed behind the keyboard. Android works out the place of a small window again only when it's asked to.
 */
@Composable
private fun KeyboardRoom(onChange: (Boolean) -> Unit) {
    val view = LocalView.current
    val window = (view.parent as? DialogWindowProvider)?.window ?: return
    @Suppress("DEPRECATION")
    SideEffect { window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE) }
    DisposableEffect(window) {
        var open = false
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { v, insets ->
            val now = insets.isVisible(WindowInsetsCompat.Type.ime())
            if (now != open) {
                open = now
                onChange(now)
                v.post { if (v.isAttachedToWindow) window.attributes = window.attributes }
            }
            ViewCompat.onApplyWindowInsets(v, insets)
        }
        onDispose { ViewCompat.setOnApplyWindowInsetsListener(window.decorView, null) }
    }
}

/** Title, text and, on its side with the keyboard open, the buttons in one scrolling part. The text keeps its place here in every case: moved elsewhere, its field would lose the focus. */
@Composable
private fun AllScrolls(title: (@Composable () -> Unit)?, text: (@Composable () -> Unit)?, scrolls: Boolean, buttons: (@Composable () -> Unit)?) {
    val scroll = rememberScrollState()
    val tight = buttons != null
    val density = LocalDensity.current
    val view = LocalView.current
    val frame = remember { android.graphics.Rect() }
    var inside by remember { mutableStateOf<LayoutCoordinates?>(null) }
    // Where the field with the focus stands in the scrolling part, from its top.
    var field by remember { mutableStateOf<IntRange?>(null) }
    LaunchedEffect(tight, field, scroll.viewportSize) {
        val f = field ?: return@LaunchedEffect
        if (!tight) return@LaunchedEffect
        val margin = with(density) { 8.dp.roundToPx() }
        val room = scroll.viewportSize
        // Android moves the field itself as the keyboard comes up, not always far enough, and that ends a movement of this one:
        // it looks each time things have come to rest, until the field was in sight twice.
        var seen = 0
        while (seen < 2) {
            delay(120)
            snapshotFlow { scroll.isScrollInProgress }.first { !it }
            val top = f.first - margin
            val end = f.last + margin
            val to = when {
                end - top > room -> scroll.value.coerceIn(top, end - room)
                top < scroll.value -> top
                end - room > scroll.value -> end - room
                else -> scroll.value
            }.coerceIn(0, scroll.maxValue)
            if (to == scroll.value) seen++ else {
                seen = 0
                try { scroll.animateScrollTo(to) } catch (e: CancellationException) { currentCoroutineContext().ensureActive() }
            }
        }
    }
    Column(
        // Android measures a small window twice, first as if there were no keyboard: then everything fits, and what was scrolled jumped back to the top.
        // So this never takes more than the part of the window above the keyboard leaves (24 dp above, and 24 dp each under the text and at the end).
        // Without buttons under the text, the 24 dp there are the field's.
        (if (tight) Modifier.layout { m, c ->
            val gap = 24.dp.roundToPx()
            view.getWindowVisibleDisplayFrame(frame)
            val most = minOf(c.maxHeight, frame.height() - 3 * gap).coerceAtLeast(gap)
            val p = m.measure(c.copy(minHeight = 0, maxHeight = most + gap))
            layout(p.width, minOf(p.height, most)) { p.place(0, 0) }
        } else Modifier)
            .onFocusedBoundsChanged { at ->
                val here = inside
                field = if (at == null || here == null || !at.isAttached || !here.isAttached) null else here.localPositionOf(at, Offset.Zero).y.toInt().let { it..(it + at.size.height) }
            }
            .then(if (scrolls) Modifier.verticalScroll(scroll) else Modifier)
            .onPlaced { inside = it },
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        title?.let { CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) { ProvideTextStyle(MaterialTheme.typography.headlineSmall, it) } }
        // A part of the text that scrolls by itself needs a limit here. A list longer than this one scrolls by itself.
        Box(if (scrolls) Modifier.heightIn(max = 4000.dp) else Modifier) { text?.invoke() }
        buttons?.let { Box(Modifier.align(Alignment.End)) { it() } }
    }
}

/** Dialog: surface fill, 26 dp corners, 1 dp border. Same slots as Material's AlertDialog. */
@Composable
fun CtrlDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties(),
    // A destructive confirmation (delete, restore, Forgot PIN?): other apps' floating windows are hidden over it
    // while it shows.
    sensitive: Boolean = false,
    // The text scrolls when large letters or a phone on its side leave too little room, on a low screen together
    // with the title. Not for a text with its own scrolling.
    scrolls: Boolean = false,
    // Stays in sight under a text that scrolls, such as the reason of a refusal.
    under: (@Composable () -> Unit)? = null,
    // The app lock's own dialogs ("Forgot PIN?"): also hidden from apps that misuse accessibility.
    lockDialog: Boolean = false,
) {
    val low = scrolls && text != null && with(LocalDensity.current) { fontScale >= 1.3f || LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    // On its side with the keyboard open there is room for the field or for the buttons, not for both: the buttons then come after the field.
    var keysOpen by remember { mutableStateOf(false) }
    val tight = keysOpen && scrolls && text != null && with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    val buttons = @Composable {
        // Under each other when they don't fit beside each other. Material's own row lets a button of two lines touch the next.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), itemVerticalAlignment = Alignment.CenterVertically) {
            dismissButton?.invoke()
            confirmButton()
        }
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            if (sensitive || lockDialog) com.vknxworks.craftyctrl.ui.lock.SensitiveWindowEffect(sensitiveData = lockDialog)
            KeyboardRoom { keysOpen = it }
            if (!tight) buttons()
        },
        modifier = (if (low) modifier.padding(horizontal = 16.dp) else modifier).border(1.dp, CtrlColors.CardBorder, DialogShape),
        icon = icon.takeUnless { low },
        title = if (low) null else title?.let { titleWithRoom(it, text != null && !scrolls) },
        text = if (!scrolls || text == null) text else ({
            Column {
                Box(Modifier.weight(1f, fill = false)) { AllScrolls(title.takeIf { low }, text, scrolls = true, if (tight) buttons else null) }
                if (under != null) Box(Modifier.gapWhenShown(12.dp).verticalScroll(rememberScrollState())) { under() }
            }
        }),
        shape = DialogShape,
        containerColor = CtrlColors.Surface,
        iconContentColor = CtrlColors.AccentText,
        titleContentColor = CtrlColors.Text,
        textContentColor = CtrlColors.Muted,
        tonalElevation = 0.dp,
        // Wider on a low screen or with large text: more of the text is in sight, and a button's words stay together.
        properties = if (!low) properties else DialogProperties(
            dismissOnBackPress = properties.dismissOnBackPress,
            dismissOnClickOutside = properties.dismissOnClickOutside,
            securePolicy = properties.securePolicy,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = properties.decorFitsSystemWindows,
        ),
    )
}

/** A sheet is a window of its own, and Material sets the colour of its status bar letters only once: they follow a change between light and dark here. */
@Composable
private fun SheetBars() {
    val view = LocalView.current
    val dark = LocalCtrlColors.current.isDark
    SideEffect {
        (view.parent as? DialogWindowProvider)?.window?.let { w ->
            WindowCompat.getInsetsController(w, view).run { isAppearanceLightStatusBars = !dark; isAppearanceLightNavigationBars = !dark }
        }
    }
}

/**
 * Bottom sheet: surface fill and 26 dp top corners, with no outline (the scrim separates it). A border modifier
 * here would be drawn before the sheet's own offset, so it showed up as a grey box partway down the screen.
 */
@Composable
fun CtrlSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(),
    containerColor: Color = CtrlColors.Surface,
    /** The page's messages, for a sheet that stays open when something is refused. */
    messages: PageMessages? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        modifier = panelTop(),
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = SheetShape,
        containerColor = containerColor,
        contentColor = CtrlColors.Text,
        tonalElevation = 0.dp,
    ) {
        SheetBars()
        if (messages == null) {
            content()
        } else {
            Box {
                Column(content = content)
                PageMessagesOver(messages, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding())
            }
        }
    }
}

// ---------------------------------------------------------------- popup menus

private val MenuShape = RoundedCornerShape(16.dp)

/**
 * Popup menu: a flat surface with 16 dp corners and a 1 dp border, and no shadow or tonal tint (Material's
 * shadow is drawn inside the popup window and showed up as a grey box). Items keep Material's item colours,
 * which map to the palette's text and muted colours.
 */
@Composable
fun CtrlDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        offset = offset,
        shape = MenuShape,
        containerColor = CtrlColors.Surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, CtrlColors.CardBorder),
        content = content,
    )
}

/** The exposed (text-field) version of [CtrlDropdownMenu]. */
@Composable
fun ExposedDropdownMenuBoxScope.CtrlExposedDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = MenuShape,
        containerColor = CtrlColors.Surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, CtrlColors.CardBorder),
        content = content,
    )
}

/**
 * The selected tab's name next to its icon, only when it fits whole in the room the bar has left (large text,
 * display size, long translations): a cut-off "Cal…" helps nobody, and the other tabs keep their 48 dp. Decided on
 * every layout, so it comes back as soon as there's room again.
 */
@Composable
private fun TabLabel(label: String, style: androidx.compose.ui.text.TextStyle, color: Color) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    androidx.compose.foundation.layout.BoxWithConstraints {
        val gap = with(androidx.compose.ui.platform.LocalDensity.current) { 8.dp.roundToPx() }
        val width = measurer.measure(label, style, maxLines = 1, softWrap = false).size.width
        if (gap + width <= constraints.maxWidth) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(8.dp))
                Text(label, style = style, color = color, maxLines = 1, softWrap = false)
            }
        }
        // Not shown: the tab itself already carries its name for TalkBack.
    }
}

/** The keyboard is open on a phone on its side: there is room for a page's title or for the field under it, not for both. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun keyboardOnItsSide(): Boolean =
    WindowInsets.isImeVisible && with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }

/**
 * The room above a panel. Without it, a panel pads its own top by how near it is to the edge, which changes its height,
 * which moves it again: one that is almost as tall as the screen never came to rest, and didn't react to taps any more.
 */
@Composable
fun panelTop(): Modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
