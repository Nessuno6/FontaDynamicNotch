package com.fonta.dynamicnotch.oneui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

val OneUiGlassBlur: Dp = 24.dp

@Composable
fun oneUiGlassStyle(): HazeStyle {
    val c = OneUi.colors
    return HazeStyle(
        backgroundColor = c.background,
        tints = listOfNotNull(HazeTint(c.glass), if (c.isDark) HazeTint(c.glassTint) else null),
        blurRadius = OneUiGlassBlur,
        noiseFactor = 0f,
        fallbackTint = HazeTint(c.surface.copy(alpha = 0.92f)),
    )
}

/**
 * One UI in-app glass: 80% translucent gray fill, ~24dp backdrop blur of [hazeState], 1dp rim,
 * and soft elevation shadow in light mode (no shadow in dark mode).
 */
@Composable
fun Modifier.oneUiGlass(
    hazeState: HazeState,
    shape: Shape,
    elevation: Dp = OneUiDimens.ElevationMd,
): Modifier {
    val c = OneUi.colors
    val style = oneUiGlassStyle()
    return this
        .shadow(
            elevation = if (c.isDark) 0.dp else elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.06f),
            spotColor = Color.Black.copy(alpha = 0.10f),
        )
        .clip(shape)
        .hazeEffect(state = hazeState, style = style)
        .border(
            width = 1.dp,
            shape = shape,
            brush = if (c.isDark) Brush.verticalGradient(listOf(c.glassRim, Color.Transparent))
            else Brush.linearGradient(listOf(c.glassRim, c.glassRim)),
        )
}

/** Clears status bar, display cutout, and freeform caption bar insets at the top edge. */
@Composable
fun Modifier.oneUiTopInsetPadding(): Modifier =
    this.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))

/** Clears gesture navigation bar and tablet taskbar insets at the bottom edge. */
@Composable
fun Modifier.oneUiBottomInsetPadding(): Modifier =
    this.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.tappableElement).only(WindowInsetsSides.Bottom))

/** Top progressive blur + fade scrim over scrollable content under the status bar. */
@Composable
fun OneUiTopEdgeVeil(hazeState: HazeState, modifier: Modifier = Modifier, visible: Boolean = true) {
    val bg = OneUi.colors.background
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(OneUiDuration.Short),
        label = "topVeilAlpha",
    )
    if (alpha <= 0.01f) return
    Column(
        modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha }
            .hazeEffect(state = hazeState) {
                blurRadius = OneUiGlassBlur
                backgroundColor = bg
                progressive = HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f)
            }
            .background(
                Brush.verticalGradient(
                    0f to bg.copy(alpha = 0.92f),
                    0.5f to bg.copy(alpha = 0.6f),
                    1f to bg.copy(alpha = 0f),
                ),
            ),
    ) {
        Box(Modifier.windowInsetsTopHeight(WindowInsets.safeDrawing))
        Box(Modifier.height(OneUiDimens.EdgeVeilTopExtra))
    }
}

/** Bottom progressive blur + fade scrim (~117dp) behind floating bottom chrome. */
@Composable
fun OneUiBottomEdgeVeil(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    height: Dp = OneUiDimens.EdgeVeilBottom,
) {
    val bg = OneUi.colors.background
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .hazeEffect(state = hazeState) {
                blurRadius = OneUiGlassBlur
                backgroundColor = bg
                progressive = HazeProgressive.verticalGradient(startIntensity = 0f, endIntensity = 1f)
            }
            .background(
                Brush.verticalGradient(
                    0f to bg.copy(alpha = 0f),
                    0.6f to bg.copy(alpha = 0.55f),
                    1f to bg.copy(alpha = 0.92f),
                ),
            ),
    )
}
