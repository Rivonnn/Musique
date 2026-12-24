package com.example.musique.screens.homeScreen

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.musique.LocalAppTheme
import com.example.musique.MusicViewModel
import com.example.musique.model.Playlist
import com.example.musique.ui.components.NinePatchImage

fun formatTotalDuration(totalMs: Long): String {
    val totalMinutes = totalMs / 1000 / 60
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}h${minutes}m"
        hours > 0 -> "${hours}h"
        else -> "${minutes}m"
    }
}

fun formatSongDuration(totalMs: Long): String {
    val totalSeconds = totalMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

/**
 * Two-column grid of playlist cards on the home screen. Each card shows the cover,
 * name, song count and total duration, all from one stats query (playlistsWithStats).
 * Tap opens the playlist; long-press opens the edit dialog (rename, change or
 * remove cover, delete).
 *
 * Name and cover are staged in newName/newImageUri while the dialog is open and are
 * only saved by Save, Change or Remove. Every path that closes the dialog with a
 * change keeps the typed name, falling back to the old name if it was blanked.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlaylistGrid(viewModel: MusicViewModel, onPlaylistClick: (Playlist) -> Unit) {
    val context = LocalContext.current
    val theme = LocalAppTheme.current
    val playlistsWithStats by viewModel.playlistsWithStats.collectAsState()

    var editPlaylist by remember { mutableStateOf<Playlist?>(null) }
    var newName by remember { mutableStateOf("") }
    var newImageUri by remember { mutableStateOf<Uri?>(null) }
    var pendingEditPlaylist by remember { mutableStateOf<Playlist?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            pendingEditPlaylist?.let {
                viewModel.updatePlaylist(
                    it.copy(name = newName.trim().ifBlank { it.name }, imageUri = uri)
                )
            }
        }
        pendingEditPlaylist = null
    }

    if (playlistsWithStats.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "As Empty as the Abyss...",
                fontSize = 24.sp,
                lineHeight = 32.sp,
                color = theme.accent2,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 64.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(playlistsWithStats, key = { it.playlist.id }) { stats ->
            val playlist = stats.playlist
            val songCount = stats.songCount
            val totalDuration = stats.totalDuration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = { onPlaylistClick(playlist) },
                        onLongClick = {
                            editPlaylist = playlist
                            newName = playlist.name
                            newImageUri = playlist.imageUri
                        }
                    )
            ) {
                NinePatchImage(
                    drawableRes = theme.tile,
                    modifier = Modifier.matchParentSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .padding(top = 8.dp, bottom = 4.dp)
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (playlist.imageUri != null) {
                            AsyncImage(
                                model = playlist.imageUri,
                                contentDescription = null,
                                modifier = Modifier
                                    .border(
                                        width = 2.dp,
                                        color = theme.accent2,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(id = theme.musicNote),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(112.dp)
                                    .graphicsLayer {
                                        compositingStrategy = CompositingStrategy.Offscreen
                                    }
                                    .drawWithContent {
                                        drawContent()
                                        drawRect(
                                            brush = Brush.radialGradient(
                                                0.7f to Color.Black,
                                                1f to Color.Transparent,
                                                center = center,
                                                radius = size.minDimension / 2f
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }
                            )
                        }
                    }
                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = theme.accent2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 22.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$songCount songs",
                            style = MaterialTheme.typography.labelLarge,
                            color = theme.accent2,
                            textAlign = TextAlign.Center,
                        )

                        Text(
                            text = formatTotalDuration(totalMs = totalDuration),
                            style = MaterialTheme.typography.labelLarge,
                            color = theme.accent2,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }

    editPlaylist?.let { playlist ->
        EditPlaylistDialog(
            name = newName,
            onNameChange = { newName = it },
            onDismiss = { editPlaylist = null },
            onAddImageClick = {
                pendingEditPlaylist = playlist
                editPlaylist = null
                imagePickerLauncher.launch(arrayOf("image/*"))
            },
            onRemoveImageClick = {
                viewModel.updatePlaylist(
                    playlist.copy(name = newName.trim().ifBlank { playlist.name }, imageUri = null)
                )
                newImageUri = null
                editPlaylist = null
            },
            onDelete = {
                if (viewModel.currentSong?.playlistId == playlist.id) {
                    viewModel.stopPlayback()
                }
                viewModel.deletePlaylist(playlist)
                editPlaylist = null
            },
            onSave = {
                if (newName.isNotBlank()) {
                    viewModel.updatePlaylist(
                        playlist.copy(
                            name = newName.trim(),
                            imageUri = newImageUri
                        )
                    )
                    editPlaylist = null
                }
            },
            imageUri = newImageUri
        )
    }
}