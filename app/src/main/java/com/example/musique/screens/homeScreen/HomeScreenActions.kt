package com.example.musique.screens.homeScreen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.musique.LocalAppTheme
import com.example.musique.MusicViewModel
import com.example.musique.ui.components.PixelButton

private enum class HomeDialog { AddSong, CreatePlaylist, CreateFromAddSong }

@Composable
fun HomeScreenActions(viewModel: MusicViewModel) {
    val context = LocalContext.current
    val playlists by viewModel.playlists.collectAsState()

    var openDialog by rememberSaveable { mutableStateOf<HomeDialog?>(null) }
    var selectedPlaylistId by rememberSaveable { mutableStateOf<Long?>(null) }

    val importing = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            openDialog = null
            selectedPlaylistId?.let { id ->
                viewModel.addSongFromUri(context, uri, id)
            }
            selectedPlaylistId = null
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HomeActionButton(
            text = "+ SONG",
            onClick = { openDialog = HomeDialog.AddSong },
            modifier = Modifier.weight(1f),
            textModifier = Modifier.offset(x = (-8).dp)
        )
        HomeActionButton(
            text = "+ PLAYLIST",
            onClick = { openDialog = HomeDialog.CreatePlaylist },
            modifier = Modifier.weight(1f)
        )
    }

    when (openDialog) {
        HomeDialog.AddSong -> SongAddDialog(
            playlistList = playlists,
            onPlaylistClick = { id ->
                selectedPlaylistId = id
                importing.launch(arrayOf("audio/*"))
            },
            onCreatePlaylist = { openDialog = HomeDialog.CreateFromAddSong },
            onDismiss = { openDialog = null }
        )

        HomeDialog.CreatePlaylist -> PlaylistCreateDialog(
            viewModel = viewModel,
            onDismiss = { openDialog = null }
        )

        HomeDialog.CreateFromAddSong -> PlaylistCreateDialog(
            viewModel = viewModel,
            onDismiss = { openDialog = HomeDialog.AddSong }
        )

        null -> Unit
    }
}

@Composable
private fun HomeActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textModifier: Modifier = Modifier,
) {
    val theme = LocalAppTheme.current

    PixelButton(
        onClick = onClick,
        backgroundRes = theme.tile,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            color = theme.accent2,
            modifier = textModifier
        )
    }
}