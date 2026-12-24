package com.example.musique.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

data class AppTheme(
    val id: String,
    val accent1: Color,
    val accent2: Color,
    val editAccent1: Color,
    val editAccent2: Color,
    val background: ImageBitmap,
    val logo: ImageBitmap,
    val splashScreen: ImageBitmap,
    @param:DrawableRes val arrowUp: Int,
    @param:DrawableRes val arrowDown: Int,
    @param:DrawableRes val musicNote: Int,
    @param:DrawableRes val musicNoteAlt: Int,
    @param:DrawableRes val loop: Int,
    @param:DrawableRes val loopAlt: Int,
    @param:DrawableRes val tile: Int,
    @param:DrawableRes val tileAlternate: Int,
    @param:DrawableRes val sliderThumb: Int,
    @param:DrawableRes val sliderTrack: Int,
    @param:DrawableRes val sliderFilled: Int,
    @param:DrawableRes val sliderThumbAlternate: Int,
    @param:DrawableRes val sliderTrackAlternate: Int,
    @param:DrawableRes val sliderFilledAlternate: Int,
    @param:DrawableRes val connector: Int,
    @param:DrawableRes val editSymbol: Int,
    @param:DrawableRes val settings: Int,
    @param:DrawableRes val settingsTitle: Int
)