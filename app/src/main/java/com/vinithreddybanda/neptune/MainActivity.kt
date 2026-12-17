package com.vinithreddybanda.neptune

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vinithreddybanda.neptune.ui.components.icons.NeptuneIcon
import com.vinithreddybanda.neptune.ui.components.icons.NeptuneSymbol
import com.vinithreddybanda.neptune.ui.theme.NeptuneTypography

private class DockShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): Outline {
        val corner = with(density) { 28.dp.toPx() }
        val centerLift = with(density) { 10.dp.toPx() }
        val path = Path().apply {
            moveTo(0f, corner)
            quadraticTo(0f, 0f, corner, 0f)
            lineTo(size.width - corner, 0f)
            quadraticTo(size.width, 0f, size.width, corner)
            lineTo(size.width, size.height)
            cubicTo(
                size.width * 0.72f, size.height - centerLift,
                size.width * 0.28f, size.height - centerLift,
                0f, size.height
            )
            close()
        }
        return Outline.Generic(path)
    }
}


private val Ink = Color(0xFF090909)
private val Panel = Color(0xFF141414)
private val Line = Color(0xFF292929)
private val Muted = Color(0xFF929292)
private val Paper = Color(0xFFF5F5F5)

private enum class Destination(val label: String, val icon: NeptuneSymbol) {
    Home("Home", NeptuneSymbol.Home),
    Search("Search", NeptuneSymbol.Search),
    Library("Library", NeptuneSymbol.Library)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                typography = NeptuneTypography,
                colorScheme = darkColorScheme(
                    background = Ink,
                    surface = Panel,
                    onBackground = Paper,
                    onSurface = Paper,
                    primary = Paper,
                    onPrimary = Ink,
                    secondary = Muted
                )
            ) {
                NeptuneApp()
            }
        }
    }
}

@Composable
private fun NeptuneApp() {
    var destination by remember { mutableStateOf(Destination.Home) }
    var query by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF101010),
                contentColor = Paper,
                shape = DockShape(),
                shadowElevation = 12.dp,
                tonalElevation = 0.dp
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    contentColor = Paper,
                    tonalElevation = 0.dp
                ) {
                    Destination.entries.forEach { item ->
                        val selected = destination == item
                        NavigationBarItem(
                            selected = selected,
                            onClick = { destination = item },
                            icon = {
                                NeptuneIcon(
                                    icon = item.icon,
                                    contentDescription = item.label,
                                    size = 24.dp,
                                    tint = if (selected) Paper else Muted
                                )
                            },
                            label = { Text(text = item.label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Ink)
                .padding(innerPadding)
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(22.dp))
            Header()
            Spacer(Modifier.height(34.dp))

            when (destination) {
                Destination.Home -> HomeContent(
                    onOpenLibrary = { destination = Destination.Library }
                )
                Destination.Search -> SearchContent(
                    query = query,
                    onQueryChange = { query = it }
                )
                Destination.Library -> LibraryContent()
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Neptunes",
            color = Paper,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp
        )
    }
}

@Composable
private fun HomeContent(onOpenLibrary: () -> Unit) {
    Text(
        text = "Home",
        color = Paper,
        fontSize = 38.sp,
        lineHeight = 43.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.4).sp
    )
    Spacer(Modifier.height(30.dp))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Panel,
        border = BorderStroke(1.dp, Line)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Collection",
                    color = Muted,
                    fontSize = 10.sp,
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.Bold
                )
                NeptuneIcon(
                    icon = NeptuneSymbol.MusicNote,
                    contentDescription = null,
                    size = 22.dp,
                    tint = Paper
                )
            }
            Spacer(Modifier.height(20.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenLibrary),
                color = Paper,
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Open library",
                        color = Ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    NeptuneIcon(
                        icon = NeptuneSymbol.ArrowUpRight,
                        contentDescription = null,
                        size = 16.dp,
                        tint = Ink
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(32.dp))
    SectionHeading(title = "Moods")
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MoodTile(modifier = Modifier.weight(1f), title = "Focus")
        MoodTile(modifier = Modifier.weight(1f), title = "Unwind")
    }
}

@Composable
private fun MoodTile(modifier: Modifier = Modifier, title: String) {
    Surface(
        modifier = modifier.height(112.dp),
        color = Color(0xFF101010),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Line)
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(title, color = Paper, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SearchContent(query: String, onQueryChange: (String) -> Unit) {
    Text(
        text = "Search",
        color = Paper,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.8).sp
    )
    Spacer(Modifier.height(22.dp))
    Surface(
        color = Panel,
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(1.dp, Line)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeptuneIcon(
                icon = NeptuneSymbol.Search,
                contentDescription = null,
                size = 20.dp,
                tint = Muted
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Paper),
                decorationBox = { innerTextField ->
                    Box {
                        if (query.isEmpty()) {
                            Text("Search your music", color = Muted, fontSize = 14.sp)
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

@Composable
private fun LibraryContent() {
    Text(
        text = "Library",
        color = Paper,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.8).sp
    )
    Spacer(Modifier.height(28.dp))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Panel,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Line)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color(0xFF202020), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                NeptuneIcon(
                    icon = NeptuneSymbol.MusicNote,
                    contentDescription = null,
                    size = 26.dp,
                    tint = Paper
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Nothing here yet",
                color = Paper,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(
        text = title,
        color = Muted,
        fontSize = 10.sp,
        letterSpacing = 1.6.sp,
        fontWeight = FontWeight.Bold
    )
}
