package com.example.musique.screens.homeScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.musique.LocalAppTheme
import com.example.musique.MusicViewModel
import com.example.musique.ui.components.PixelButton
import com.example.musique.ui.components.PixelDialog
import com.example.musique.ui.components.PixelTextField

@Composable
fun PlaylistCreateDialog(viewModel: MusicViewModel, onDismiss: () -> Unit) {
    val theme = LocalAppTheme.current
    var name by rememberSaveable { mutableStateOf("") }

    fun submit() {
        if (name.isNotBlank()) {
            viewModel.addPlaylist(name.trim())
            onDismiss()
        }
    }

    PixelDialog(onDismiss = onDismiss, contentPadding = PaddingValues(24.dp)) {
        Text(
            "Create Playlist!",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 10.dp),
            color = theme.accent2
        )
        PixelTextField(
            value = name,
            onValueChange = { name = it },
            label = "Playlist Name",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            onDone = { submit() }
        )

        Spacer(Modifier.height(8.dp))

        AnimatedVisibility(
            visible = name.isBlank(),
            enter = expandVertically(tween(200, easing = FastOutSlowInEasing)) +
                    fadeIn(tween(200)),
            exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) +
                    fadeOut(tween(150))
        ) {
            Text(
                "Playlist name cannot be empty.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                textAlign = TextAlign.Center,
                color = theme.accent2
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PixelButton(
                onClick = onDismiss,
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("CANCEL", style = MaterialTheme.typography.bodyLarge, color = theme.accent2)
            }
            PixelButton(
                onClick = { submit() },
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("CREATE", style = MaterialTheme.typography.bodyLarge, color = theme.accent2)
            }
        }
    }
}