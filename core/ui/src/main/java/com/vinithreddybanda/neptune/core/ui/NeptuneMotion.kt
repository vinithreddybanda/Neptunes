package com.vinithreddybanda.neptune.core.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

object NeptuneMotion {
    val directManipulation: SpringSpec<Float>
        get() = spring(dampingRatio = 0.88f, stiffness = 420f)

    val selectedControl: SpringSpec<Float>
        get() = spring(dampingRatio = 0.92f, stiffness = Spring.StiffnessMedium)

    fun pageTransition(): ContentTransform =
        (fadeIn(tween(170)) +
            slideInVertically(
                animationSpec = tween(220),
                initialOffsetY = { height -> height / 36 }
            )) togetherWith
            (fadeOut(tween(120)) +
                slideOutVertically(
                    animationSpec = tween(150),
                    targetOffsetY = { height -> -height / 48 }
                ))
}

/** Restrained destination transition with low-amplitude vertical movement. */
@Composable
fun <T> NeptunePageTransition(
    targetState: T,
    modifier: Modifier = Modifier,
    label: String = "neptune-page-transition",
    content: @Composable (T) -> Unit
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = { NeptuneMotion.pageTransition() },
        label = label
    ) { state ->
        content(state)
    }
}
