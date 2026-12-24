package com.example.musique

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.musique.model.AppTheme
import org.json.JSONObject

fun loadTheme(context: Context, id: String): AppTheme {
    val base = "themes/$id"
    val text = context.assets.open("$base/theme.json")
        .bufferedReader().use { it.readText() }
    val root = JSONObject(text)
    val colors = root.getJSONObject("colors")
    val assets = root.getJSONObject("assets")
    val drawables = root.getJSONObject("drawables")

    fun image(file: String): ImageBitmap =
        context.assets.open("$base/$file").use {
            BitmapFactory.decodeStream(it).asImageBitmap()
        }

    fun drawable(key: String): Int = context.resources.getIdentifier(
        drawables.getString(key), "drawable", context.packageName
    )

    fun color(key: String): Color =
        Color(android.graphics.Color.parseColor(colors.getString(key)))

    return AppTheme(
        id = id,
        accent1 = color("accent1"),
        accent2 = color("accent2"),
        editAccent1 = color("editAccent1"),
        editAccent2 = color("editAccent2"),
        background = image(assets.getString("background")),
        logo = image(assets.getString("logo")),
        splashScreen = image(assets.getString("splashScreen")),
        arrowUp = drawable("arrowUp"),
        arrowDown = drawable("arrowDown"),
        musicNote = drawable("musicNote"),
        musicNoteAlt = drawable("musicNoteAlt"),
        tile = drawable("tile"),
        tileAlternate = drawable("tileAlternate"),
        sliderThumb = drawable("sliderThumb"),
        sliderTrack = drawable("sliderTrack"),
        sliderFilled = drawable("sliderFilled"),
        sliderThumbAlternate = drawable("sliderThumbAlternate"),
        sliderTrackAlternate = drawable("sliderTrackAlternate"),
        sliderFilledAlternate = drawable("sliderFilledAlternate"),
        loop = drawable("loop"),
        loopAlt = drawable("loopAlt"),
        connector = drawable("connector"),
        editSymbol = drawable("editSymbol"),
        settings = drawable("settings"),
        settingsTitle = drawable("settingsTitle")
    )
}

val LocalAppTheme = staticCompositionLocalOf<AppTheme> {
    error("No theme provided")
}