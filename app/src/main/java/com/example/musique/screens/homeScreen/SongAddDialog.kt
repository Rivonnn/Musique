package com.example.musique.screens.homeScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.musique.LocalAppTheme
import com.example.musique.model.Playlist
import com.example.musique.ui.components.PixelButton
import com.example.musique.ui.components.PixelDialog

@Composable
fun SongAddDialog(
    playlistList: List<Playlist>,
    onPlaylistClick: (Long) -> Unit,
    onCreatePlaylist: () -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = LocalAppTheme.current

    PixelDialog(onDismiss = onDismiss) {
        Text(
            "Add Songs!",
            style = MaterialTheme.typography.headlineLarge,
            color = theme.accent2
        )
        PixelButton(
            onClick = onCreatePlaylist,
            contentPadding = PaddingValues(bottom = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
        ) {
            Text(
                text = "CREATE PLAYLIST!",
                color = theme.accent2,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        if (playlistList.isNotEmpty()) {
            LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                items(playlistList, key = { it.id }) { playlist ->
                    TextButton(
                        onClick = { onPlaylistClick(playlist.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(start = 8.dp, end = 8.dp, bottom = 4.dp),
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = theme.accent1,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(2.dp, theme.accent2),
                    ) {
                        Text(
                            playlist.name,
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = theme.accent2
                        )
                    }
                }
            }
        }

        Text(
            text = if (playlistList.isEmpty()) "Create a playlist first" else "Select a playlist",
            style = MaterialTheme.typography.bodyLarge,
            color = theme.accent2,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 16.dp)
        )
    }
}