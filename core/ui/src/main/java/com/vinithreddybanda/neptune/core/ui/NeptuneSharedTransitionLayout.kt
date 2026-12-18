package com.vinithreddybanda.neptune.core.ui

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable

/**
 * Scope boundary for artwork/title elements that morph between mini and full player.
 * Use unique stable keys for each track and each visual element.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NeptuneSharedTransitionLayout(
    content: @Composable SharedTransitionScope.() -> Unit
) {
    SharedTransitionLayout(content = content)
}
