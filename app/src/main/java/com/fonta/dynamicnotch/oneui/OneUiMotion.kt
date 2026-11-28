package com.fonta.dynamicnotch.oneui

import android.provider.Settings
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import kotlinx.coroutines.launch

/** Decelerate-dominant curves decoded from Samsung One UI resources. */
object OneUiEasing {
    val Default: Easing = CubicBezierEasing(0.22f, 0.25f, 0f, 1f)
    val Push: Easing = CubicBezierEasing(0.22f, 0.5f, 0f, 1f)
    val Exit: Easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
    val SineOut80: Easing = CubicBezierEasing(0.17f, 0.17f, 0.2f, 1f)
    val SineInOut33: Easing = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)
}

object OneUiDuration {
    const val PushEnter = 450
    const val PushExitFade = 150
    const val PopEnter = 400
    const val PopExit = 400
    const val Dialog = 300
    const val DialogAlphaIn = 150
    const val DialogAlphaOut = 100
    const val RecoilPress = 100
    const val RecoilRelease = 350
    const val Short = 150
    const val Default = 220
    const val Switch = 250
    const val GoToTop = 200
}

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) <= 0f
        }.getOrDefault(false)
    }
}

/** One UI forward-push vs back-pop page transition for sub-page navigation. */
fun oneUiPageTransform(forward: Boolean, reducedMotion: Boolean): ContentTransform =
    if (reducedMotion) {
        fadeIn(tween(OneUiDuration.Short, easing = LinearEasing)) togetherWith
            fadeOut(tween(OneUiDuration.Short, easing = LinearEasing))
    } else if (forward) {
        (slideInHorizontally(tween(OneUiDuration.PushEnter, easing = OneUiEasing.Push)) { it }) togetherWith
            (slideOutHorizontally(tween(OneUiDuration.PushEnter, easing = OneUiEasing.Push)) { -it / 3 } +
                fadeOut(tween(OneUiDuration.PushExitFade, easing = LinearEasing)))
    } else {
        (slideInHorizontally(tween(OneUiDuration.PopEnter, easing = OneUiEasing.Default)) { -it / 3 } +
            fadeIn(tween(OneUiDuration.PushExitFade, easing = LinearEasing))) togetherWith
            slideOutHorizontally(tween(OneUiDuration.PopExit, easing = OneUiEasing.Default)) { it }
    }

enum class RecoilKind(val scale: Float) { Button(0.96f), Card(0.98f), List(0.99f) }

/** Clickable modifier applying Samsung One UI recoil (100ms linear press, 350ms decelerate release). */
fun Modifier.recoilClickable(
    kind: RecoilKind = RecoilKind.Button,
    shape: Shape,
    enabled: Boolean = true,
    role: Role? = Role.Button,
    onClick: () -> Unit,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val scale = remember { Animatable(1f) }
    val overlay = remember { Animatable(0f) }
    val pressedColor = OneUi.colors.pressed
    val reduced = rememberReducedMotion()
    val targetScale = if (reduced) kind.scale.coerceAtLeast(0.98f) else kind.scale

    LaunchedEffect(interaction, targetScale) {
        interaction.interactions.collect { i ->
            when (i) {
                is PressInteraction.Press -> {
                    launch { scale.animateTo(targetScale, tween(OneUiDuration.RecoilPress, easing = LinearEasing)) }
                    launch { overlay.animateTo(1f, tween(OneUiDuration.RecoilPress, easing = LinearEasing)) }
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    launch { scale.animateTo(1f, tween(OneUiDuration.RecoilRelease, easing = OneUiEasing.Default)) }
                    launch { overlay.animateTo(0f, tween(OneUiDuration.RecoilRelease, easing = OneUiEasing.Default)) }
                }
            }
        }
    }

    this
        .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
        .drawWithContent {
            drawContent()
            if (overlay.value > 0f) {
                val outline = shape.createOutline(size, layoutDirection, this)
                drawOutline(outline, pressedColor.copy(alpha = pressedColor.alpha * overlay.value))
            }
        }
        .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = role, onClick = onClick)
}

/** Keeps compiler imports clean when referencing Transition helpers from external packages. */
fun <S> AnimatedContentTransitionScope<S>.oneUiSubpageFade(): ContentTransform =
    fadeIn(tween(OneUiDuration.Default, easing = OneUiEasing.Default)) togetherWith
        fadeOut(tween(OneUiDuration.Short, easing = LinearEasing))
