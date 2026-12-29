package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zafm.worship.BuildConfig
import com.example.data.ApkDownloadResult
import com.example.data.AppReleaseInfo
import com.example.data.AppUpdater
import com.example.data.DownloadProgress
import com.example.data.UpdateCheckOutcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

sealed interface AppUpdateStatus {
    data object Idle : AppUpdateStatus
    data object NotConfigured : AppUpdateStatus
    data object Checking : AppUpdateStatus
    data class UpToDate(val version: String) : AppUpdateStatus
    data class Available(val release: AppReleaseInfo) : AppUpdateStatus
    data class Downloading(val release: AppReleaseInfo, val progress: DownloadProgress) : AppUpdateStatus
    data class Verifying(val release: AppReleaseInfo) : AppUpdateStatus
    data class ReadyToInstall(
        val release: AppReleaseInfo,
        val apkFile: File,
        val checksumVerified: Boolean,
        val needsInstallPermission: Boolean
    ) : AppUpdateStatus
    data class Error(val message: String, val release: AppReleaseInfo? = null) : AppUpdateStatus
}

data class AppUpdateUiState(
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val isConfigured: Boolean = AppUpdater.isConfigured,
    val status: AppUpdateStatus = if (AppUpdater.isConfigured) AppUpdateStatus.Idle else AppUpdateStatus.NotConfigured,
    val showPromptDialog: Boolean = false,
    val dismissedVersion: String? = null
) {
    val availableRelease: AppReleaseInfo?
        get() = when (val s = status) {
            is AppUpdateStatus.Available -> s.release
            is AppUpdateStatus.Downloading -> s.release
            is AppUpdateStatus.Verifying -> s.release
            is AppUpdateStatus.ReadyToInstall -> s.release
            is AppUpdateStatus.Error -> s.release
            else -> null
        }

    val hasUpdateBadge: Boolean
        get() = availableRelease != null
}

class AppUpdateViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AppUpdateUiState())
    val uiState: StateFlow<AppUpdateUiState> = _uiState.asStateFlow()

    private var didAutoCheck = false
    private var downloadJob: Job? = null

    fun autoCheckOnLaunch() {
        if (didAutoCheck) return
        didAutoCheck = true
        if (!AppUpdater.isConfigured) return
        checkForUpdates(userInitiated = false)
    }

    fun checkForUpdates(userInitiated: Boolean = true) {
        if (_uiState.value.status is AppUpdateStatus.Checking ||
            _uiState.value.status is AppUpdateStatus.Downloading ||
            _uiState.value.status is AppUpdateStatus.Verifying
        ) {
            return
        }

        if (!AppUpdater.isConfigured) {
            _uiState.update {
                it.copy(
                    isConfigured = false,
                    status = AppUpdateStatus.NotConfigured,
                    showPromptDialog = userInitiated
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(status = AppUpdateStatus.Checking) }
            when (val result = AppUpdater.checkForUpdates()) {
                UpdateCheckOutcome.NotConfigured -> {
                    _uiState.update {
                        it.copy(
                            isConfigured = false,
                            status = AppUpdateStatus.NotConfigured,
                            showPromptDialog = false
                        )
                    }
                }
                is UpdateCheckOutcome.UpToDate -> {
                    _uiState.update {
                        it.copy(
                            status = AppUpdateStatus.UpToDate(result.currentVersion),
                            showPromptDialog = false
                        )
                    }
                }
                is UpdateCheckOutcome.Available -> {
                    val alreadyDismissed = !userInitiated && _uiState.value.dismissedVersion == result.release.version
                    _uiState.update {
                        it.copy(
                            status = AppUpdateStatus.Available(result.release),
                            showPromptDialog = !alreadyDismissed
                        )
                    }
                }
                is UpdateCheckOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            status = if (userInitiated) AppUpdateStatus.Error(result.message) else AppUpdateStatus.Idle,
                            showPromptDialog = false
                        )
                    }
                }
            }
        }
    }

    fun openPromptDialog() {
        if (_uiState.value.availableRelease != null || _uiState.value.status is AppUpdateStatus.NotConfigured) {
            _uiState.update { it.copy(showPromptDialog = true) }
        }
    }

    fun dismissPromptDialog() {
        val version = _uiState.value.availableRelease?.version
        _uiState.update {
            it.copy(
                showPromptDialog = false,
                dismissedVersion = if (version != null && it.status is AppUpdateStatus.Available) {
                    version
                } else {
                    it.dismissedVersion
                }
            )
        }
    }

    fun downloadUpdate(release: AppReleaseInfo) {
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    status = AppUpdateStatus.Downloading(
                        release = release,
                        progress = DownloadProgress(0L, release.apkSizeBytes)
                    ),
                    showPromptDialog = true
                )
            }

            val result = AppUpdater.downloadAndVerifyApk(
                context = getApplication(),
                release = release,
                onProgress = { progress ->
                    _uiState.update { state ->
                        if (state.status is AppUpdateStatus.Downloading) {
                            state.copy(status = AppUpdateStatus.Downloading(release, progress))
                        } else {
                            state
                        }
                    }
                },
                onVerifying = {
                    _uiState.update {
                        it.copy(status = AppUpdateStatus.Verifying(release))
                    }
                }
            )

            when (result) {
                is ApkDownloadResult.Ready -> {
                    val canInstall = AppUpdater.canRequestPackageInstalls(getApplication())
                    _uiState.update {
                        it.copy(
                            status = AppUpdateStatus.ReadyToInstall(
                                release = release,
                                apkFile = result.apkFile,
                                checksumVerified = result.checksumVerified,
                                needsInstallPermission = !canInstall
                            ),
                            showPromptDialog = true
                        )
                    }
                    if (canInstall) {
                        AppUpdater.launchApkInstaller(getApplication(), result.apkFile)
                    }
                }
                is ApkDownloadResult.Error -> {
                    _uiState.update {
                        it.copy(
                            status = AppUpdateStatus.Error(result.message, release),
                            showPromptDialog = true
                        )
                    }
                }
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        val release = _uiState.value.availableRelease
        _uiState.update {
            it.copy(
                status = if (release != null) AppUpdateStatus.Available(release) else AppUpdateStatus.Idle
            )
        }
    }

    fun installOrRequestPermission() {
        val ready = _uiState.value.status as? AppUpdateStatus.ReadyToInstall ?: return
        val context = getApplication<Application>()
        if (AppUpdater.canRequestPackageInstalls(context)) {
            _uiState.update { it.copy(status = ready.copy(needsInstallPermission = false)) }
            val launched = AppUpdater.launchApkInstaller(context, ready.apkFile)
            if (!launched) {
                _uiState.update {
                    it.copy(
                        status = AppUpdateStatus.Error(
                            "Could not open the Android installer. You can retry or download from GitHub.",
                            ready.release
                        )
                    )
                }
            }
        } else {
            _uiState.update { it.copy(status = ready.copy(needsInstallPermission = true)) }
            AppUpdater.openUnknownSourcesSettings(context)
        }
    }

    fun refreshInstallPermissionState() {
        val ready = _uiState.value.status as? AppUpdateStatus.ReadyToInstall ?: return
        val canInstall = AppUpdater.canRequestPackageInstalls(getApplication())
        if (ready.needsInstallPermission && canInstall) {
            _uiState.update { it.copy(status = ready.copy(needsInstallPermission = false)) }
        }
    }

    fun openReleaseInBrowser(release: AppReleaseInfo) {
        AppUpdater.openReleasePage(getApplication(), release.htmlUrl)
    }
}
