package com.example.musique.screens.homeScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.musique.LocalAppTheme
import com.example.musique.ui.components.PixelButton

@Composable
fun HomeScreenTopBar(onSettingsClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 4.dp)
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        MusicAppHeader()
        SettingsButton(onClick = onSettingsClick)
    }
}


@Composable
private fun MusicAppHeader() {
    val theme = LocalAppTheme.current
    Image(
        bitmap = theme.logo,
        contentDescription = "Musique",
        modifier = Modifier
            .height(64.dp),
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun SettingsButton(onClick: () -> Unit) {
    val theme = LocalAppTheme.current
    PixelButton(
        onClick = onClick,
        backgroundRes = theme.tile,
        modifier = Modifier
            .width(72.dp)
            .padding(top = 2.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        Image(
            imageVector = Icons.Default.Menu,
            contentDescription = "Settings",
            modifier = Modifier.size(44.dp),
            colorFilter = ColorFilter.tint(theme.accent2)
        )
    }

}