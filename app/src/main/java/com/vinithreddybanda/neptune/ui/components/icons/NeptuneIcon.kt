package com.vinithreddybanda.neptune.ui.components.icons

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.citypulso.pulsoicon.PulsoIcon
import com.citypulso.pulsoicon.PulsoIconSpec

/**
 * The single icon entry point for the application.
 *
 * Uses one filled visual treatment and the icon's own motion recipe. Callers provide semantic
 * icon specs and interaction state; sizing, fill, tint and animation policy stay centralized.
 */
@Composable
fun NeptuneIcon(
    icon: PulsoIconSpec,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
    play: Boolean? = null,
    interactionSource: InteractionSource? = null,
) {
    PulsoIcon(
        icon = icon,
        contentDescription = contentDescription,
        modifier = modifier,
        size = size,
        color = tint,
        solid = true,
        animated = true,
        autoAnimated = true,
        play = play,
        interactionSource = interactionSource,
    )
}
