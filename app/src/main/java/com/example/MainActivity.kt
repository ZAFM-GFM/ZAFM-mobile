package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.adminpreview.theme.ZafmAdminTheme
import com.example.adminpreview.ui.AdminAppScreen
import com.example.adminpreview.ui.AdminViewModel

// TEMPORARY ADMIN PREVIEW: Swap back to ZafmHymnsApp and delete com/example/adminpreview/ before publishing :app.
class MainActivity : ComponentActivity() {
    private val adminViewModel: AdminViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            val state by adminViewModel.uiState.collectAsStateWithLifecycle()
            ZafmAdminTheme {
                AdminAppScreen(
                    state = state,
                    onSignIn = adminViewModel::signIn,
                    onSignUp = adminViewModel::signUp,
                    onRefreshRole = adminViewModel::refreshRoleStatus,
                    onSignOut = adminViewModel::signOut,
                    onRefreshAdminData = adminViewModel::refreshAdminData,
                    onTestConnection = adminViewModel::testConnection,
                    onSaveProgram = adminViewModel::saveProgram,
                    onDeleteProgram = adminViewModel::deleteProgram,
                    onSaveAnnouncement = adminViewModel::saveAnnouncement,
                    onDeleteAnnouncement = adminViewModel::deleteAnnouncement,
                    onSaveMinistry = adminViewModel::saveMinistry,
                    onDeleteMinistry = adminViewModel::deleteMinistry,
                    onSaveAppContent = adminViewModel::saveAppContent,
                    onUpdateFeedback = adminViewModel::updateFeedback,
                    onDeleteFeedback = adminViewModel::deleteFeedback,
                    onUploadBanner = adminViewModel::uploadProgramBanner,
                    onClearMessages = adminViewModel::clearMessages
                )
            }
        }
    }
}
