package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.TaallamMainApp
import com.example.ui.components.SplashQuranScreen
import com.example.ui.theme.TaallamTheme
import com.example.ui.viewmodel.TaallamViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must run before setContent, ViewModels, or any Firebase operation.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val app = application as TaallamApp
        val factory = TaallamViewModel.Factory(app, app.container)

        setContent {
            val viewModel: TaallamViewModel = viewModel(factory = factory)
            val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()

            // Plays the Quran opening animation on EVERY fresh app launch (and when replayed from Settings)
            var showSplash by remember { mutableStateOf(true) }
            var splashReplayKey by remember { mutableIntStateOf(0) }

            val strings = stringsFor(prefs.language)

            TaallamTheme(themeMode = prefs.themeMode) {
                CompositionLocalProvider(
                    LocalAppLanguage provides prefs.language,
                    LocalAppStrings provides strings,
                    LocalLayoutDirection provides prefs.language.layoutDirection
                ) {
                    Crossfade(
                        targetState = showSplash,
                        animationSpec = tween(durationMillis = 420),
                        label = "splash_crossfade"
                    ) { isSplash ->
                        if (isSplash) {
                            androidx.compose.runtime.key(splashReplayKey) {
                                SplashQuranScreen(
                                    onFinished = { showSplash = false }
                                )
                            }
                        } else {
                            TaallamMainApp(
                                viewModel = viewModel,
                                onReplaySplash = {
                                    splashReplayKey++
                                    showSplash = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
