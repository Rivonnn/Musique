package com.example.musique.screens.homeScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.example.musique.LocalAppTheme
import com.example.musique.ui.components.PixelButton

@Composable
fun SettingsButton(onClick: () -> Unit) {
    val theme = LocalAppTheme.current
    PixelButton(
        onClick = onClick,
        backgroundRes = theme.tile,
        modifier = Modifier.width(72.dp).padding(top = 2.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        Image(
            imageVector = Icons.Default.Menu,
            contentDescription = "Menu",
            modifier = Modifier.size(44.dp),
            colorFilter = ColorFilter.tint(theme.accent2)
        )
    }

}