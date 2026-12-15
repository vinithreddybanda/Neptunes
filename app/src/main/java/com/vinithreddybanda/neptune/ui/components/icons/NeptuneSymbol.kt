package com.vinithreddybanda.neptune.ui.components.icons

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * App-owned symbols. Geometry is authored for Neptunes and does not bundle
 * platform-specific or third-party icon artwork.
 */
enum class NeptuneSymbolType {
    Home,
    Search,
    Library,
    MusicNote,
    ArrowUpRight,
    Play,
    Pause,
}

/**
 * Renders a bold, rounded symbol and animates its own drawing layers when its
 * selection state changes or [animationKey] is incremented by an interaction.
 *
 * The key is intentionally caller-owned: controls such as NavigationBarItem
 * already own click handling, so this renderer stays reusable and unopinionated.
 */
@Composable
fun NeptuneSymbol(
    symbol: NeptuneSymbolType,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color,
    selected: Boolean = false,
    animationKey: Int = 0,
    animationEnabled: Boolean = true,
) {
    val progress = remember(symbol) { Animatable(0f) }
    val initialized = remember(symbol) { mutableStateOf(false) }
    val previousSelected = remember(symbol) { mutableStateOf(selected) }

    LaunchedEffect(symbol, animationKey, selected, animationEnabled) {
        val shouldAnimate = initialized.value &&
            animationEnabled &&
            (animationKey > 0 || previousSelected.value != selected)

        previousSelected.value = selected
        initialized.value = true

        if (shouldAnimate) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 520f),
            )
            progress.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 680f),
            )
        }
    }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription?.let { this.contentDescription = it }
            },
    ) {
        val scaleFactor = this.size.minDimension / 24f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val motion = sin(PI * progress.value).toFloat()

        withTransform(
            transformBlock = {
                scale(scaleFactor, scaleFactor, center)
            },
            drawBlock = {
                when (symbol) {
                    NeptuneSymbolType.Home -> drawHomeSymbol(tint, motion)
                    NeptuneSymbolType.Search -> drawSearchSymbol(tint, motion)
                    NeptuneSymbolType.Library -> drawLibrarySymbol(tint, motion)
                    NeptuneSymbolType.MusicNote -> drawMusicNoteSymbol(tint, motion)
                    NeptuneSymbolType.ArrowUpRight -> drawArrowSymbol(tint, motion)
                    NeptuneSymbolType.Play -> drawPlaySymbol(tint, motion)
                    NeptuneSymbolType.Pause -> drawPauseSymbol(tint, motion)
                }
            },
        )
    }
}

private fun DrawScope.drawHomeSymbol(color: Color, motion: Float) {
    val outline = Stroke(
        width = 3.0f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
    )
    val roof = Path().apply {
        moveTo(3.5f, 11f)
        lineTo(12f, 4.1f)
        lineTo(20.5f, 11f)
    }
    val body = Path().apply {
        moveTo(5.6f, 10.2f)
        lineTo(5.6f, 18.6f)
        cubicTo(5.6f, 19.8f, 6.4f, 20.6f, 7.6f, 20.6f)
        lineTo(16.4f, 20.6f)
        cubicTo(17.6f, 20.6f, 18.4f, 19.8f, 18.4f, 18.6f)
        lineTo(18.4f, 10.2f)
    }

    withTransform(
        transformBlock = { translate(top = -motion * 1.15f) },
        drawBlock = { drawPath(roof, color, style = outline) },
    )
    drawPath(body, color, style = outline)

    withTransform(
        transformBlock = {
            scale(
                scaleX = 1f,
                scaleY = 1f + motion * 0.12f,
                pivot = Offset(12f, 20f),
            )
        },
        drawBlock = {
            drawRoundRect(
                color = color,
                topLeft = Offset(10.1f, 14.5f),
                size = Size(3.8f, 6.1f),
                cornerRadius = CornerRadius(1.35f, 1.35f),
            )
        },
    )
}

private fun DrawScope.drawSearchSymbol(color: Color, motion: Float) {
    drawCircle(
        color = color,
        radius = 6.15f,
        center = Offset(10.1f, 10.1f),
        style = Stroke(width = 3.0f, cap = StrokeCap.Round),
    )

    withTransform(
        transformBlock = {
            rotate(
                degrees = motion * 9f,
                pivot = Offset(10.1f, 10.1f),
            )
        },
        drawBlock = {
            drawLine(
                color = color,
                start = Offset(14.55f, 14.55f),
                end = Offset(20.35f, 20.35f),
                strokeWidth = 3.35f,
                cap = StrokeCap.Round,
            )
        },
    )
}

private fun DrawScope.drawLibrarySymbol(color: Color, motion: Float) {
    drawRoundRect(
        color = color,
        topLeft = Offset(3.6f, 6.1f - motion * 0.8f),
        size = Size(4.9f, 13.9f),
        cornerRadius = CornerRadius(1.8f, 1.8f),
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(9.55f, 3.4f - motion * 1.35f),
        size = Size(4.9f, 16.6f),
        cornerRadius = CornerRadius(1.8f, 1.8f),
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(15.5f, 7.2f - motion * 0.55f),
        size = Size(4.9f, 12.8f),
        cornerRadius = CornerRadius(1.8f, 1.8f),
    )
}

private fun DrawScope.drawMusicNoteSymbol(color: Color, motion: Float) {
    drawLine(
        color = color,
        start = Offset(14.25f, 5.0f),
        end = Offset(14.25f, 16.7f),
        strokeWidth = 3.2f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(14.25f, 5.2f),
        end = Offset(20.0f, 4.0f),
        strokeWidth = 3.2f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(20.0f, 4.0f),
        end = Offset(20.0f, 14.8f),
        strokeWidth = 3.2f,
        cap = StrokeCap.Round,
    )

    withTransform(
        transformBlock = { translate(top = -motion * 1.1f) },
        drawBlock = {
            drawOval(
                color = color,
                topLeft = Offset(7.25f, 16.0f),
                size = Size(7.0f, 5.0f),
            )
            drawOval(
                color = color,
                topLeft = Offset(13.0f, 13.2f),
                size = Size(7.0f, 5.0f),
            )
        },
    )
}

private fun DrawScope.drawArrowSymbol(color: Color, motion: Float) {
    val arrow = Path().apply {
        moveTo(6.0f, 18.0f)
        lineTo(18.0f, 6.0f)
        moveTo(8.0f, 6.0f)
        lineTo(18.0f, 6.0f)
        lineTo(18.0f, 16.0f)
    }

    withTransform(
        transformBlock = {
            translate(left = motion * 1.1f, top = -motion * 1.1f)
        },
        drawBlock = {
            drawPath(
                path = arrow,
                color = color,
                style = Stroke(
                    width = 3.1f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        },
    )
}

private fun DrawScope.drawPlaySymbol(color: Color, motion: Float) {
    val play = Path().apply {
        moveTo(7.2f, 4.6f)
        cubicTo(7.2f, 3.55f, 8.35f, 2.95f, 9.25f, 3.5f)
        lineTo(19.25f, 9.55f)
        cubicTo(20.15f, 10.1f, 20.15f, 11.4f, 19.25f, 11.95f)
        lineTo(9.25f, 18.0f)
        cubicTo(8.35f, 18.55f, 7.2f, 17.95f, 7.2f, 16.9f)
        close()
    }

    withTransform(
        transformBlock = {
            scale(
                scaleX = 1f + motion * 0.045f,
                scaleY = 1f + motion * 0.045f,
                pivot = Offset(12f, 12f),
            )
        },
        drawBlock = { drawPath(play, color) },
    )
}

private fun DrawScope.drawPauseSymbol(color: Color, motion: Float) {
    withTransform(
        transformBlock = {
            scale(
                scaleX = 1f,
                scaleY = 1f + motion * 0.08f,
                pivot = Offset(8.25f, 12f),
            )
        },
        drawBlock = {
            drawRoundRect(
                color = color,
                topLeft = Offset(5.9f, 3.8f),
                size = Size(4.7f, 16.4f),
                cornerRadius = CornerRadius(1.65f, 1.65f),
            )
        },
    )
    withTransform(
        transformBlock = {
            scale(
                scaleX = 1f,
                scaleY = 1f + motion * 0.12f,
                pivot = Offset(15.75f, 12f),
            )
        },
        drawBlock = {
            drawRoundRect(
                color = color,
                topLeft = Offset(13.4f, 3.8f),
                size = Size(4.7f, 16.4f),
                cornerRadius = CornerRadius(1.65f, 1.65f),
            )
        },
    )
}
