package com.example.musique.screens.settingsScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.musique.LocalAppTheme
import com.example.musique.ui.components.NinePatchImage
import com.example.musique.ui.components.PixelButton

@Composable
fun ThemePicker(onThemeSelected: (String) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val themes = listOf(
        "wooden_forest" to "WOODEN FOREST",
        "deep_ocean" to "DEEP OCEAN"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        PixelButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 8.dp)
        ) {
            Text("THEMES", fontSize = 24.sp)
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column (
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                themes.forEach { (id, name) ->
                    ThemeConnector()
                    PixelButton(
                        onClick = { onThemeSelected(id) },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        Text(name, fontSize = 24.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeConnector() {
    val theme = LocalAppTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(13.dp)
            .padding(horizontal = 38.dp)
    ) {
        NinePatchImage(
            drawableRes = theme.connector,
            modifier = Modifier.matchParentSize()
        )
    }
}