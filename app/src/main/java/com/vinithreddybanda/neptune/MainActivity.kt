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
import com.vinithreddybanda.neptune.ui.theme.NeptuneTypography
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090909)
private val Panel = Color(0xFF141414)
private val Line = Color(0xFF292929)
private val Muted = Color(0xFF929292)
private val Paper = Color(0xFFF5F5F5)

private enum class Destination(val label: String, val symbol: String) {
    Home("Home", "⌂"),
    Search("Search", "⌕"),
    Library("Library", "▤")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(typography = NeptuneTypography, colorScheme = darkColorScheme(
                background = Ink,
                surface = Panel,
                onBackground = Paper,
                onSurface = Paper,
                primary = Paper,
                onPrimary = Ink,
                secondary = Muted
            )) {
                CompositionLocalProvider(
                    LocalTextStyle provides NeptuneTypography.bodyLarge
                ) {
                    NeptuneApp()
                }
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
            NavigationBar(
                containerColor = Color(0xFF0E0E0E),
                contentColor = Paper
            ) {
                Destination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = destination == item,
                        onClick = { destination = item },
                        icon = {
                            Text(
                                text = item.symbol,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        label = {
                            Text(text = item.label, fontSize = 11.sp)
                        }
                    )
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
        Column {
            Text(
                text = "NEPTUNES",
                color = Paper,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "YOUR MUSIC. YOUR SPACE.",
                color = Muted,
                fontSize = 9.sp,
                letterSpacing = 2.sp
            )
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(Panel, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("N", color = Paper, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeContent(onOpenLibrary: () -> Unit) {
    Text(
        text = "A quieter way\nto listen.",
        color = Paper,
        fontSize = 38.sp,
        lineHeight = 43.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.4).sp
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = "All your music, in one considered space.",
        color = Muted,
        fontSize = 14.sp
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
                    text = "YOUR COLLECTION",
                    color = Muted,
                    fontSize = 10.sp,
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("♫", color = Paper, fontSize = 22.sp)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Start with your music",
                color = Paper,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = "Your local music collection will live here.",
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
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
                    Text("↗", color = Ink, fontSize = 15.sp)
                }
            }
        }
    }

    Spacer(Modifier.height(32.dp))
    SectionHeading(title = "MADE FOR THE MOMENT", trailing = "01")
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MoodTile(
            modifier = Modifier.weight(1f),
            title = "Focus",
            subtitle = "Stay in the flow"
        )
        MoodTile(
            modifier = Modifier.weight(1f),
            title = "Unwind",
            subtitle = "Take it slow"
        )
    }
}

@Composable
private fun MoodTile(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String
) {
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
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SearchContent(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Text(
        text = "Find your sound.",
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
            Text("⌕", color = Muted, fontSize = 21.sp)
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
    Spacer(Modifier.height(26.dp))
    Text(
        text = "SEARCH",
        color = Muted,
        fontSize = 10.sp,
        letterSpacing = 1.8.sp
    )
    Spacer(Modifier.height(10.dp))
    Text(
        text = "Search becomes useful once your local library is indexed.",
        color = Muted,
        fontSize = 13.sp,
        lineHeight = 19.sp
    )
}

@Composable
private fun LibraryContent() {
    Text(
        text = "Your library.",
        color = Paper,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.8).sp
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "A home for every track.",
        color = Muted,
        fontSize = 14.sp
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
                Text("♫", color = Paper, fontSize = 25.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Nothing here yet",
                color = Paper,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Your on-device tracks will appear in this space.",
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun SectionHeading(title: String, trailing: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 1.6.sp,
            fontWeight = FontWeight.Bold
        )
        Text(trailing, color = Muted, fontSize = 10.sp)
    }
}
