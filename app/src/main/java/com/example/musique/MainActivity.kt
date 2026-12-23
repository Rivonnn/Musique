package com.example.musique

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.musique.navigation.AppNavGraph
import com.example.musique.ui.theme.ProjectTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val viewModel: MusicViewModel = viewModel()
            val themeId = viewModel.themeId
            val theme = remember(themeId) { loadTheme(context, themeId) }

            CompositionLocalProvider(LocalAppTheme provides theme) {
                ProjectTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color.Transparent
                    ) {
                        val artworkBytes = getDefaultArtworkBytes()
                        SideEffect { viewModel.defaultArtworkBytes = artworkBytes }
                        val navController = rememberNavController()
                        AppNavGraph(
                            viewModel = viewModel,
                            navController = navController
                        )
                    }
                }
            }
        }
    }
}