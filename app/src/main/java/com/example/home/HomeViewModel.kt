package com.example.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel owning Home dashboard UI state (Loading / Error / Success),
 * refresh/retry recovery, and live synchronization with the hymn catalog snapshot.
 */
class HomeViewModel(
    private val contentSource: HomeContentSource = DefaultHomeContentSource(),
    loadOnInit: Boolean = true
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var latestSnapshot: HomeHymnSnapshot = HomeHymnSnapshot()

    init {
        if (loadOnInit) {
            loadDashboard()
        }
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            runCatching {
                val verse = contentSource.loadDailyVerse()
                val program = contentSource.loadTodayProgram()
                val devotional = contentSource.loadDailyDevotional()
                val notices = contentSource.loadNotices()
                HomeDashboardData(
                    greeting = contentSource.greetingForCurrentTime(),
                    featuredTitle = "Lift Your Voice in Worship",
                    featuredSubtitle = "Sing offline Shona hymns and listen to recorded tracks anytime.",
                    dailyVerse = verse,
                    todayProgram = program,
                    devotional = devotional,
                    notices = notices,
                    hymnSnapshot = latestSnapshot
                )
            }.onSuccess { data ->
                _uiState.value = HomeUiState.Success(data)
            }.onFailure { err ->
                _uiState.value = HomeUiState.Error(
                    err.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Unable to load your worship dashboard right now."
                )
            }
        }
    }

    fun retry() {
        loadDashboard()
    }

    fun updateHymnSnapshot(snapshot: HomeHymnSnapshot) {
        if (latestSnapshot == snapshot) return
        latestSnapshot = snapshot
        _uiState.update { current ->
            if (current is HomeUiState.Success) {
                current.copy(data = current.data.copy(hymnSnapshot = snapshot))
            } else {
                current
            }
        }
    }

    class Factory(
        private val contentSource: HomeContentSource = DefaultHomeContentSource()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return HomeViewModel(contentSource = contentSource) as T
        }
    }
}
