package com.vinithreddybanda.neptune.ui.components.icons

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
        modifier = modifier,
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
    AnimatedContent(
        targetState = target,
        modifier = modifier,
        transitionSpec = {
            iconTransition()
        },
        label = "neptune-icon-transition",
    ) { image ->
        Icon(
            imageVector = image,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier,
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
