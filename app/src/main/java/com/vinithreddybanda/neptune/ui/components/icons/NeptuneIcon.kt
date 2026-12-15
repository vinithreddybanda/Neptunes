package com.vinithreddybanda.neptune.ui.components.icons

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared icon renderer. Screens supply semantic glyphs; styling stays centralized. */
@Composable
fun NeptuneIcon(
    image: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color,
) {
    Icon(
        imageVector = image,
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint,
    )
}

/** Interruptible, spring-driven glyph replacement for stateful controls and navigation. */
@Composable
fun NeptuneIconTransition(
    active: Boolean,
    activeImage: ImageVector,
    inactiveImage: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color,
) {
    val target = if (active) activeImage else inactiveImage
    val scale by animateFloatAsState(
        targetValue = if (active) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
        label = "neptune-icon-selection",
    )
    val animatedTint by animateColorAsState(
        targetValue = tint,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 600f),
        label = "neptune-icon-tint",
    )

    AnimatedContent(
        targetState = target,
        modifier = modifier,
        transitionSpec = { iconTransition() },
        label = "neptune-icon-transition",
    ) { image ->
        Icon(
            imageVector = image,
            contentDescription = contentDescription,
            tint = animatedTint,
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
        )
    }
}

private fun iconTransition(): ContentTransform =
    (fadeIn(spring(dampingRatio = 0.82f, stiffness = 520f)) +
        scaleIn(
            initialScale = 0.82f,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
        )) togetherWith
        (fadeOut(spring(dampingRatio = 0.9f, stiffness = 620f)) +
            scaleOut(
                targetScale = 0.88f,
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 620f),
            ))
