package com.vinithreddybanda.neptune.ui.components.icons

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size

/**
 * Semantic icon vocabulary for the application.
 *
 * Glyphs are original Android vector paths. The rendering and interaction API is
 * independent from third-party icon packages and platform-restricted symbol assets.
 */
enum class NeptuneSymbol(val imageVector: ImageVector) {
    Home(createHomeSymbol()),
    Search(createSearchSymbol()),
    Library(createLibrarySymbol()),
    MusicNote(createMusicNoteSymbol()),
    ArrowUpRight(createArrowSymbol())
}

/** Renders a heavy-weight symbol with an interruptible spring selection response. */
@Composable
fun NeptuneIcon(
    icon: NeptuneSymbol,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color,
    selected: Boolean = false
) {
    val scale = animateFloatAsState(
        targetValue = if (selected) 1.10f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 560f),
        label = "neptuneSymbolSelection"
    )

    Icon(
        imageVector = icon.imageVector,
        contentDescription = contentDescription,
        modifier = modifier.size(size).scale(scale.value),
        tint = tint
    )
}

private fun createHomeSymbol(): ImageVector =
    ImageVector.Builder("NeptuneHome", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.7f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(3.5f, 10.6f)
            lineTo(12f, 3.8f)
            lineTo(20.5f, 10.6f)
            moveTo(5.8f, 9.2f)
            lineTo(5.8f, 19.5f)
            quadTo(5.8f, 20.2f, 6.5f, 20.2f)
            lineTo(17.5f, 20.2f)
            quadTo(18.2f, 20.2f, 18.2f, 19.5f)
            lineTo(18.2f, 9.2f)
            moveTo(9.5f, 20.2f)
            lineTo(9.5f, 14.2f)
            quadTo(9.5f, 13.4f, 10.3f, 13.4f)
            lineTo(13.7f, 13.4f)
            quadTo(14.5f, 13.4f, 14.5f, 14.2f)
            lineTo(14.5f, 20.2f)
        }
    }.build()

private fun createSearchSymbol(): ImageVector =
    ImageVector.Builder("NeptuneSearch", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 3f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(10.8f, 4.2f)
            quadTo(17.4f, 4.2f, 17.4f, 10.8f)
            quadTo(17.4f, 17.4f, 10.8f, 17.4f)
            quadTo(4.2f, 17.4f, 4.2f, 10.8f)
            quadTo(4.2f, 4.2f, 10.8f, 4.2f)
            moveTo(15.7f, 15.7f)
            lineTo(21f, 21f)
        }
    }.build()

private fun createLibrarySymbol(): ImageVector =
    ImageVector.Builder("NeptuneLibrary", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.7f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(4.2f, 5.2f)
            quadTo(4.2f, 4.2f, 5.2f, 4.2f)
            lineTo(18.8f, 4.2f)
            quadTo(19.8f, 4.2f, 19.8f, 5.2f)
            lineTo(19.8f, 18.8f)
            quadTo(19.8f, 19.8f, 18.8f, 19.8f)
            lineTo(5.2f, 19.8f)
            quadTo(4.2f, 19.8f, 4.2f, 18.8f)
            close()
            moveTo(8f, 8.2f)
            lineTo(16f, 8.2f)
            moveTo(8f, 12f)
            lineTo(16f, 12f)
            moveTo(8f, 15.8f)
            lineTo(13f, 15.8f)
        }
    }.build()

private fun createMusicNoteSymbol(): ImageVector =
    ImageVector.Builder("NeptuneMusicNote", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = SolidColor(Color.Black),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.4f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(14.2f, 3.4f)
            lineTo(14.2f, 15.2f)
            curveTo(13.1f, 14.4f, 11.4f, 14.4f, 10.1f, 15.2f)
            curveTo(8.5f, 16.1f, 8f, 17.8f, 8.9f, 18.9f)
            curveTo(9.8f, 20f, 11.7f, 20.1f, 13.3f, 19.2f)
            curveTo(14.5f, 18.5f, 15.2f, 17.4f, 15.2f, 16.2f)
            lineTo(15.2f, 7.2f)
            lineTo(19.2f, 6.2f)
            lineTo(19.2f, 3.4f)
            close()
        }
    }.build()

private fun createArrowSymbol(): ImageVector =
    ImageVector.Builder("NeptuneArrowUpRight", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 3f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(6f, 18f)
            lineTo(18f, 6f)
            moveTo(7.5f, 6f)
            lineTo(18f, 6f)
            lineTo(18f, 16.5f)
        }
    }.build()
