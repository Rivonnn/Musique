package com.example.musique.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.musique.LocalAppTheme
import com.example.musique.R

// A nine-patch drawn narrower than its fixed corners renders garbled.
// Set this to the filled-track drawable's fixed left + right size; raise it if you still
// see a glitch at the start of a song. The filled bar is never drawn narrower than this.
private val MinFilledWidth = 12.dp

// One height for the track background, the filled bar and their containers.
private val TrackHeight = 18.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PixelSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    isAlternate: Boolean = false,
    thumbRes: Int? = null,
    trackBgRes: Int? = null,
    trackFilledRes: Int? = null,
) {
    val theme = LocalAppTheme.current
    val thumb = thumbRes
        ?: if (isAlternate) theme.sliderThumbAlternate else theme.sliderThumb
    val trackBg = trackBgRes
        ?: if (isAlternate) theme.sliderTrackAlternate else theme.sliderTrack
    val trackFilled = trackFilledRes
        ?: if (isAlternate) theme.sliderFilledAlternate else theme.sliderFilled
    Slider(
        value = value,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        valueRange = valueRange,
        modifier = modifier.height(24.dp),
        thumb = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(24.dp)
            ) {
                Image(
                    painter = painterResource(thumb),
                    contentDescription = null,
                    modifier = Modifier.requiredSize(24.dp)
                )
            }
        },
        track = { sliderState ->
            val fraction = (sliderState.value - valueRange.start) /
                    (valueRange.endInclusive - valueRange.start)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TrackHeight),
                contentAlignment = Alignment.CenterStart
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(TrackHeight)
                ) {
                    val totalWidth = maxWidth
                    val filledWidth = maxOf(totalWidth * fraction, MinFilledWidth)
                    NinePatchImage(
                        drawableRes = trackBg,
                        modifier = Modifier.fillMaxSize()
                    )
                    NinePatchImage(
                        drawableRes = trackFilled,
                        modifier = Modifier
                            .width(filledWidth)
                            .height(TrackHeight)
                    )
                }
            }
        }
    )
}