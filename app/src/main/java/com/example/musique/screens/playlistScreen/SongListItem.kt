package com.example.musique.screens.playlistScreen

import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.musique.LocalAppTheme
import com.example.musique.MusicViewModel
import com.example.musique.model.Playlist
import com.example.musique.model.Song
import com.example.musique.screens.homeScreen.formatSongDuration
import com.example.musique.ui.components.NinePatchImage
import com.example.musique.ui.components.PixelButton
import com.example.musique.ui.components.PixelSlider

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
    Connector()
    SongCard(
        viewModel = viewModel,
        song = song,
        isCurrent = isCurrent,
        onClick = { viewModel.onSongClick(songs, index, playlist) },
        onLongClick = onLongClick,
        onMoveUp = { viewModel.swapSongs(playlist.id, index, index - 1) }.takeIf { index > 0 },
        onMoveDown = { viewModel.swapSongs(playlist.id, index, index + 1) }.takeIf { !isLast }
    )
}

// Connector between song cards
@Composable
private fun Connector() {
    val theme = LocalAppTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(13.dp)
            .padding(horizontal = 38.dp)
    ) {
        NinePatchImage(
            drawableRes = theme.connector,
            modifier = Modifier.matchParentSize()
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SongCard(
    viewModel: MusicViewModel,
    song: Song,
    isCurrent: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?
) {
    val theme = LocalAppTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        NinePatchImage(
            drawableRes = theme.tile, modifier = Modifier.matchParentSize()
        )
        // Padding here is constant so the card never changes size when isCurrent flips.
        Column(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SongArt(song.imageUri)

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

                LoopAndDuration(
                    isCurrent = isCurrent,
                    isLooping = viewModel.isLooping,
                    duration = formatSongDuration(song.duration),
                    onToggleLoop = { viewModel.toggleLoop() }
                )

                ReorderArrows(onMoveUp = onMoveUp, onMoveDown = onMoveDown)
            }

            SeekBar(viewModel = viewModel, visible = isCurrent)
        }
    }
}

@Composable
private fun SongArt(imageUri: Uri?) {
    val theme = LocalAppTheme.current
    val shape = RoundedCornerShape(16.dp)
    val artModifier = Modifier
        .size(52.dp)
        .border(width = 1.5.dp, color = theme.accent2, shape = shape)
        .clip(shape)

    if (imageUri != null) {
        AsyncImage(
            model = imageUri,
            contentDescription = null,
            modifier = artModifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Image(
            painter = painterResource(id = theme.musicNote),
            contentDescription = null,
            modifier = artModifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun LoopAndDuration(
    isCurrent: Boolean,
    isLooping: Boolean,
    duration: String,
    onToggleLoop: () -> Unit
) {
    val theme = LocalAppTheme.current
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
                painter = painterResource(if (isLooping) theme.loopAlt else theme.loop),
                contentDescription = null,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onToggleLoop() }
            )
        }

        Text(
            text = duration,
            style = MaterialTheme.typography.bodyLarge,
            color = theme.accent2,
        )
    }
}

@Composable
private fun ReorderArrows(
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?
) {
    val theme = LocalAppTheme.current
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        modifier = Modifier.height(52.dp)
    ) {
        if (onMoveUp != null) {
            PixelButton(
                modifier = Modifier.size(22.dp),
                backgroundRes = theme.arrowUp,
                onClick = onMoveUp
            )
        }
        if (onMoveDown != null) {
            PixelButton(
                modifier = Modifier.size(22.dp),
                backgroundRes = theme.arrowDown,
                onClick = onMoveDown
            )
        }
    }
}

@Composable
private fun SeekBar(viewModel: MusicViewModel, visible: Boolean) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(
            animationSpec = tween(250, easing = FastOutSlowInEasing)
        ) + fadeIn(
            animationSpec = tween(250, delayMillis = 250)
        ),
        exit = fadeOut(tween(250)) + shrinkVertically(
            animationSpec = tween(250, easing = FastOutSlowInEasing)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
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