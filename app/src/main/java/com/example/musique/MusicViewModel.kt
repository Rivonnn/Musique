package com.example.musique

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.musique.data.AppDatabase
import com.example.musique.model.Playlist
import com.example.musique.model.Song
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import kotlin.time.Duration.Companion.milliseconds

/**
 * MusicViewModel is shared by all the screens, so that playback state can survive across
 * navigation between 'Home' and 'Playlist'.
 *
 * Purpose of view model:
 * 1. Persistence: Songs and playlists live in Room (accessed from dao).
 * 2. Playback: The ExoPlayer lives inside MusicService, this class talks to it through
 *    controller and mirrors the player's state into Compose state so that the
 *    UI can observe it.
 */
class MusicViewModel(application: Application) : AndroidViewModel(application) {
    // Entry point to all Room queries.
    private val dao = AppDatabase.getDatabase(application).musicDao()

    // The MediaController which connects MusicService with MusicViewModel.
    // It is set to null initially as it takes some time to load at startup.
    var controller: MediaController? = null
        private set

    // Kept so that onCleared() can release the connection
    private var controllerFuture: ListenableFuture<MediaController>? = null

    // All playlists, collected as soon as the ViewModel exists so the list
    // is ready when screens open.
    val playlists = dao.getAllPlaylists()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Playlists plus each one's song count and total duration, from one query.
    val playlistsWithStats = dao.getAllPlaylistsWithStats()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // For the UI to know if music is currently playing or paused.
    var isPlaying by mutableStateOf(false)
        private set

    // Playback position in ms (Uses float as the slider uses float values.)
    var sliderPosition by mutableFloatStateOf(0f)
        private set

    // Track the duration of song, default to 1f so the slider doesn't fetch an empty 0..0 range.
    var songDuration by mutableFloatStateOf(1f)
        private set

    // Index of the song which is currently in play in currentQueue. (-1 means nothing is playing)
    var currentSongIndex by mutableIntStateOf(-1)
        private set

    // Is true when the user is dragging the slider
    // Needed so that the polling loop doesn't fight the manual dragging of the slider.
    var isSeeking by mutableStateOf(false)
        private set

    // Song which is shown on the home screen as the currentlyPlaying block.
    var currentSong by mutableStateOf<Song?>(null)
        private set

    // Mirrors shuffle mode, so that SHUFFLE button can change states.
    var isShuffled by mutableStateOf(false)
        private set

    // Mirrors loop mode, so that the LOOP button can change states.
    // Loop refers to looping of one song (REPEAT_MODE_ONE), not the entire queue of songs.
    var isLooping by mutableStateOf(false)
        private set

    // The songs passed to playSongs(), kept so the player's index can be mapped
    // back to a Song even if the on-screen list changes later.
    private var currentQueue: List<Song> = emptyList()

    // To determine the playlist of the song in currentlyPlaying block. (Used for the label)
    var currentPlaylistName by mutableStateOf<String?>(null)
        private set
    var currentPlaylistId by mutableStateOf<Long?>(null)
        private set

    /**
     * Runs once when MusicViewModel is created.
     *
     *  1. Connects to MusicService asynchronously and stores the controller.
     *  2. Registers a listener which stops playback when the last track ends.
     *  3. Starts the slider polling loop which copies the position, duration and index from
     *     the controller into Compose twice a second (500ms).
     *
     *  Polling loop is used as it's a simple way of moving the slider forward.
     */
    init {
        val sessionToken = SessionToken(
            getApplication(),
            ComponentName(getApplication(), MusicService::class.java)
        )
        controllerFuture = MediaController.Builder(getApplication(), sessionToken).buildAsync()

        // Connects to MusicService and then stores the controller.
        controllerFuture?.addListener({
            try {
                controller = controllerFuture?.get()
                controller?.addListener(object : Player.Listener {
                    // Stops playback when the last item ends.
                    // Otherwise, does nothing, the player advances itself.
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_ENDED && controller?.hasNextMediaItem() == false) {
                            stopPlayback()
                        }
                    }

                    override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                        isPlaying = isPlayingNow
                    }
                })

            } catch (_: Exception) {
                controller = null
            }
        }, MoreExecutors.directExecutor())

        // Polling loop which lasts the lifetime of MusicViewModel.
        // Skipped while paused or when user is manually dragging the slider.
        viewModelScope.launch {
            while (isActive) {
                if (isPlaying && !isSeeking) {
                    val c = controller ?: run {
                        delay(500.milliseconds)
                        continue
                    }
                    val pos = c.currentPosition.toFloat()
                    val dur = c.duration.takeIf { it > 0 }?.toFloat() ?: 1f
                    sliderPosition = pos
                    songDuration = dur
                    val newIndex = c.currentMediaItemIndex
                    // Catches track changes we didn't trigger (auto-advance, notification next/previous).
                    // Update currentlyPlaying and reset slider position with duration.
                    if (newIndex >= 0 && newIndex != currentSongIndex) {
                        currentSongIndex = newIndex
                        currentSong = currentQueue.getOrNull(newIndex)
                        sliderPosition = 0f
                        songDuration = 1f
                    }
                }
                delay(500.milliseconds)
            }
        }
    }

    // Releases the connection to MusicService.
    override fun onCleared() {
        super.onCleared()
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }

    // Playlist CRUD. Each launches in viewModelScope because the DAO functions are
    // suspend functions, which need a coroutine to run in.
    fun addPlaylist(name: String) {
        viewModelScope.launch {
            dao.insertPlaylist(Playlist(name = name))
        }
    }

    fun deletePlaylist(playlist: Playlist) {
        viewModelScope.launch {
            dao.deletePlaylist(playlist)
        }
    }

    fun updatePlaylist(playlist: Playlist) {
        if (currentPlaylistId == playlist.id) currentPlaylistName = playlist.name
        viewModelScope.launch { dao.updatePlaylist(playlist) }
    }

    // Simple insert, not related to file URI based insertion.
    fun addSong(song: Song) {
        viewModelScope.launch {
            val nextOrder = dao.getNextSortOrder(song.playlistId)
            dao.insertSong(song.copy(sortOrder = nextOrder))
        }
    }

    /**
     * Adds an audio file to a playlist. Shared by SongAdder (Home) and SongPicker
     * (Playlist screen), which differ only in which playlistId they pass.
     *
     * Steps: keep read access to the file across app restarts, read the embedded
     * tags (title/artist/duration), fall back to "Unknown", then save.
     *
     * Runs on Dispatchers.IO. Unreadable or corrupt files are skipped silently.
     *
     * NOTE: runs on the calling (main) thread and doesn't catch errors from a
     * corrupt file.
     */
    fun addSongFromUri(context: Context, uri: Uri, playlistId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Grant not persistable, the song plays this session but may not after a restart
            }

            fun getFileName(context: Context, uri: Uri): String? {
                return context.contentResolver.query(
                    uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        cursor.getString(0)?.substringBeforeLast('.')
                    } else null
                }
            }

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)

                val title = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?.takeIf { it.isNotBlank() }
                val artist = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?.takeIf { it.isNotBlank() }
                val durationMs = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L

                addSong(
                    Song(
                        playlistId = playlistId,
                        title = title ?: getFileName(context, uri) ?: "Unknown",
                        artist = artist ?: "Unknown",
                        duration = durationMs,
                        uri = uri
                    )
                )
            } catch (_: Exception) {
                // Unreadable or corrupt file, skip it instead of crashing
            } finally {
                retriever.release()
            }
        }
    }

    // Removes the song from the database. If it is in the playing queue, the
    // player and currentQueue are updated too; if it is the song playing now,
    // playback stops instead.
    fun deleteSong(song: Song) {
        val queueIndex = currentQueue.indexOfFirst { it.id == song.id }
        if (queueIndex >= 0) {
            if (currentSong?.id == song.id) {
                stopPlayback()
            } else {
                controller?.removeMediaItem(queueIndex)
                currentQueue = currentQueue.toMutableList().also { it.removeAt(queueIndex) }
                currentSongIndex = currentQueue.indexOfFirst { it.id == currentSong?.id }
            }
        }
        viewModelScope.launch { dao.deleteSong(song) }
    }

    fun updateSong(song: Song) {
        if (currentSong?.id == song.id) currentSong = song
        val i = currentQueue.indexOfFirst { it.id == song.id }
        if (i >= 0) {
            currentQueue = currentQueue.toMutableList().also { it[i] = song }
            song.uri?.let { controller?.replaceMediaItem(i, buildMediaItem(song, it)) }
            song.uri?.let { controller?.replaceMediaItem(i, buildMediaItem(song, it)) }
        }
        viewModelScope.launch { dao.updateSong(song) }
    }

    // A mutable copy of the current playlist which is displayed.
    // Used for swapSongs() so that it can reorder instantly before the database write finishes.
    private val _currentPlaylistSongs = MutableStateFlow<List<Song>>(emptyList())
    val currentPlaylistSongs: StateFlow<List<Song>> = _currentPlaylistSongs

    // Holds the active collector so opening a different playlist cancels the old one.
    // Otherwise, two would run and overwrite each other's list.
    private var songLoadJob: Job? = null

    // True from loadSongsForPlaylist() until the first emission.
    // NOTE: not read by any screen as of now, and the previous playlist's songs
    // stay in _currentPlaylistSongs meanwhile.
    private val _isLoadingPlaylistSongs = MutableStateFlow(false)
    val isLoadingPlaylistSongs: StateFlow<Boolean> = _isLoadingPlaylistSongs

    // Loads the songs of the current playlist for display.
    // Called from nav graph before navigating.
    fun loadSongsForPlaylist(playlistId: Long) {
        songLoadJob?.cancel()
        _isLoadingPlaylistSongs.value = true
        songLoadJob = viewModelScope.launch {
            dao.getSongsForPlaylist(playlistId).collect {
                _currentPlaylistSongs.value = it
                _isLoadingPlaylistSongs.value = false
            }
        }
    }

    /**
     * Starts playing songs from startIndex and records which playlist they came from.
     *
     * Songs with no uri can't be played, so they're left out of what the player gets.
     * That shifts positions, so adjustedStart converts the tapped song's position
     * in the full list into its position in the filtered list.
     *
     * Does nothing if there are no playable songs or the controller isn't connected yet,
     * so the UI never shows "playing" without audio.
     */
    fun playSongs(songs: List<Song>, startIndex: Int, playlistName: String, playlistId: Long) {
        // Only songs with a uri can be played. This filtered list becomes the queue everywhere.
        val playable = songs.filter { it.uri != null }
        if (playable.isEmpty()) return
        val player = controller ?: return

        // Position of the tapped song inside the filtered list (0 if it has no uri).
        val tappedId = songs.getOrNull(startIndex)?.id
        val adjustedStart = playable.indexOfFirst { it.id == tappedId }.takeIf { it >= 0 } ?: 0

        player.run {
            setMediaItems(playable.map { buildMediaItem(it, it.uri!!) }, adjustedStart, 0L)
            prepare()
            play()
        }
        currentQueue = playable
        currentSong = playable[adjustedStart]
        currentSongIndex = adjustedStart
        sliderPosition = 0f
        songDuration = 1f
        isPlaying = true
        currentPlaylistName = playlistName
        currentPlaylistId = playlistId
    }

    // Wraps a song's uri with its title, artist and cover so the media
    // notification can show them.
    private fun buildMediaItem(song: Song, uri: Uri): MediaItem {
        return MediaItem.Builder()
            .setUri(uri)
            .setMediaId(song.id.toString())
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(song.title)
                    .setArtist(song.artist)
                    .apply {
                        if (song.imageUri != null) {
                            setArtworkUri(song.imageUri)
                        } else {
                            setArtworkData(
                                defaultArtworkBytes,
                                MediaMetadata.PICTURE_TYPE_FRONT_COVER
                            )
                        }
                    }
                    .build()
            )
            .build()
    }

    // A toggle to keep track of play and pause states.
    fun togglePlayPause() {
        controller?.let {
            if (it.isPlaying) {
                it.pause()
                isPlaying = false
            } else {
                it.play()
                isPlaying = true
            }
        }
    }

    // Seeks the player to this position (ms). Called by onSeekFinished.
    private fun seekTo(position: Long) {
        controller?.seekTo(position)
    }

    // Stops the player and clears all now-playing state: song, index, playlist
    // name/id, queue and slider.
    // Called on long-press of the currently-playing card, when the last track
    // ends, or when the playing song or playlist is deleted.
    fun stopPlayback() {
        controller?.stop()
        isPlaying = false
        currentSongIndex = -1
        currentSong = null
        currentPlaylistName = null
        currentPlaylistId = null
        currentQueue = emptyList()
    }

    // onSeekStart updates the slider's position
    // onSeekFinished actually sets the position to the value
    /* The split is made so that the song continues as normal when the user is dragging
       the slider and change to the position only occurs when slider is released. */
    fun onSeekStart(position: Float) {
        isSeeking = true
        sliderPosition = position
    }

    fun onSeekFinished() {
        seekTo(sliderPosition.toLong())
        isSeeking = false
    }

    // Looks up a Playlist by ID from the loaded snapshot.
    // Null before playlists has emitted or after deletion
    // (NavGraph then shows a blank screen).
    fun getPlaylistById(id: Long): Playlist? {
        return playlists.value.find { it.id == id }
    }

    /**
     * Swaps two adjacent songs and stores the new order.
     *
     * The on-screen list is updated first, then, if this playlist is the one playing,
     * the swap is mirrored onto the player's queue (see syncSwapToPlayer). Finally, each
     * song's sortOrder is rewritten in the database.
     *
     * Playback is not interrupted, even when the playing song is one of the two.
     */
    fun swapSongs(playlistId: Long, fromIndex: Int, toIndex: Int) {
        // 1. Swap in the list the screen draws
        val reorderedSongs = _currentPlaylistSongs.value.toMutableList()
        val songA = reorderedSongs[fromIndex]
        val songB = reorderedSongs[toIndex]
        reorderedSongs[fromIndex] = songB
        reorderedSongs[toIndex] = songA
        _currentPlaylistSongs.value = reorderedSongs

        // 2. If this playlist is playing, mirror the swap in the player
        if (currentPlaylistId == playlistId) {
            syncSwapToPlayer(songA, songB)
        }

        // 3. Save the new order
        viewModelScope.launch {
            dao.updateSongs(reorderedSongs.mapIndexed { position, song ->
                song.copy(sortOrder = position)
            })
        }
    }

    // Applies a swap of two adjacent songs to the player's queue and
    // keeps currentQueue and currentSongIndex in sync.
    private fun syncSwapToPlayer(songA: Song, songB: Song) {
        val queuePosA = currentQueue.indexOfFirst { it.id == songA.id }
        val queuePosB = currentQueue.indexOfFirst { it.id == songB.id }

        val bothInQueue = queuePosA >= 0 && queuePosB >= 0
        val areNeighbors = kotlin.math.abs(queuePosA - queuePosB) == 1
        if (!bothInQueue || !areNeighbors) return

        controller?.moveMediaItem(queuePosA, queuePosB)

        val updatedQueue = currentQueue.toMutableList()
        java.util.Collections.swap(updatedQueue, queuePosA, queuePosB)
        currentQueue = updatedQueue

        currentSongIndex = currentQueue.indexOfFirst { it.id == currentSong?.id }
    }

    // On/Off toggle for shuffle, mirrors it for the SHUFFLE button state.
    fun toggleShuffle() {
        isShuffled = !isShuffled
        controller?.shuffleModeEnabled = isShuffled
    }

    // On/Off toggle for loop, mirrors it for the loop button state.
    // With REPEAT_MODE_ONE the player never reaches STATE_ENDED,
    // so the end of queue listener in init never fires while looping.
    fun toggleLoop() {
        isLooping = !isLooping
        controller?.repeatMode = if (isLooping) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    var defaultArtworkBytes: ByteArray = byteArrayOf()

    private val prefs = getApplication<Application>()
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    var themeId by mutableStateOf(prefs.getString("theme", null) ?: "wooden_forest")
        private set

    fun selectTheme(id: String) {
        themeId = id
        prefs.edit().putString("theme", id).apply()
    }

    fun onSongClick(songs: List<Song>, index: Int, playlist: Playlist) {
        val c = controller
        val isCurrent = songs[index].id == currentSong?.id
        val hasEnded = c?.isPlaying == false && c.playbackState == Player.STATE_ENDED

        if (!isCurrent || hasEnded) {
            playSongs(songs, index, playlist.name, playlist.id)
        } else {
            togglePlayPause()
        }
    }
}

// Fallback cover for songs with no image, decoded once and sent as PNG bytes.
@Composable
fun getDefaultArtworkBytes(): ByteArray {
    val context = LocalContext.current
    val musicNote = LocalAppTheme.current.musicNote

    return remember(musicNote) {
        val bitmap = BitmapFactory.decodeResource(
            context.resources,
            musicNote
        )

        ByteArrayOutputStream().also {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }.toByteArray()
    }
}