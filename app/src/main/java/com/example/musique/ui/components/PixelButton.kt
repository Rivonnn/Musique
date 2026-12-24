package com.example.musique.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.musique.LocalAppTheme

@Composable
fun PixelButton(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
    backgroundRes: Int? = null,
    isEditMode: Boolean = false,
    content: @Composable () -> Unit = {}
) {
    val theme = LocalAppTheme.current
    val tile = backgroundRes ?: if (isEditMode) theme.tileAlternate else theme.tile
    val contentColor = if (isEditMode) theme.editAccent2 else theme.accent2

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 50.dp)
            .then(
                if (onClick != null)
                    Modifier.clickable(onClick = onClick)
                else
                    Modifier
            )
    ) {
        NinePatchImage(
            drawableRes = tile,
            modifier = Modifier.matchParentSize()
        )
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                modifier = Modifier.padding(contentPadding)
            ) {
                content()
            }
        }
    }
}