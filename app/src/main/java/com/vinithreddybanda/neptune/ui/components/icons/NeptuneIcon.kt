package com.vinithreddybanda.neptune.ui.components.icons

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.sfsymbols.SfRenderingMode
import com.composables.sfsymbols.SfSymbol
import com.composables.sfsymbols.SfSymbolIcon
import com.composables.sfsymbols.SfSymbolTransition
import com.composables.sfsymbols.SfWeight
import java.util.concurrent.ConcurrentHashMap

/**
 * Central SF Symbols vocabulary for the application.
 *
 * Keep feature code semantic: screens select a NeptuneSymbol rather than
 * depending on third-party symbol names or rendering details.
 */
enum class NeptuneSymbol(val symbolName: String) {
    Home("house.fill"),
    Search("magnifyingglass"),
    Library("books.vertical.fill"),
    MusicNote("music.note"),
    ArrowUpRight("arrow.up.right"),
    Person("person.crop.circle"),
    Play("play.fill"),
    Pause("pause.fill"),
    Next("forward.end.fill"),
    Previous("backward.end.fill"),
    ChevronDown("chevron.down"),
    More("ellipsis"),
    Heart("heart"),
    Shuffle("shuffle"),
    Queue("list.bullet"),
    Clock("clock"),
    Plus("plus"),
    Close("xmark")
}

private val symbolCache = ConcurrentHashMap<String, SfSymbol>()

private fun resolveSymbol(name: String): SfSymbol =
    symbolCache.computeIfAbsent(name) {
        requireNotNull(SfSymbol.named(name)) { "Unknown SF Symbol: $name" }
    }

/**
 * Shared, motion-neutral SF Symbol renderer.
 *
 * All icon usage should go through this component so weight, rendering mode,
 * sizing, tinting, and accessibility remain consistent across the app.
 */
@Composable
fun NeptuneIcon(
    icon: NeptuneSymbol,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = Color.Unspecified,
    weight: SfWeight = SfWeight.Bold,
    mode: SfRenderingMode = SfRenderingMode.Hierarchical,
    variableValue: Float? = null,
) {
    val symbol = remember(icon) { resolveSymbol(icon.symbolName) }

    SfSymbolIcon(
        symbol = symbol,
        modifier = modifier,
        size = size,
        weight = weight,
        mode = mode,
        tint = tint,
        variableValue = variableValue,
        effect = null,
        trigger = 0,
        transition = SfSymbolTransition.MagicReplace,
        contentDescription = contentDescription,
    )
}
