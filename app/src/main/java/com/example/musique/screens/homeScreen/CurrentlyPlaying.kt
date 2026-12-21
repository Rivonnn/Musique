package com.example.musique.screens.homeScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.musique.LocalAppTheme
import com.example.musique.MusicViewModel
import com.example.musique.ui.components.NinePatchImage
import com.example.musique.ui.components.PixelSlider

@Composable
fun CurrentlyPlaying(viewModel: MusicViewModel) {
    var song by remember { mutableStateOf(viewModel.currentSong) }
    var playlistName by remember { mutableStateOf(viewModel.currentPlaylistName) }
    viewModel.currentSong?.let {
        song = it
        playlistName = viewModel.currentPlaylistName
    }
    val shownSong = song ?: return
    val theme = LocalAppTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            // Flattens the card into one layer so it fades as a single unit
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .combinedClickable(
                onClick = { viewModel.togglePlayPause() },
                onLongClick = { viewModel.stopPlayback() })
    ) {
        NinePatchImage(
            drawableRes = theme.tileAlternate, modifier = Modifier.matchParentSize()
        )
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, start = 18.dp, end = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (shownSong.imageUri != null) {
                    AsyncImage(
                        model = shownSong.imageUri,
                        contentDescription = null,
                        modifier = Modifier
                            .size(52.dp)
                            .border(
                                width = 2.dp,
                                color = Color(0xff2b2a56),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Image(
                        painter = painterResource(id = theme.musicNoteAlt),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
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
                Column(
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = shownSong.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = theme.editAccent2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Artist: ${shownSong.artist}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.editAccent2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Playlist: $playlistName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.editAccent2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = formatSongDuration(shownSong.duration),
                    color = theme.editAccent2,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            PixelSlider(
                isAlternate = true,
                value = viewModel.sliderPosition,
                onValueChange = { viewModel.onSeekStart(it) },
                onValueChangeFinished = { viewModel.onSeekFinished() },
                valueRange = 0f..viewModel.songDuration,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 22.dp, start = 18.dp, end = 18.dp),
            )
        }
    }
}