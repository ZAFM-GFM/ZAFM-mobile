package com.example.programs

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ZafmDatabase
import com.example.data.programs.CalendarDayChip
import com.example.data.programs.ChurchProgram
import com.example.data.programs.ProgramDateHelper
import com.example.data.programs.ProgramStatus
import com.example.data.programs.ProgramSyncResult
import com.example.data.programs.ProgramsRepository
import com.example.data.programs.SupabaseProgramsDataSource
import com.example.media.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProgramsUiState(
    val isLoading: Boolean = true,
    val isSyncing: Boolean = false,
    val isOnline: Boolean = true,
    val isRemoteConfigured: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val allPrograms: List<ChurchProgram> = emptyList(),
    val filteredPrograms: List<ChurchProgram> = emptyList(),
    val calendarDays: List<CalendarDayChip> = emptyList(),
    val selectedStatus: ProgramStatus = ProgramStatus.UPCOMING,
    val selectedCategory: String = "All",
    val selectedDayKey: String? = null,
    val selectedProgram: ChurchProgram? = null,
    val nowEpochMs: Long = System.currentTimeMillis()
)

class ProgramsViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val database = ZafmDatabase.getInstance(appContext)
    private val remoteDataSource = SupabaseProgramsDataSource()
    private val repository = ProgramsRepository(
        programDao = database.programDao(),
        remoteDataSource = remoteDataSource
    )
    private val networkMonitor = NetworkMonitor(appContext)
    private val reminderScheduler = ProgramReminderScheduler(
        alarmBackend = AndroidAlarmBackend(appContext)
    )

    private val _isLoading = MutableStateFlow(true)
    private val _isSyncing = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _selectedStatus = MutableStateFlow(ProgramStatus.UPCOMING)
    private val _selectedCategory = MutableStateFlow("All")
    private val _selectedDayKey = MutableStateFlow<String?>(null)
    private val _selectedProgramId = MutableStateFlow<String?>(null)

    private val _filters = combine(
        _selectedStatus,
        _selectedCategory,
        _selectedDayKey,
        _selectedProgramId
    ) { status, category, dayKey, programId ->
        FilterBundle(status, category, dayKey, programId)
    }

    private val _syncMeta = combine(
        _isLoading,
        _isSyncing,
        networkMonitor.isOnline,
        _errorMessage,
        _statusMessage
    ) { loading, syncing, online, error, msg ->
        SyncMeta(loading, syncing, online, error, msg)
    }

    val uiState: StateFlow<ProgramsUiState> = combine(
        repository.observePrograms(),
        _filters,
        _syncMeta
    ) { all, filters, meta ->
        val now = System.currentTimeMillis()
        val filtered = ProgramDateHelper.filterPrograms(
            programs = all,
            status = filters.status,
            category = filters.category,
            selectedDayKey = filters.dayKey,
            nowEpochMs = now
        )
        val calendarDays = ProgramDateHelper.buildCalendarStrip(all, now)
        val activeProgram = filters.selectedProgramId?.let { id ->
            all.firstOrNull { it.id == id }
        }
        ProgramsUiState(
            isLoading = meta.isLoading,
            isSyncing = meta.isSyncing,
            isOnline = meta.isOnline,
            isRemoteConfigured = repository.isRemoteConfigured,
            errorMessage = meta.errorMessage,
            statusMessage = meta.statusMessage,
            allPrograms = all,
            filteredPrograms = filtered,
            calendarDays = calendarDays,
            selectedStatus = filters.status,
            selectedCategory = filters.category,
            selectedDayKey = filters.dayKey,
            selectedProgram = activeProgram,
            nowEpochMs = now
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProgramsUiState(isRemoteConfigured = repository.isRemoteConfigured)
    )

    init {
        refreshPrograms(initial = true)
    }

    fun refreshPrograms(initial: Boolean = false) {
        viewModelScope.launch {
            if (initial) _isLoading.value = true else _isSyncing.value = true
            _errorMessage.value = null
            when (val result = repository.syncWithBackend(networkMonitor.isOnline.value)) {
                is ProgramSyncResult.Success -> {
                    if (!initial) {
                        _statusMessage.value = "Updated ${result.programs.size} published program(s)."
                    }
                }
                ProgramSyncResult.NotConfigured -> {
                    // Honest empty/cached state without error noise when backend keys aren't set yet
                    _errorMessage.value = null
                }
                ProgramSyncResult.Offline -> {
                    if (!initial) {
                        _statusMessage.value = "Offline — showing cached church programs."
                    }
                }
                is ProgramSyncResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
            _isLoading.value = false
            _isSyncing.value = false
        }
    }

    fun selectStatus(status: ProgramStatus) {
        _selectedStatus.value = status
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun selectDayKey(dayKey: String?) {
        _selectedDayKey.value = if (_selectedDayKey.value == dayKey) null else dayKey
    }

    fun clearFilters() {
        _selectedCategory.value = "All"
        _selectedDayKey.value = null
    }

    fun openProgramDetails(programId: String) {
        _selectedProgramId.value = programId
    }

    fun dismissProgramDetails() {
        _selectedProgramId.value = null
    }

    fun toggleReminder(program: ChurchProgram, leadMinutes: Int = program.reminderLeadMinutes) {
        viewModelScope.launch {
            if (program.reminderEnabled && leadMinutes == program.reminderLeadMinutes) {
                reminderScheduler.cancelReminder(program.id)
                repository.setReminder(program.id, enabled = false, leadMinutes = leadMinutes)
                _statusMessage.value = "Reminder cancelled for \"${program.title}\"."
            } else {
                when (reminderScheduler.scheduleReminder(program, leadMinutes)) {
                    is ReminderScheduleResult.Scheduled -> {
                        repository.setReminder(program.id, enabled = true, leadMinutes = leadMinutes)
                        _statusMessage.value = "Reminder set for \"${program.title}\"."
                    }
                    ReminderScheduleResult.PastTriggerTime -> {
                        _statusMessage.value = "This reminder time has already passed."
                    }
                    ReminderScheduleResult.Cancelled -> Unit
                    is ReminderScheduleResult.Error -> {
                        _statusMessage.value = "Could not schedule notification reminder."
                    }
                }
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    override fun onCleared() {
        networkMonitor.unregister()
        super.onCleared()
    }

    private data class FilterBundle(
        val status: ProgramStatus,
        val category: String,
        val dayKey: String?,
        val selectedProgramId: String?
    )

    private data class SyncMeta(
        val isLoading: Boolean,
        val isSyncing: Boolean,
        val isOnline: Boolean,
        val errorMessage: String?,
        val statusMessage: String?
    )
}
