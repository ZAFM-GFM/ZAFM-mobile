package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MinistryRepository
import com.example.data.SupabaseConfig
import com.example.model.AppRemoteContent
import com.example.model.ChurchAnnouncement
import com.example.model.ChurchMinistry
import com.example.model.ChurchProgram
import com.example.model.SyncStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MinistryUiState(
    val isConfigured: Boolean = SupabaseConfig.isConfigured,
    val programs: List<ChurchProgram> = emptyList(),
    val announcements: List<ChurchAnnouncement> = emptyList(),
    val ministries: List<ChurchMinistry> = emptyList(),
    val appContent: AppRemoteContent? = null,
    val syncStatus: SyncStatus = if (SupabaseConfig.isConfigured) SyncStatus.OFFLINE else SyncStatus.UNCONFIGURED,
    val isRefreshing: Boolean = false,
    val isSubmittingFeedback: Boolean = false,
    val lastSyncedAtMs: Long? = null,
    val publicError: String? = null
) {
    val activeAnnouncements: List<ChurchAnnouncement>
        get() {
            val now = System.currentTimeMillis()
            return announcements.filter { it.isActiveAt(now) }
        }
}

class MinistryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MinistryRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(MinistryUiState())
    val uiState: StateFlow<MinistryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val cached = repository.loadCachedPublicSnapshot()
            _uiState.update {
                it.copy(
                    programs = cached.programs,
                    announcements = cached.announcements,
                    ministries = cached.ministries,
                    appContent = cached.appContent,
                    syncStatus = cached.syncStatus,
                    lastSyncedAtMs = cached.lastSyncedAtMs
                )
            }
            refreshPublic()
        }
    }

    fun refreshPublic() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, publicError = null) }
            val fresh = repository.refreshPublicData()
            _uiState.update {
                it.copy(
                    isConfigured = SupabaseConfig.isConfigured,
                    programs = fresh.programs,
                    announcements = fresh.announcements,
                    ministries = fresh.ministries,
                    appContent = fresh.appContent,
                    syncStatus = fresh.syncStatus,
                    lastSyncedAtMs = fresh.lastSyncedAtMs,
                    isRefreshing = false,
                    publicError = fresh.errorMessage
                )
            }
        }
    }

    fun submitFeedback(
        category: String,
        senderName: String,
        contactInfo: String,
        subject: String,
        message: String,
        rating: Int?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingFeedback = true) }
            repository.submitFeedback(
                category = category,
                senderName = senderName,
                contactInfo = contactInfo,
                subject = subject,
                message = message,
                rating = rating
            ).onSuccess {
                _uiState.update { it.copy(isSubmittingFeedback = false) }
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmittingFeedback = false) }
                onError(err.message ?: "Could not send your message. Please try again.")
            }
        }
    }
}
