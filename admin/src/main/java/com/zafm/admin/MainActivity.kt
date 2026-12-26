package com.zafm.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zafm.admin.theme.ZafmAdminTheme
import com.zafm.admin.ui.AdminAppScreen
import com.zafm.admin.ui.AdminUpdateViewModel
import com.zafm.admin.ui.AdminViewModel

class MainActivity : ComponentActivity() {
    private val adminViewModel: AdminViewModel by viewModels()
    private val updateViewModel: AdminUpdateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by adminViewModel.uiState.collectAsStateWithLifecycle()
            val updateState by updateViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                updateViewModel.autoCheckOnLaunch()
            }

            ZafmAdminTheme {
                AdminAppScreen(
                    state = state,
                    updateState = updateState,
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
                    onCheckForUpdates = { updateViewModel.checkForUpdates(userInitiated = true) },
                    onOpenUpdateDialog = updateViewModel::openPromptDialog,
                    onDownloadUpdate = updateViewModel::downloadUpdate,
                    onCancelUpdateDownload = updateViewModel::cancelDownload,
                    onInstallUpdate = updateViewModel::installOrRequestPermission,
                    onOpenUpdateInBrowser = updateViewModel::openReleaseInBrowser,
                    onDismissUpdateDialog = updateViewModel::dismissPromptDialog,
                    onClearMessages = adminViewModel::clearMessages
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateViewModel.refreshInstallPermissionState()
    }
}
