package com.vinithreddybanda.neptune.ui.components.icons

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** App-wide semantic icon vocabulary. Screens never depend on concrete vector implementations. */
enum class NeptuneSymbol(val image: ImageVector) {
    Home(Icons.Filled.Home),
    Search(Icons.Filled.Search),
    Library(Icons.Filled.LibraryMusic),
    MusicNote(Icons.Filled.MusicNote),
    ArrowUpRight(Icons.Filled.ArrowOutward)
}

/** Filled icon renderer with an interruptible spring response for selected states. */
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
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "iconSelectionScale"
    )

    Icon(
        imageVector = icon.image,
        contentDescription = contentDescription,
        modifier = modifier.size(size).scale(scale.value),
        tint = tint
    )
}
