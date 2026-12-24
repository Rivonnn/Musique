package com.example.musique.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.musique.LocalAppTheme

@Composable
fun PixelTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    cursorColour: Color? = null,
    textColor: Color? = null,
    onDone: (() -> Unit)? = null,
    isEditMode: Boolean = false
) {
    val theme = LocalAppTheme.current
    val bg = backgroundColor ?: if (isEditMode) theme.editAccent1 else theme.accent1
    val border = borderColor ?: if (isEditMode) theme.editAccent2 else theme.accent2
    val cursor = cursorColour ?: border
    val text = textColor ?: border

    val selectionColors = TextSelectionColors(
        handleColor = cursor,
        backgroundColor = cursor.copy(alpha = 0.4f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, border, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
    ) {
        CompositionLocalProvider(LocalTextSelectionColors provides selectionColors) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = text),
                cursorBrush = SolidColor(cursor),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = if (onDone != null) KeyboardActions(onDone = { onDone() })
                else KeyboardActions.Default,
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 36.dp)
                            .background(bg)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = text.copy(alpha = 0.6f),
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}