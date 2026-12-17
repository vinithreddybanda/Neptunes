package com.vinithreddybanda.neptune.ui.components.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.vinithreddybanda.neptune.ui.components.icons.NeptuneIcon
import com.vinithreddybanda.neptune.ui.components.icons.NeptuneSymbol

data class NeptuneNavigationItem(
    val id: String,
    val symbol: NeptuneSymbol,
    val contentDescription: String
)

/**
 * Compact, floating icon-only navigation.
 *
 * The capsule sizes itself to its items, stays clear of screen edges, and
 * keeps the active indicator intentionally smaller than the dock surface.
 */
@Composable
fun NeptuneCapsuleNavigation(
    items: List<NeptuneNavigationItem>,
    selectedId: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFF1C1C1E),
    indicatorColor: Color = Color(0xFF38383A),
    selectedIconTint: Color = Color(0xFFF5F5F5),
    unselectedIconTint: Color = Color(0xFF929292)
) {
    if (items.isEmpty()) return

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = containerColor,
            shape = CircleShape,
            shadowElevation = 10.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.id == selectedId
                    val indicatorWidth by animateDpAsState(
                        targetValue = if (selected) 44.dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "navigation-indicator-width"
                    )
                    val indicatorColorAnimated by animateColorAsState(
                        targetValue = if (selected) indicatorColor else Color.Transparent,
                        animationSpec = spring(
                            dampingRatio = 0.9f,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "navigation-indicator-color"
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 56.dp, height = 48.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { onItemSelected(item.id) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = indicatorWidth, height = 34.dp)
                                .background(indicatorColorAnimated, CircleShape)
                        )
                        NeptuneIcon(
                            icon = item.symbol,
                            contentDescription = item.contentDescription,
                            size = 23.dp,
                            tint = if (selected) selectedIconTint else unselectedIconTint
                        )
                    }
                }
            }
        }
    }
}
