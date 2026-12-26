package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ThemeMode
import com.example.ui.HymnViewModel
import com.example.ui.MinistryViewModel
import com.example.ui.ZafmHymnsApp
import com.example.ui.navigation.rememberReduceMotion
import com.example.ui.screens.ZafmSplashScreen
import com.example.ui.theme.ZafmHymnsTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val hymnViewModel: HymnViewModel = viewModel()
            val ministryViewModel: MinistryViewModel = viewModel()
            val uiState by hymnViewModel.uiState.collectAsStateWithLifecycle()
            val ministryState by ministryViewModel.uiState.collectAsStateWithLifecycle()
            val reduceMotion = rememberReduceMotion()
            var showSplash by remember { mutableStateOf(true) }

            LaunchedEffect(reduceMotion) {
                delay(if (reduceMotion) 350L else 1150L)
                showSplash = false
            }

            val useDarkTheme = when (uiState.preferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            val isReaderOpen = uiState.activeReaderHymnId != null
            LaunchedEffect(useDarkTheme, showSplash, isReaderOpen) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDarkTheme || showSplash || isReaderOpen) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDarkTheme || showSplash) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            ZafmHymnsTheme(darkTheme = useDarkTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ZafmHymnsApp(
                        uiState = uiState,
                        viewModel = hymnViewModel,
                        ministryState = ministryState,
                        ministryViewModel = ministryViewModel
                    )
                    AnimatedVisibility(
                        visible = showSplash,
                        exit = fadeOut(animationSpec = tween(if (reduceMotion) 0 else 420))
                    ) {
                        ZafmSplashScreen()
                    }
                }
            }
        }
    }
}
