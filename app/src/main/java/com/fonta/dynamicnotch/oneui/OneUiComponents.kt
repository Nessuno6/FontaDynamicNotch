package com.fonta.dynamicnotch.oneui

import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.fonta.dynamicnotch.notch.SemBlur
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class OneUiAction(val icon: Painter, val label: String, val onClick: () -> Unit)

/** Grouped flat card: `#FCFCFF` / `#17171A`, 26dp radius, zero border or shadow. */
@Composable
fun OneUiCardGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(OneUiShapes.Card).background(OneUi.colors.surface),
        content = content,
    )
}

/** Small gray section label between cards (24dp total inset inside 10dp-margined page). */
@Composable
fun OneUiSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = OneUi.type.sectionLabel,
        color = OneUi.colors.onSurfaceVariant,
        modifier = modifier.padding(start = 14.dp, top = 16.dp, bottom = 8.dp),
    )
}

/** One UI hairline divider aligned to content start (or text start when [insetStart] overrides). */
@Composable
fun OneUiHairlineDivider(insetStart: Dp = 16.dp, insetEnd: Dp = 16.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = insetStart, end = insetEnd),
        thickness = 0.5.dp,
        color = OneUi.colors.divider,
    )
}

/**
 * Settings-grade list row with optional 28dp coloured icon disc, accent-blue value, gray summary,
 * no trailing chevron, and inset hairline divider.
 */
@Composable
fun OneUiListRow(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    value: String? = null,
    leadingIcon: Painter? = null,
    leadingCircleColor: Color? = null,
    selected: Boolean = false,
    showDivider: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val c = OneUi.colors
    val rowBg = if (selected) c.selectedCapsule else Color.Transparent
    val rowShape = if (selected) OneUiShapes.TileSmall else RectangleShape
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .then(if (selected) Modifier.padding(horizontal = 6.dp, vertical = 2.dp).clip(rowShape).background(rowBg) else Modifier)
                .heightIn(min = if (summary != null || value != null) OneUiDimens.ListRowDouble else OneUiDimens.ListRowSingle)
                .then(
                    if (onClick != null) Modifier.recoilClickable(RecoilKind.List, rowShape, onClick = onClick)
                    else Modifier,
                )
                .padding(horizontal = if (selected) 10.dp else 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                if (leadingCircleColor != null) {
                    Box(Modifier.size(28.dp).background(leadingCircleColor, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(leadingIcon, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Icon(leadingIcon, null, tint = c.onSurface, modifier = Modifier.size(OneUiDimens.IconSize))
                }
                Spacer(Modifier.width(16.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = OneUi.type.listPrimary, color = c.onSurface)
                if (value != null) Text(value, style = OneUi.type.listSecondary, color = c.accent)
                if (summary != null) Text(summary, style = OneUi.type.listSecondary, color = c.onSurfaceVariant)
            }
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                trailing()
            }
        }
        if (showDivider) {
            OneUiHairlineDivider(insetStart = if (leadingIcon != null) 60.dp else 16.dp)
        }
    }
}

/** One UI 9 switch: 40x22dp capsule track (outline+hollow thumb OFF, filled accent+white thumb ON). */
@Composable
fun OneUiSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = OneUi.colors
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(OneUiDuration.Switch, easing = OneUiEasing.Default),
        label = "oneUiSwitch",
    )
    val trackW = 40.dp
    val trackH = 22.dp
    val thumbSize = 14.dp
    val thumbX by animateDpAsState(
        targetValue = if (checked) trackW - thumbSize - 4.dp else 4.dp,
        animationSpec = tween(OneUiDuration.Switch, easing = OneUiEasing.Default),
        label = "oneUiSwitchX",
    )
    val trackOutline = if (c.isDark) OneUiGray.G50 else OneUiGray.G40
    Box(
        modifier
            .size(trackW, trackH)
            .clip(CircleShape)
            .background(if (checked) c.accent.copy(alpha = if (enabled) 1f else 0.4f) else Color.Transparent)
            .then(
                if (!checked) Modifier.border(1.5.dp, trackOutline.copy(alpha = if (enabled) 1f else 0.4f), CircleShape)
                else Modifier,
            )
            .recoilClickable(RecoilKind.Button, CircleShape, enabled = enabled, role = Role.Switch) {
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = thumbX)
                .size(thumbSize)
                .clip(CircleShape)
                .background(if (progress > 0.5f) OneUiGray.G01 else Color.Transparent)
                .then(
                    if (progress <= 0.5f) Modifier.border(1.5.dp, trackOutline.copy(alpha = if (enabled) 1f else 0.4f), CircleShape)
                    else Modifier,
                ),
        )
    }
}

/** Row with a One UI switch and full-row recoil feedback. */
@Composable
fun OneUiSwitchRow(
    title: String,
    checked: Boolean,
    summary: String? = null,
    showDivider: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    OneUiListRow(
        title = title,
        summary = summary,
        showDivider = showDivider,
        onClick = { onCheckedChange(!checked) },
        trailing = { OneUiSwitch(checked, onCheckedChange) },
    )
}

/** One UI radio row with custom circular ring and filled center dot. */
@Composable
fun OneUiRadioRow(
    title: String,
    selected: Boolean,
    summary: String? = null,
    showDivider: Boolean = true,
    onClick: () -> Unit,
) {
    val c = OneUi.colors
    val ringColor = if (selected) c.accent else c.onSurfaceTertiary
    OneUiListRow(
        title = title,
        summary = summary,
        showDivider = showDivider,
        onClick = onClick,
        trailing = {
            Box(
                Modifier
                    .size(22.dp)
                    .border(2.dp, ringColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(c.accent))
                }
            }
        },
    )
}

/** One UI 9 styled text field on a tonal `surfaceContainer` rounded tile. */
@Composable
fun OneUiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val c = OneUi.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (label != null) {
            Text(label, style = OneUi.type.listSecondary, color = c.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = OneUiDimens.InputPillHeight)
                .clip(OneUiShapes.TileSmall)
                .background(c.surfaceContainer)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(placeholder, style = OneUi.type.body, color = c.onSurfaceTertiary)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = OneUi.type.body.copy(color = c.onSurface),
                cursorBrush = SolidColor(c.accent),
                keyboardOptions = keyboardOptions,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** One UI 9 Settings slider: 6dp rounded track + circular thumb, 48dp touch area. */
@Composable
fun OneUiSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    val c = OneUi.colors
    val onChangeState by rememberUpdatedState(onValueChange)
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-5f)
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(((value - valueRange.start) / span).coerceIn(0f, 1f)) }
    val thumbScale by animateFloatAsState(
        targetValue = if (dragging) 1.15f else 1f,
        animationSpec = tween(if (dragging) OneUiDuration.RecoilPress else OneUiDuration.RecoilRelease, easing = OneUiEasing.Default),
        label = "sliderThumbScale",
    )
    val fraction = if (dragging) dragFraction else ((value - valueRange.start) / span).coerceIn(0f, 1f)

    fun snapFraction(raw: Float): Float {
        val clamped = raw.coerceIn(0f, 1f)
        if (steps <= 0) return clamped
        val totalSegments = steps + 1
        return (clamped * totalSegments).roundToInt().toFloat() / totalSegments
    }

    Canvas(
        modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(enabled, valueRange, steps) {
                if (!enabled) return@pointerInput
                detectTapGestures { pos ->
                    val pad = 10.dp.toPx()
                    val usable = (size.width - 2 * pad).coerceAtLeast(1f)
                    val f = snapFraction((pos.x - pad) / usable)
                    onChangeState(valueRange.start + f * span)
                }
            }
            .pointerInput(enabled, valueRange, steps) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { pos ->
                        dragging = true
                        val pad = 10.dp.toPx()
                        val usable = (size.width - 2 * pad).coerceAtLeast(1f)
                        val f = snapFraction((pos.x - pad) / usable)
                        dragFraction = f
                        onChangeState(valueRange.start + f * span)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val pad = 10.dp.toPx()
                        val usable = (size.width - 2 * pad).coerceAtLeast(1f)
                        val f = snapFraction((change.position.x - pad) / usable)
                        dragFraction = f
                        onChangeState(valueRange.start + f * span)
                    },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                )
            },
    ) {
        val pad = 10.dp.toPx()
        val trackW = (size.width - 2 * pad).coerceAtLeast(1f)
        val cy = size.height / 2f
        val stroke = 6.dp.toPx()
        val activeX = pad + trackW * fraction
        val inactiveColor = c.surfaceContainerHigh.copy(alpha = if (enabled) 1f else 0.4f)
        val activeColor = c.accent.copy(alpha = if (enabled) 1f else 0.4f)
        drawLine(inactiveColor, Offset(pad, cy), Offset(pad + trackW, cy), stroke, StrokeCap.Round)
        if (fraction > 0f) {
            drawLine(activeColor, Offset(pad, cy), Offset(activeX, cy), stroke, StrokeCap.Round)
        }
        val r = 9.dp.toPx() * thumbScale
        drawCircle(activeColor.copy(alpha = if (c.isDark) 0.25f else 0.16f), r + 3.dp.toPx(), Offset(activeX, cy))
        drawCircle(OneUiGray.G01, r, Offset(activeX, cy))
        drawCircle(activeColor, r - 2.dp.toPx(), Offset(activeX, cy))
    }
}

/** Grouped slider row: title + accent-blue readout + thick rounded One UI track. */
@Composable
fun OneUiSliderRow(
    title: String,
    value: Double,
    range: ClosedFloatingPointRange<Float>,
    format: (Double) -> String = { "%.2f".format(it) },
    steps: Int = 0,
    showDivider: Boolean = true,
    onChange: (Double) -> Unit,
) {
    val c = OneUi.colors
    Column(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = OneUi.type.listPrimary, color = c.onSurface, modifier = Modifier.weight(1f))
                Text(format(value), style = OneUi.type.listSecondary.copy(fontWeight = FontWeight.Medium), color = c.accent)
            }
            OneUiSlider(
                value = value.toFloat().coerceIn(range.start, range.endInclusive),
                onValueChange = { onChange(it.toDouble()) },
                valueRange = range,
                steps = steps,
            )
        }
        if (showDivider) OneUiHairlineDivider()
    }
}

/** Tonal capsule button (One UI default action button). */
@Composable
fun OneUiCapsuleButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val c = OneUi.colors
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(c.surfaceContainer)
            .recoilClickable(RecoilKind.Button, CircleShape, enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = OneUi.type.button, color = c.onSurface.copy(alpha = if (enabled) 1f else 0.4f))
    }
}

/** Filled accent capsule button for primary confirmations and permission grants. */
@Composable
fun OneUiAccentButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val c = OneUi.colors
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(c.accent.copy(alpha = if (enabled) 1f else 0.4f))
            .recoilClickable(RecoilKind.Button, CircleShape, enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = OneUi.type.button, color = OneUiGray.G01)
    }
}

/** Accent-blue text button inside cards and dialogs. */
@Composable
fun OneUiTextButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = OneUi.colors.accent,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .recoilClickable(RecoilKind.Button, CircleShape, enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = OneUi.type.button, color = color.copy(alpha = if (enabled) 1f else 0.4f))
    }
}

/** Filter / option capsule chip: 36dp visual capsule inside a 48dp touch target. */
@Composable
fun OneUiChip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = OneUi.colors
    Box(
        modifier
            .heightIn(min = 48.dp)
            .recoilClickable(RecoilKind.Button, CircleShape, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .height(36.dp)
                .clip(CircleShape)
                .background(if (selected) c.selectedCapsule else Color.Transparent)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text, style = OneUi.type.chip, color = if (selected) c.onSurface else c.onSurfaceVariant)
        }
    }
}

/** Top-right glass action pill (48dp tall, 40dp slots + 4dp horizontal padding). */
@Composable
fun OneUiTopActionPill(actions: List<OneUiAction>, hazeState: HazeState, modifier: Modifier = Modifier) {
    Row(
        modifier
            .height(OneUiDimens.TopPillHeight)
            .oneUiGlass(hazeState, CircleShape)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEach { a ->
            Box(
                Modifier.size(OneUiDimens.ActionSlot).recoilClickable(RecoilKind.Button, CircleShape, onClick = a.onClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(a.icon, a.label, tint = OneUi.colors.onSurface, modifier = Modifier.size(OneUiDimens.IconSize))
            }
        }
    }
}

/** Floating bottom glass search pill (~64% width up to 320dp x 46dp, 8dp above safe bottom). */
@Composable
fun OneUiSearchPill(
    placeholder: String,
    searchIcon: Painter,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    widthFraction: Float = OneUiDimens.InputPillWidthFraction,
    onClick: () -> Unit,
) {
    val c = OneUi.colors
    Row(
        modifier
            .fillMaxWidth(widthFraction)
            .widthIn(min = 160.dp, max = 320.dp)
            .height(OneUiDimens.InputPillHeight)
            .oneUiGlass(hazeState, CircleShape)
            .recoilClickable(RecoilKind.Button, CircleShape, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(searchIcon, null, tint = c.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            placeholder,
            style = OneUi.type.listPrimary.copy(fontSize = OneUi.type.listPrimary.fontSize * 0.94f),
            color = c.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

/** 40dp glass circle go-to-top button, fades + scales in after scroll. */
@Composable
fun OneUiGoToTop(
    visible: Boolean,
    icon: Painter,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    AnimatedVisibility(
        visible,
        modifier,
        enter = fadeIn(tween(OneUiDuration.GoToTop, easing = OneUiEasing.Default)) +
            scaleIn(tween(OneUiDuration.GoToTop, easing = OneUiEasing.Default), 0.8f),
        exit = fadeOut(tween(OneUiDuration.Short)) + scaleOut(tween(OneUiDuration.Short), 0.8f),
    ) {
        Box(
            Modifier
                .size(OneUiDimens.GoToTop)
                .oneUiGlass(hazeState, CircleShape)
                .recoilClickable(RecoilKind.Button, CircleShape, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, "Scroll to top", tint = OneUi.colors.onSurface, modifier = Modifier.size(20.dp))
        }
    }
}

/** Dismissible/actionable One UI suggestion card (26dp card, centred bold title, gray body, capsule CTA). */
@Composable
fun OneUiSuggestionCard(
    title: String,
    body: String?,
    cta: String,
    onCta: () -> Unit,
    modifier: Modifier = Modifier,
    closeIcon: Painter? = null,
    onDismiss: (() -> Unit)? = null,
    accentCta: Boolean = false,
) {
    val c = OneUi.colors
    Box(modifier.fillMaxWidth().clip(OneUiShapes.Card).background(c.surface).padding(20.dp)) {
        if (closeIcon != null && onDismiss != null) {
            Box(
                Modifier.align(Alignment.TopEnd).size(28.dp).recoilClickable(RecoilKind.Button, CircleShape, onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(closeIcon, "Dismiss", tint = c.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(top = if (onDismiss != null) 8.dp else 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, style = OneUi.type.body.copy(fontWeight = FontWeight.Bold), color = c.onSurface, textAlign = TextAlign.Center)
            if (body != null) Text(body, style = OneUi.type.listSecondary, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            if (accentCta) OneUiAccentButton(cta, onClick = onCta) else OneUiCapsuleButton(cta, onClick = onCta)
        }
    }
}

/** Settings footer card ("Looking for something else?") with accent-blue quick links. */
@Composable
fun OneUiLookingForCard(
    links: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier,
) {
    val c = OneUi.colors
    Column(
        modifier.fillMaxWidth().clip(OneUiShapes.Card).background(c.lookingForSurface).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("Looking for something else?", style = OneUi.type.sectionHeader, color = c.onSurface)
        Spacer(Modifier.height(4.dp))
        links.forEach { (label, action) ->
            Box(
                Modifier.clip(CircleShape).recoilClickable(RecoilKind.Button, CircleShape, onClick = action)
                    .padding(vertical = 8.dp, horizontal = 4.dp),
            ) {
                Text(label, style = OneUi.type.button, color = c.accent)
            }
        }
    }
}

/**
 * Full-bleed Settings Hub shell: expands to ~34.8% hero header when window height >= 480dp,
 * collapses automatically to a 64dp compact toolbar in short landscape/split windows,
 * overlays progressive edge veils, floating top action pill, go-to-top circle, and bottom chrome.
 */
@Composable
fun OneUiAdaptiveSettingsHubScaffold(
    title: String,
    subtitle: String?,
    actions: List<OneUiAction>,
    upIcon: Painter,
    hazeState: HazeState = remember { HazeState() },
    listState: LazyListState = rememberLazyListState(),
    bottomChrome: (@Composable (Modifier) -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    val c = OneUi.colors
    val scope = rememberCoroutineScope()
    BoxWithConstraints(Modifier.fillMaxSize().background(c.background)) {
        val useHero = maxHeight >= OneUiDimens.HeroCollapseMinWindowHeight
        val heroHeight = if (useHero) maxHeight * OneUiDimens.HeroFraction else 0.dp
        val heroPx = with(LocalDensity.current) { heroHeight.toPx() }
        val toolbarPx = with(LocalDensity.current) { OneUiDimens.ToolbarHeight.toPx() }
        val collapse by remember(useHero, heroPx) {
            derivedStateOf {
                if (!useHero) 1f
                else if (listState.firstVisibleItemIndex > 0) 1f
                else (listState.firstVisibleItemScrollOffset / (heroPx - toolbarPx).coerceAtLeast(1f)).coerceIn(0f, 1f)
            }
        }
        LaunchedEffect(listState.isScrollInProgress, useHero) {
            if (!listState.isScrollInProgress && useHero && listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset > 0) {
                listState.animateScrollToItem(if (collapse >= 0.5f) 1 else 0)
            }
        }
        val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12 } }
        val showGoTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 2 } }
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val bottomClear = if (bottomChrome != null) OneUiDimens.InputPillHeight + OneUiDimens.BottomNavOffset + 24.dp else 24.dp

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().hazeSource(hazeState),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                start = OneUiDimens.PageMargin,
                end = OneUiDimens.PageMargin,
                bottom = navBottom + bottomClear,
            ),
        ) {
            if (useHero) {
                item(key = "oneui-hero") {
                    Box(Modifier.fillMaxWidth().oneUiTopInsetPadding().height(heroHeight)) {
                        Column(
                            Modifier.align(Alignment.Center).graphicsLayer {
                                val s = 1f - 0.38f * collapse
                                scaleX = s
                                scaleY = s
                                alpha = (1f - collapse * 1.6f).coerceIn(0f, 1f)
                            },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(title, style = OneUi.type.hero, color = c.onSurface, textAlign = TextAlign.Center)
                            if (subtitle != null) {
                                Spacer(Modifier.height(6.dp))
                                Text(subtitle, style = OneUi.type.heroSubtitle, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
                            }
                        }
                        if (actions.isNotEmpty()) {
                            Row(
                                Modifier.align(Alignment.BottomEnd).height(OneUiDimens.ToolbarHeight).padding(end = 2.dp)
                                    .graphicsLayer { alpha = 1f - collapse },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                actions.forEach { a ->
                                    Box(
                                        Modifier.size(OneUiDimens.ActionSlot).recoilClickable(RecoilKind.Button, CircleShape, onClick = a.onClick),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(a.icon, a.label, tint = c.onSurface, modifier = Modifier.size(OneUiDimens.IconSize))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item(key = "oneui-compact-header") {
                    Row(
                        Modifier.fillMaxWidth().oneUiTopInsetPadding().height(OneUiDimens.ToolbarHeight).padding(start = 14.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(title, style = OneUi.type.toolbarTitle, color = c.onSurface)
                            if (subtitle != null) Text(subtitle, style = OneUi.type.caption, color = c.onSurfaceVariant)
                        }
                    }
                }
            }
            content()
        }

        OneUiTopEdgeVeil(hazeState, Modifier.align(Alignment.TopCenter), visible = if (useHero) collapse > 0.7f else scrolled)
        if (bottomChrome != null) OneUiBottomEdgeVeil(hazeState, Modifier.align(Alignment.BottomCenter))

        val pillAlpha = if (!useHero) 1f else ((collapse - 0.7f) / 0.3f).coerceIn(0f, 1f)
        if (actions.isNotEmpty() && pillAlpha > 0f) {
            OneUiTopActionPill(
                actions = actions,
                hazeState = hazeState,
                modifier = Modifier.align(Alignment.TopEnd).oneUiTopInsetPadding()
                    .padding(top = OneUiDimens.TopPillTopOffset, end = OneUiDimens.TopPillEndMargin)
                    .graphicsLayer { alpha = pillAlpha },
            )
        }

        Column(Modifier.align(Alignment.BottomCenter).oneUiBottomInsetPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            OneUiGoToTop(showGoTop, upIcon, hazeState) { scope.launch { listState.animateScrollToItem(0) } }
            Spacer(Modifier.height(8.dp))
            bottomChrome?.invoke(Modifier.padding(bottom = OneUiDimens.BottomNavOffset))
        }
    }
}

/** One UI 9 Sub-page / Detail shell with compact header (`<` back optional), edge veils, and go-to-top. */
@Composable
fun OneUiSubpageScaffold(
    title: String,
    upIcon: Painter,
    onBack: (() -> Unit)? = null,
    backIcon: Painter? = null,
    actions: List<OneUiAction> = emptyList(),
    subtitle: String? = null,
    horizontalMargin: Dp = OneUiDimens.PageMargin,
    hazeState: HazeState = remember { HazeState() },
    listState: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    val c = OneUi.colors
    val scope = rememberCoroutineScope()
    Box(Modifier.fillMaxSize().background(c.background)) {
        val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12 } }
        val showGoTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 2 } }
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().hazeSource(hazeState),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(start = horizontalMargin, end = horizontalMargin, bottom = navBottom + 24.dp),
        ) {
            item(key = "oneui-subpage-header") {
                Box(Modifier.widthIn(max = OneUiDimens.ReadableColumnMax).fillMaxWidth().oneUiTopInsetPadding()) {
                    Row(
                        Modifier.fillMaxWidth().height(OneUiDimens.ToolbarHeight).padding(start = if (onBack != null) 2.dp else 14.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (onBack != null && backIcon != null) {
                            Box(
                                Modifier.size(OneUiDimens.ActionSlot).recoilClickable(RecoilKind.Button, CircleShape, onClick = onBack),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(backIcon, "Back", tint = c.onSurface, modifier = Modifier.size(OneUiDimens.IconSize))
                            }
                            Spacer(Modifier.width(4.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(title, style = if (onBack != null) OneUi.type.subpageTitle else OneUi.type.toolbarTitle, color = c.onSurface)
                            if (subtitle != null) Text(subtitle, style = OneUi.type.listSecondary, color = c.onSurfaceVariant)
                        }
                        if (!scrolled && actions.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                actions.forEach { a ->
                                    Box(
                                        Modifier.size(OneUiDimens.ActionSlot).recoilClickable(RecoilKind.Button, CircleShape, onClick = a.onClick),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(a.icon, a.label, tint = c.onSurface, modifier = Modifier.size(OneUiDimens.IconSize))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            content()
        }

        OneUiTopEdgeVeil(hazeState, Modifier.align(Alignment.TopCenter), visible = scrolled)
        OneUiBottomEdgeVeil(hazeState, Modifier.align(Alignment.BottomCenter), height = 64.dp)

        if (actions.isNotEmpty() && scrolled) {
            OneUiTopActionPill(
                actions = actions,
                hazeState = hazeState,
                modifier = Modifier.align(Alignment.TopEnd).oneUiTopInsetPadding()
                    .padding(top = OneUiDimens.TopPillTopOffset, end = OneUiDimens.TopPillEndMargin),
            )
        }

        OneUiGoToTop(
            visible = showGoTop,
            icon = upIcon,
            hazeState = hazeState,
            modifier = Modifier.align(Alignment.BottomCenter).oneUiBottomInsetPadding().padding(bottom = 24.dp),
        ) { scope.launch { listState.animateScrollToItem(0) } }
    }
}

/**
 * One UI 9 Dialog: 26dp flat card surface (`#FCFCFF` / `#17171A`), 24dp padding,
 * 19sp bold title, divider-free capsule/text button row, and 3-tier window blur where available.
 */
@Composable
fun OneUiDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String = "Cancel",
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = OneUi.colors
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val view = LocalView.current
        val density = LocalDensity.current
        DisposableEffect(view, c.surface) {
            val window = (view.parent as? DialogWindowProvider)?.window
            var listener: java.util.function.Consumer<Boolean>? = null
            if (window != null) {
                window.setBackgroundDrawableResource(android.R.color.transparent)
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                window.setDimAmount(0.05f)
                val blurPx = with(density) { 28.dp.toPx() }.roundToInt()
                fun applyBlur(enabled: Boolean) {
                    if (enabled) {
                        runCatching { window.setBackgroundBlurRadius(blurPx) }
                    } else if (SemBlur.available) {
                        SemBlur.apply(window.decorView, SemBlur.RADIUS_PX, 0f)
                    } else {
                        runCatching { window.setBackgroundBlurRadius(0) }
                    }
                }
                applyBlur(window.windowManager.isCrossWindowBlurEnabled)
                listener = java.util.function.Consumer { applyBlur(it) }
                runCatching { window.windowManager.addCrossWindowBlurEnabledListener(view.context.mainExecutor, listener) }
            }
            onDispose {
                if (window != null && listener != null) {
                    runCatching { window.windowManager.removeCrossWindowBlurEnabledListener(listener) }
                }
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(c.scrim)
                .pointerInput(Unit) { detectTapGestures { onDismiss() } }
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = shown,
                enter = slideInVertically(tween(OneUiDuration.Dialog, easing = OneUiEasing.SineOut80)) { 36 } +
                    fadeIn(tween(OneUiDuration.DialogAlphaIn, easing = LinearEasing)),
                exit = slideOutVertically(tween(OneUiDuration.Dialog, easing = OneUiEasing.Default)) { 24 } +
                    fadeOut(tween(OneUiDuration.DialogAlphaOut, easing = LinearEasing)),
            ) {
                Column(
                    Modifier
                        .widthIn(min = 280.dp, max = 420.dp)
                        .fillMaxWidth()
                        .clip(OneUiShapes.Card)
                        .background(c.surface)
                        .pointerInput(Unit) { detectTapGestures { /* keep taps inside dialog */ } }
                        .padding(24.dp),
                ) {
                    Text(title, style = OneUi.type.subpageTitle.copy(fontWeight = FontWeight.Bold), color = c.onSurface)
                    Spacer(Modifier.height(14.dp))
                    Column(
                        Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                        content = content,
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                        OneUiTextButton(dismissText, color = c.onSurfaceVariant, onClick = onDismiss)
                        OneUiCapsuleButton(confirmText, onClick = onConfirm)
                    }
                }
            }
        }
    }
}
