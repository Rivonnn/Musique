package com.example.musique.screens.playlistScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.musique.LocalAppTheme
import com.example.musique.MusicViewModel
import com.example.musique.R
import com.example.musique.loadTheme
import com.example.musique.model.Playlist
import com.example.musique.model.Song
import com.example.musique.screens.homeScreen.formatSongDuration
import com.example.musique.ui.components.NinePatchImage
import com.example.musique.ui.components.PixelSlider
import com.example.musique.ui.components.PixelTextButton

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SongListItem(
    viewModel: MusicViewModel,
    playlist: Playlist,
    song: Song,
    songs: List<Song>,
    index: Int,
    isLast: Boolean,
    isCurrent: Boolean,
    onLongClick: () -> Unit,
) {
    val theme = LocalAppTheme.current
    // Connector between song cards
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .padding(horizontal = 38.dp)
    ) {
        NinePatchImage(
            drawableRes = R.drawable.img_connectors, modifier = Modifier.matchParentSize()
        )
    }

    // Song card
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .combinedClickable(
                onClick = {
                    val c = viewModel.controller
                    if (!isCurrent || (c?.isPlaying == false && c.playbackState == Player.STATE_ENDED)) {
                        viewModel.playSongs(songs, index, playlist.name, playlist.id)
                    } else {
                        viewModel.togglePlayPause()
                    }
                }, onLongClick = onLongClick
            )
    ) {
        NinePatchImage(
            drawableRes = theme.tile, modifier = Modifier.matchParentSize()
        )
        // Padding here is constant so the card never changes size when isCurrent flips.
        Column(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, start = 16.dp, end = 16.dp)
                    .offset(y = (-3).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (song.imageUri != null) {
                    AsyncImage(
                        model = song.imageUri,
                        contentDescription = null,
                        modifier = Modifier
                            .size(52.dp)
                            .border(
                                width = 1.5.dp,
                                color = Color(0xff175546),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_music_note_teal),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .border(
                                width = 1.5.dp,
                                color = Color(0xff175546),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = theme.accent2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.accent2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    AnimatedVisibility(
                        visible = isCurrent,
                        enter = fadeIn(animationSpec = tween(350)),
                        exit = fadeOut(animationSpec = tween(350))
                    ) {
                        Image(
                            painter = painterResource(
                                if (viewModel.isLooping) R.drawable.ic_loop_active else R.drawable.ic_loop
                            ),
                            contentDescription = null,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { viewModel.toggleLoop() })
                    }

                    Text(
                        text = formatSongDuration(song.duration),
                        style = MaterialTheme.typography.bodyLarge,
                        color = theme.accent2,
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                    modifier = Modifier.height(52.dp)
                ) {
                    if (index > 0) {
                        PixelTextButton(
                            modifier = Modifier.size(22.dp),
                            backgroundRes = R.drawable.ic_arrow_up,
                            onClick = { viewModel.swapSongs(playlist.id, index, index - 1) })
                    }
                    if (!isLast) {
                        PixelTextButton(
                            modifier = Modifier.size(22.dp),
                            backgroundRes = R.drawable.ic_arrow_down,
                            onClick = { viewModel.swapSongs(playlist.id, index, index + 1) })
                    }
                }
            }

            AnimatedVisibility(
                visible = isCurrent,
                enter = expandVertically(
                    animationSpec = tween(150, easing = FastOutSlowInEasing)
                ) + fadeIn(
                    animationSpec = tween(250, delayMillis = 250)
                ),
                exit = fadeOut(tween(150)) + shrinkVertically(
                    animationSpec = tween(250, easing = FastOutSlowInEasing)
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .padding(horizontal = 16.dp)
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                ) {
                    PixelSlider(
                        value = viewModel.sliderPosition,
                        onValueChange = { viewModel.onSeekStart(it) },
                        onValueChangeFinished = { viewModel.onSeekFinished() },
                        valueRange = 0f..viewModel.songDuration,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}