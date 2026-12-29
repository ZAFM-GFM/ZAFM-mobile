package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.HymnPlaybackService
import com.example.model.ThemeMode
import com.example.ui.AppUpdateViewModel
import com.example.ui.HymnViewModel
import com.example.ui.MinistryViewModel
import com.example.ui.ZafmHymnsApp
import com.example.ui.screens.ZafmSplashScreen
import com.example.ui.theme.ZafmHymnsTheme

class MainActivity : ComponentActivity() {
    private val hymnViewModel: HymnViewModel by viewModels()
    private val ministryViewModel: MinistryViewModel by viewModels()
    private val updateViewModel: AppUpdateViewModel by viewModels()
    private val pendingOpenAudioHymn = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (intent?.getBooleanExtra(HymnPlaybackService.EXTRA_OPEN_AUDIO_HYMN, false) == true) {
            pendingOpenAudioHymn.value = true
            intent?.removeExtra(HymnPlaybackService.EXTRA_OPEN_AUDIO_HYMN)
        }
        setContent {
            val uiState by hymnViewModel.uiState.collectAsStateWithLifecycle()
            val ministryState by ministryViewModel.uiState.collectAsStateWithLifecycle()
            val updateState by updateViewModel.uiState.collectAsStateWithLifecycle()
            val openAudioPending by pendingOpenAudioHymn
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (uiState.preferences.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            LaunchedEffect(uiState.isLoading) {
                if (!uiState.isLoading) {
                    updateViewModel.autoCheckOnLaunch()
                }
            }

            LaunchedEffect(uiState.isLoading, openAudioPending, uiState.audioState.activeHymnId) {
                if (!uiState.isLoading && openAudioPending && uiState.audioState.activeHymnId != null) {
                    pendingOpenAudioHymn.value = false
                    hymnViewModel.openActiveAudioHymn()
                }
            }

            ZafmHymnsTheme(darkTheme = darkTheme) {
                AnimatedContent(
                    targetState = uiState.isLoading,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    label = "splash_to_home"
                ) { loading ->
                    if (loading) {
                        ZafmSplashScreen()
                    } else {
                        ZafmHymnsApp(
                            uiState = uiState,
                            viewModel = hymnViewModel,
                            ministryState = ministryState,
                            ministryViewModel = ministryViewModel,
                            updateState = updateState,
                            updateViewModel = updateViewModel
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(HymnPlaybackService.EXTRA_OPEN_AUDIO_HYMN, false)) {
            intent.removeExtra(HymnPlaybackService.EXTRA_OPEN_AUDIO_HYMN)
            pendingOpenAudioHymn.value = true
            hymnViewModel.openActiveAudioHymn()
        }
    }

    override fun onResume() {
        super.onResume()
        updateViewModel.refreshInstallPermissionState()
    }
}
