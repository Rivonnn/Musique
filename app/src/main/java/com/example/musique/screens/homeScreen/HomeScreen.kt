package com.example.musique.screens.homeScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.musique.LocalAppTheme
import com.example.musique.MusicViewModel
import com.example.musique.model.Playlist

/**
 * Home screen: header, the now-playing card (only visible while a song is loaded),
 * the + SONG / + PLAYLIST buttons, and the playlist grid, over the shared background.
 * Navigation to a playlist is handled by the caller through onPlaylistClick.
 */
@Composable
fun HomeScreen(
    viewModel: MusicViewModel = viewModel(),
    onPlaylistClick: (Playlist) -> Unit,
    onSettingsClick: () -> Unit
) {
    val theme = LocalAppTheme.current
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            bitmap = theme.background,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { HomeScreenTopBar(onSettingsClick) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedVisibility(
                    visible = viewModel.currentSong != null,
                    enter = expandVertically(tween(250, easing = FastOutSlowInEasing)) + fadeIn(
                        tween(250)
                    ),
                    exit = fadeOut(tween(200)) + shrinkVertically(
                        tween(
                            300,
                            easing = FastOutSlowInEasing
                        )
                    )
                ) {
                    CurrentlyPlaying(viewModel = viewModel)
                }
                HomeScreenActions(viewModel)
                PlaylistGrid(
                    viewModel = viewModel,
                    onPlaylistClick = onPlaylistClick
                )
            }
        }
    }
}
