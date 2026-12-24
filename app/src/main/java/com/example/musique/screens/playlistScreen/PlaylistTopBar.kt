package com.example.musique.screens.playlistScreen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.musique.ui.components.PixelButton

@Composable
fun PlaylistTopBar(
    onBack: () -> Unit,
    isShuffled: Boolean,
    onToggleShuffle: () -> Unit,
    onSongPicked: (Uri) -> Unit
) {
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) onSongPicked(uri)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 8.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        PixelButton(onClick = onBack) {
            ButtonLabel("BACK")
        }
        PixelButton(onClick = onToggleShuffle, isEditMode = isShuffled) {
            ButtonLabel("SHUFFLE")
        }
        PixelButton(onClick = { picker.launch(arrayOf("audio/*")) }) {
            ButtonLabel("ADD")
        }
    }
}

@Composable
private fun ButtonLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.offset(y = (-6).dp)
    )
}