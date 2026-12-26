package com.zafm.admin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zafm.admin.BuildConfig
import com.zafm.admin.data.AdminApkDownloadResult
import com.zafm.admin.data.AdminAppUpdater
import com.zafm.admin.data.AdminDownloadProgress
import com.zafm.admin.data.AdminReleaseInfo
import com.zafm.admin.data.AdminUpdateCheckOutcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

sealed interface AdminUpdateStatus {
    data object Idle : AdminUpdateStatus
    data object NotConfigured : AdminUpdateStatus
    data object Checking : AdminUpdateStatus
    data class UpToDate(val version: String) : AdminUpdateStatus
    data class Available(val release: AdminReleaseInfo) : AdminUpdateStatus
    data class Downloading(val release: AdminReleaseInfo, val progress: AdminDownloadProgress) : AdminUpdateStatus
    data class Verifying(val release: AdminReleaseInfo) : AdminUpdateStatus
    data class ReadyToInstall(
        val release: AdminReleaseInfo,
        val apkFile: File,
        val checksumVerified: Boolean,
        val needsInstallPermission: Boolean
    ) : AdminUpdateStatus
    data class Error(val message: String, val release: AdminReleaseInfo? = null) : AdminUpdateStatus
}

data class AdminUpdateUiState(
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val isConfigured: Boolean = AdminAppUpdater.isConfigured,
    val status: AdminUpdateStatus = if (AdminAppUpdater.isConfigured) AdminUpdateStatus.Idle else AdminUpdateStatus.NotConfigured,
    val showPromptDialog: Boolean = false,
    val dismissedVersion: String? = null
) {
    val availableRelease: AdminReleaseInfo?
        get() = when (val s = status) {
            is AdminUpdateStatus.Available -> s.release
            is AdminUpdateStatus.Downloading -> s.release
            is AdminUpdateStatus.Verifying -> s.release
            is AdminUpdateStatus.ReadyToInstall -> s.release
            is AdminUpdateStatus.Error -> s.release
            else -> null
        }

    val hasUpdateBadge: Boolean
        get() = availableRelease != null
}

class AdminUpdateViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AdminUpdateUiState())
    val uiState: StateFlow<AdminUpdateUiState> = _uiState.asStateFlow()

    private var didAutoCheck = false
    private var downloadJob: Job? = null

    fun autoCheckOnLaunch() {
        if (didAutoCheck) return
        didAutoCheck = true
        if (!AdminAppUpdater.isConfigured) return
        checkForUpdates(userInitiated = false)
    }

    fun checkForUpdates(userInitiated: Boolean = true) {
        if (_uiState.value.status is AdminUpdateStatus.Checking ||
            _uiState.value.status is AdminUpdateStatus.Downloading ||
            _uiState.value.status is AdminUpdateStatus.Verifying
        ) {
            return
        }

        if (!AdminAppUpdater.isConfigured) {
            _uiState.update {
                it.copy(
                    isConfigured = false,
                    status = AdminUpdateStatus.NotConfigured,
                    showPromptDialog = userInitiated
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(status = AdminUpdateStatus.Checking) }
            when (val result = AdminAppUpdater.checkForUpdates()) {
                AdminUpdateCheckOutcome.NotConfigured -> {
                    _uiState.update {
                        it.copy(
                            isConfigured = false,
                            status = AdminUpdateStatus.NotConfigured,
                            showPromptDialog = false
                        )
                    }
                }
                is AdminUpdateCheckOutcome.UpToDate -> {
                    _uiState.update {
                        it.copy(
                            status = AdminUpdateStatus.UpToDate(result.currentVersion),
                            showPromptDialog = false
                        )
                    }
                }
                is AdminUpdateCheckOutcome.Available -> {
                    val alreadyDismissed = !userInitiated && _uiState.value.dismissedVersion == result.release.version
                    _uiState.update {
                        it.copy(
                            status = AdminUpdateStatus.Available(result.release),
                            showPromptDialog = !alreadyDismissed
                        )
                    }
                }
                is AdminUpdateCheckOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            status = if (userInitiated) AdminUpdateStatus.Error(result.message) else AdminUpdateStatus.Idle,
                            showPromptDialog = false
                        )
                    }
                }
            }
        }
    }

    fun openPromptDialog() {
        if (_uiState.value.availableRelease != null || _uiState.value.status is AdminUpdateStatus.NotConfigured) {
            _uiState.update { it.copy(showPromptDialog = true) }
        }
    }

    fun dismissPromptDialog() {
        val version = _uiState.value.availableRelease?.version
        _uiState.update {
            it.copy(
                showPromptDialog = false,
                dismissedVersion = if (version != null && it.status is AdminUpdateStatus.Available) {
                    version
                } else {
                    it.dismissedVersion
                }
            )
        }
    }

    fun downloadUpdate(release: AdminReleaseInfo) {
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    status = AdminUpdateStatus.Downloading(
                        release = release,
                        progress = AdminDownloadProgress(0L, release.apkSizeBytes)
                    ),
                    showPromptDialog = true
                )
            }

            val result = AdminAppUpdater.downloadAndVerifyApk(
                context = getApplication(),
                release = release,
                onProgress = { progress ->
                    _uiState.update { state ->
                        if (state.status is AdminUpdateStatus.Downloading) {
                            state.copy(status = AdminUpdateStatus.Downloading(release, progress))
                        } else {
                            state
                        }
                    }
                },
                onVerifying = {
                    _uiState.update {
                        it.copy(status = AdminUpdateStatus.Verifying(release))
                    }
                }
            )

            when (result) {
                is AdminApkDownloadResult.Ready -> {
                    val canInstall = AdminAppUpdater.canRequestPackageInstalls(getApplication())
                    _uiState.update {
                        it.copy(
                            status = AdminUpdateStatus.ReadyToInstall(
                                release = release,
                                apkFile = result.apkFile,
                                checksumVerified = result.checksumVerified,
                                needsInstallPermission = !canInstall
                            ),
                            showPromptDialog = true
                        )
                    }
                    if (canInstall) {
                        AdminAppUpdater.launchApkInstaller(getApplication(), result.apkFile)
                    }
                }
                is AdminApkDownloadResult.Error -> {
                    _uiState.update {
                        it.copy(
                            status = AdminUpdateStatus.Error(result.message, release),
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
                status = if (release != null) AdminUpdateStatus.Available(release) else AdminUpdateStatus.Idle
            )
        }
    }

    fun installOrRequestPermission() {
        val ready = _uiState.value.status as? AdminUpdateStatus.ReadyToInstall ?: return
        val context = getApplication<Application>()
        if (AdminAppUpdater.canRequestPackageInstalls(context)) {
            _uiState.update { it.copy(status = ready.copy(needsInstallPermission = false)) }
            val launched = AdminAppUpdater.launchApkInstaller(context, ready.apkFile)
            if (!launched) {
                _uiState.update {
                    it.copy(
                        status = AdminUpdateStatus.Error(
                            "Could not open the Android installer. You can retry or download from GitHub.",
                            ready.release
                        )
                    )
                }
            }
        } else {
            _uiState.update { it.copy(status = ready.copy(needsInstallPermission = true)) }
            AdminAppUpdater.openUnknownSourcesSettings(context)
        }
    }

    fun refreshInstallPermissionState() {
        val ready = _uiState.value.status as? AdminUpdateStatus.ReadyToInstall ?: return
        val canInstall = AdminAppUpdater.canRequestPackageInstalls(getApplication())
        if (ready.needsInstallPermission && canInstall) {
            _uiState.update { it.copy(status = ready.copy(needsInstallPermission = false)) }
        }
    }

    fun openReleaseInBrowser(release: AdminReleaseInfo) {
        AdminAppUpdater.openReleasePage(getApplication(), release.htmlUrl)
    }
}
