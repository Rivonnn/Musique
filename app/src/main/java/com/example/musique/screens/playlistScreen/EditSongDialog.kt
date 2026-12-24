package com.example.musique.screens.playlistScreen

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.musique.LocalAppTheme
import com.example.musique.ui.components.NinePatchImage
import com.example.musique.ui.components.PixelButton
import com.example.musique.ui.components.PixelTextField

@Composable
fun EditSongDialog(
    title: String,
    onTitleChange: (String) -> Unit,
    artist: String,
    onArtistChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onAddImageClick: () -> Unit,
    onRemoveImageClick: () -> Unit,
    onDelete: () -> Unit,
    onSave: () -> Unit,
    imageUri: Uri?
) {
    val theme = LocalAppTheme.current
    var editMode by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Box {
            NinePatchImage(
                drawableRes = theme.tile, modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .wrapContentHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Edit Song!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (editMode) theme.editAccent2 else theme.accent2,
                    modifier = Modifier.padding(bottom = 8.dp),
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DialogArt(
                        imageUri = imageUri, editMode = editMode, onClick = {
                            editMode = !editMode
                            confirmDelete = false
                        })
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelTextField(
                            isEditMode = editMode,
                            value = title,
                            onValueChange = onTitleChange,
                            label = "Enter Title",
                        )
                        PixelTextField(
                            isEditMode = editMode,
                            value = artist,
                            onValueChange = onArtistChange,
                            label = "Enter Artist",
                        )
                    }
                }

                EmptyFieldWarning(
                    visible = title.isBlank() || artist.isBlank(), editMode = editMode
                )

                DialogActions(editMode = editMode, confirmDelete = confirmDelete, onDeleteClick = {
                    if (confirmDelete) onDelete() else confirmDelete = true
                }, onSave = onSave, onRemoveImage = {
                    onRemoveImageClick()
                    editMode = false
                }, onChangeImage = {
                    onAddImageClick()
                    editMode = false
                })
            }
        }
    }
}

@Composable
private fun DialogArt(imageUri: Uri?, editMode: Boolean, onClick: () -> Unit) {
    val theme = LocalAppTheme.current
    val shape = RoundedCornerShape(16.dp)
    val artModifier = Modifier
        .fillMaxSize()
        .border(
            width = 2.dp, color = if (editMode) theme.editAccent2 else theme.accent2, shape = shape
        )
        .clip(shape)
        .clickable(onClick = onClick)

    Box(modifier = Modifier.size(80.dp)) {
        if (imageUri != null) {
            AsyncImage(
                model = imageUri,
                contentDescription = null,
                modifier = artModifier,
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(
                    id = if (editMode) theme.musicNoteAlt else theme.musicNote
                ), contentDescription = null, modifier = artModifier
            )
        }
        Image(
            painter = painterResource(id = theme.editSymbol),
            contentDescription = null,
            modifier = Modifier
                .size(30.dp)
                .padding(all = 4.dp)
                .align(Alignment.TopStart)
        )
    }
}

@Composable
private fun EmptyFieldWarning(visible: Boolean, editMode: Boolean) {
    val theme = LocalAppTheme.current
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(tween(200, easing = FastOutSlowInEasing)) + fadeIn(tween(200)),
        exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(150))
    ) {
        Text(
            "Title/Artist cannot be empty.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            textAlign = TextAlign.Center,
            color = if (editMode) theme.editAccent2 else theme.accent2
        )
    }
}

@Composable
private fun DialogActions(
    editMode: Boolean,
    confirmDelete: Boolean,
    onDeleteClick: () -> Unit,
    onSave: () -> Unit,
    onRemoveImage: () -> Unit,
    onChangeImage: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (editMode) {
            DialogButton(
                "Remove",
                onRemoveImage,
                Modifier.weight(1f),
                isEditMode = true
            )
            DialogButton(
                "Change",
                onChangeImage,
                Modifier.weight(1f),
                isEditMode = true
            )
        } else {
            DialogButton(
                text = if (confirmDelete) "Sure?" else "Delete",
                onClick = onDeleteClick,
                modifier = Modifier.weight(1f)
            )
            DialogButton(
                "Save",
                onSave,
                Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DialogButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier, isEditMode: Boolean = false
) {
    PixelButton(
        modifier = modifier.height(50.dp),
        onClick = onClick,
        isEditMode = isEditMode
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.offset(y = (-6).dp)
        )
    }
}