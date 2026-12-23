package com.example.musique.screens.homeScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.musique.LocalAppTheme

@Composable
fun MusicAppHeader() {
    val theme = LocalAppTheme.current
    Image(
        bitmap = theme.logo,
        contentDescription = "Musique",
        modifier = Modifier
            .height(64.dp),
        contentScale = ContentScale.Fit
    )
}