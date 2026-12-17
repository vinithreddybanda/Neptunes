package com.vinithreddybanda.neptune.ui.components.icons

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.sfsymbols.SfEffectScope
import com.composables.sfsymbols.SfRenderingMode
import com.composables.sfsymbols.SfSymbol
import com.composables.sfsymbols.SfSymbolEffect
import com.composables.sfsymbols.SfSymbolIcon
import com.composables.sfsymbols.SfSymbolTransition
import com.composables.sfsymbols.SfWeight
import java.util.concurrent.ConcurrentHashMap

/** Semantic SF Symbol vocabulary used throughout Neptunes. */
enum class NeptuneSymbol(val appleName: String) {
    Home("house.fill"),
    Search("magnifyingglass"),
    Library("books.vertical.fill"),
    MusicNote("music.note"),
    ArrowUpRight("arrow.up.right")
}

private val DefaultBounce = SfSymbolEffect.Bounce(scope = SfEffectScope.ByLayer)
private val playedEntries = java.util.Collections.synchronizedSet(HashSet<Any>())
private val symbolCache = ConcurrentHashMap<String, SfSymbol>()

fun sf(name: String): SfSymbol =
    symbolCache.computeIfAbsent(name) {
        SfSymbol.named(name) ?: error("Unknown SF Symbol: $name")
    }

/**
 * Shared SF Symbol renderer.
 *
 * Bold weight, hierarchical rendering, and Magic Replace are the defaults.
 * Effects are opt-in and triggered by state transitions or real interactions.
 */
@Composable
fun NeptuneIcon(
    icon: NeptuneSymbol,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = Color.Unspecified,
    weight: SfWeight = SfWeight.Bold,
    effect: SfSymbolEffect? = DefaultBounce,
    mode: SfRenderingMode = SfRenderingMode.Hierarchical,
    bounceOnEnter: Boolean = false,
    enterKey: Any? = null,
    bounceOnChange: Boolean = false,
    bounceOnTouch: Boolean = false,
    selected: Boolean? = null,
    replayOn: Any? = null,
    variableValue: Float? = null,
    interactionSource: InteractionSource? = null,
) {
    val symbol = remember(icon.appleName) { sf(icon.appleName) }
    val isStatic = symbol.name.startsWith("chevron.") ||
        symbol.name == "ellipsis" ||
        symbol.name.startsWith("ellipsis.")

    val shouldAnimate = bounceOnEnter || bounceOnChange || bounceOnTouch ||
        selected != null || replayOn != null || interactionSource != null
    val activeEffect = if (isStatic || !shouldAnimate) null else effect

    var trigger by remember { mutableIntStateOf(0) }

    if (bounceOnEnter && !isStatic) {
        LaunchedEffect(Unit) {
            if (enterKey == null || playedEntries.add(enterKey)) trigger++
        }
    }

    var firstSymbol by remember { mutableStateOf(true) }
    LaunchedEffect(symbol.name) {
        if (firstSymbol) {
            firstSymbol = false
        } else if (bounceOnChange) {
            trigger++
        }
    }

    if (selected != null) {
        var wasSelected by remember { mutableStateOf(selected) }
        LaunchedEffect(selected) {
            if (selected && !wasSelected) trigger++
            wasSelected = selected
        }
    }

    if (replayOn != null) {
        var previousKey by remember { mutableStateOf(replayOn) }
        LaunchedEffect(replayOn) {
            if (replayOn != previousKey) trigger++
            previousKey = replayOn
        }
    }

    val animatedValue by animateFloatAsState(
        targetValue = variableValue ?: 1f,
        label = "sfSymbolVariableValue"
    )

    if (interactionSource != null) {
        LaunchedEffect(interactionSource) {
            interactionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Press) trigger++
            }
        }
    }

    val touchModifier = if (
        interactionSource == null && activeEffect != null && bounceOnTouch
    ) {
        Modifier.pointerInput(symbol.name) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (waitForUpOrCancellation(PointerEventPass.Initial) != null) trigger++
            }
        }
    } else {
        Modifier
    }

    SfSymbolIcon(
        symbol = symbol,
        modifier = modifier.then(touchModifier),
        size = size,
        weight = weight,
        mode = mode,
        tint = tint,
        variableValue = if (variableValue != null) animatedValue else null,
        effect = activeEffect,
        trigger = trigger,
        transition = SfSymbolTransition.MagicReplace,
        contentDescription = contentDescription
    )
}
