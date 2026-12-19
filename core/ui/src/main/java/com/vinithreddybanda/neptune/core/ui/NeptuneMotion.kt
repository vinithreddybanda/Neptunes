package com.vinithreddybanda.neptune.core.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Restrained destination transition. Keeps navigation motion centralized and
 * avoids introducing animation policy into screen implementations.
 */
object NeptuneMotion {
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