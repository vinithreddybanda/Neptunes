package com.vinithreddybanda.neptune.ui.components.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Original, monochrome Neptunes glyphs.
 *
 * Geometry is app-owned and intentionally independent from any platform icon font or
 * third-party asset catalogue. Keep every glyph on the same 24-unit optical grid.
 */
object NeptuneGlyphs {
    private fun outline(name: String, draw: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit): ImageVector =
        Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = draw
            )
        }.build()

    private fun filled(name: String, draw: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit): ImageVector =
        Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), pathBuilder = draw)
        }.build()

    val Home: ImageVector by lazy {
        outline("Home") {
            moveTo(3.5f, 10.5f); lineTo(12f, 3.8f); lineTo(20.5f, 10.5f)
            moveTo(5.5f, 9.5f); verticalLineTo(19.2f); curveTo(5.5f, 19.75f, 5.95f, 20.2f, 6.5f, 20.2f)
            horizontalLineTo(17.5f); curveTo(18.05f, 20.2f, 18.5f, 19.75f, 18.5f, 19.2f)
            verticalLineTo(9.5f)
            moveTo(9.5f, 20f); verticalLineTo(14f); curveTo(9.5f, 13.45f, 9.95f, 13f, 10.5f, 13f)
            horizontalLineTo(13.5f); curveTo(14.05f, 13f, 14.5f, 13.45f, 14.5f, 14f)
            verticalLineTo(20f)
        }
    }

    val Search: ImageVector by lazy {
        outline("Search") {
            moveTo(10.8f, 18.2f); arcTo(7.4f, 7.4f, 0f, false, true, 10.8f, 3.4f)
            arcTo(7.4f, 7.4f, 0f, false, true, 10.8f, 18.2f)
            moveTo(16.2f, 16.2f); lineTo(21f, 21f)
        }
    }

    val Library: ImageVector by lazy {
        outline("Library") {
            moveTo(5f, 3.8f); horizontalLineTo(17.2f); curveTo(18.3f, 3.8f, 19.2f, 4.7f, 19.2f, 5.8f)
            verticalLineTo(20.2f); horizontalLineTo(6.8f); curveTo(5.7f, 20.2f, 4.8f, 19.3f, 4.8f, 18.2f)
            verticalLineTo(4f)
            moveTo(8.5f, 8f); horizontalLineTo(15.5f)
            moveTo(8.5f, 12f); horizontalLineTo(15.5f)
            moveTo(8.5f, 16f); horizontalLineTo(13f)
        }
    }

    val MusicNote: ImageVector by lazy {
        outline("MusicNote") {
            moveTo(14.5f, 5f); verticalLineTo(16.8f)
            curveTo(14.5f, 18.45f, 13.15f, 19.8f, 11.5f, 19.8f)
            curveTo(10.12f, 19.8f, 9f, 18.9f, 9f, 17.65f)
            curveTo(9f, 16.4f, 10.12f, 15.5f, 11.5f, 15.5f)
            curveTo(12.65f, 15.5f, 13.75f, 15.9f, 14.5f, 16.6f)
            moveTo(14.5f, 5f); lineTo(20f, 3.8f); verticalLineTo(15.2f)
            curveTo(20f, 16.85f, 18.65f, 18.2f, 17f, 18.2f)
            curveTo(15.62f, 18.2f, 14.5f, 17.3f, 14.5f, 16.05f)
            curveTo(14.5f, 14.8f, 15.62f, 13.9f, 17f, 13.9f)
            curveTo(18.15f, 13.9f, 19.25f, 14.3f, 20f, 15f)
        }
    }

    val ArrowUpRight: ImageVector by lazy {
        outline("ArrowUpRight") {
            moveTo(7f, 17f); lineTo(17f, 7f); moveTo(8f, 7f); horizontalLineTo(17f)
            verticalLineTo(16f)
        }
    }

    val Play: ImageVector by lazy {
        filled("Play") {
            moveTo(7.5f, 4.8f); curveTo(7.5f, 4.05f, 8.32f, 3.6f, 8.97f, 3.98f)
            lineTo(19.2f, 10.18f); curveTo(19.82f, 10.56f, 19.82f, 11.44f, 19.2f, 11.82f)
            lineTo(8.97f, 18.02f); curveTo(8.32f, 18.4f, 7.5f, 17.95f, 7.5f, 17.2f)
            close()
        }
    }

    val Pause: ImageVector by lazy {
        filled("Pause") {
            moveTo(6.5f, 4.5f); curveTo(6.5f, 3.95f, 6.95f, 3.5f, 7.5f, 3.5f)
            horizontalLineTo(9f); curveTo(9.55f, 3.5f, 10f, 3.95f, 10f, 4.5f)
            verticalLineTo(19.5f); curveTo(10f, 20.05f, 9.55f, 20.5f, 9f, 20.5f)
            horizontalLineTo(7.5f); curveTo(6.95f, 20.5f, 6.5f, 20.05f, 6.5f, 19.5f); close()
            moveTo(14f, 4.5f); curveTo(14f, 3.95f, 14.45f, 3.5f, 15f, 3.5f)
            horizontalLineTo(16.5f); curveTo(17.05f, 3.5f, 17.5f, 3.95f, 17.5f, 4.5f)
            verticalLineTo(19.5f); curveTo(17.5f, 20.05f, 17.05f, 20.5f, 16.5f, 20.5f)
            horizontalLineTo(15f); curveTo(14.45f, 20.5f, 14f, 20.05f, 14f, 19.5f); close()
        }
    }
}
