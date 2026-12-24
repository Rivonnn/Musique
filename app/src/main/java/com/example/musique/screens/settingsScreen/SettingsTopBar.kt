package com.example.musique.screens.settingsScreen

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.musique.LocalAppTheme
import com.example.musique.ui.components.PixelButton

@Composable
fun SettingsTopBar(onBack: () -> Unit) {
    val theme = LocalAppTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 4.dp)
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(theme.settingsTitle),
            contentDescription = "Settings",
            modifier = Modifier
                .height(64.dp),
            contentScale = ContentScale.Fit
        )
        PixelButton(
            onClick = onBack,
            backgroundRes = theme.tile,
            modifier = Modifier
                .width(72.dp)
                .padding(top = 4.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            Image(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Back",
                modifier = Modifier.size(44.dp),
                colorFilter = ColorFilter.tint(theme.accent2)
            )
        }
    }
}