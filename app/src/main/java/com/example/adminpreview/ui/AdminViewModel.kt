// TEMPORARY ADMIN PREVIEW COPY of :admin — delete app/src/main/java/com/example/adminpreview/ when switching preview back to ZAFM Worship.
package com.example.adminpreview.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminpreview.data.AdminSupabaseException
import com.example.adminpreview.data.SecureSessionStore
import com.example.adminpreview.data.SignUpOutcome
import com.example.adminpreview.data.SupabaseAdminClient
import com.example.adminpreview.model.AdminProfile
import com.example.adminpreview.model.AppRemoteContent
import com.example.adminpreview.model.ChurchAnnouncement
import com.example.adminpreview.model.ChurchMinistry
import com.example.adminpreview.model.ChurchProgram
import com.example.adminpreview.model.SupabaseSession
import com.example.data.SupabaseConfig
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val isConfigured: Boolean = SupabaseConfig.isConfigured,
    val session: SupabaseSession? = null,
    val profile: AdminProfile? = null,
    val isRestoringSession: Boolean = false,
    val isAuthLoading: Boolean = false,
    val isBusy: Boolean = false,
    val programs: List<ChurchProgram> = emptyList(),
    val announcements: List<ChurchAnnouncement> = emptyList(),
    val ministries: List<ChurchMinistry> = emptyList(),
    val appContent: AppRemoteContent? = null,
    val lastSyncedAtMs: Long? = null,
    val connectionStatus: String? = null,
    val errorMessage: String? = null,
    val noticeMessage: String? = null
) {
    val isSignedIn: Boolean get() = session != null
    val isVerifiedAdmin: Boolean get() = session != null && profile?.isAdmin == true
}

class AdminViewModel(application: Application) : AndroidViewModel(application) {
    private val client = SupabaseAdminClient()
    private val sessionStore = SecureSessionStore(application.applicationContext)

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        if (SupabaseConfig.isConfigured) {
            restoreSession()
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRestoringSession = true, isAuthLoading = true) }
            val stored = sessionStore.load()
            if (stored == null) {
                _uiState.update { it.copy(isRestoringSession = false, isAuthLoading = false) }
                return@launch
            }
            val validSession = ensureFreshSession(stored)
            if (validSession == null) {
                sessionStore.clear()
                _uiState.update {
                    it.copy(
                        isRestoringSession = false,
                        isAuthLoading = false,
                        session = null,
                        profile = null
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(session = validSession) }
            loadProfileAndData(validSession, clearRestoring = true)
        }
    }

    fun signIn(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Enter both email and password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, errorMessage = null, noticeMessage = null) }
            runCatching { client.signIn(cleanEmail, password) }
                .onSuccess { session ->
                    sessionStore.save(session)
                    _uiState.update { it.copy(session = session) }
                    loadProfileAndData(session, clearRestoring = false)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            errorMessage = err.message ?: "Sign in failed."
                        )
                    }
                }
        }
    }

    fun signUp(fullName: String, email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.length < 6) {
            _uiState.update {
                it.copy(errorMessage = "Enter a valid email and a password of at least 6 characters.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, errorMessage = null, noticeMessage = null) }
            runCatching { client.signUp(cleanEmail, password, fullName.trim()) }
                .onSuccess { outcome ->
                    when (outcome) {
                        is SignUpOutcome.Authenticated -> {
                            sessionStore.save(outcome.session)
                            _uiState.update {
                                it.copy(
                                    session = outcome.session,
                                    noticeMessage = "Account created. Promote your email to admin in Supabase SQL Editor."
                                )
                            }
                            loadProfileAndData(outcome.session, clearRestoring = false)
                        }
                        is SignUpOutcome.ConfirmationRequired -> {
                            _uiState.update {
                                it.copy(
                                    isAuthLoading = false,
                                    noticeMessage = "Confirmation email sent to ${outcome.email}. Verify it, then sign in."
                                )
                            }
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isAuthLoading = false,
                            errorMessage = err.message ?: "Could not create account."
                        )
                    }
                }
        }
    }

    fun refreshRoleStatus() {
        val current = _uiState.value.session ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, errorMessage = null, noticeMessage = null) }
            val fresh = ensureFreshSession(current)
            if (fresh == null) {
                forceSignOut("Session expired. Please sign in again.")
                return@launch
            }
            loadProfileAndData(fresh, clearRestoring = false)
        }
    }

    fun signOut() {
        val token = _uiState.value.session?.accessToken.orEmpty()
        viewModelScope.launch {
            client.signOut(token)
            sessionStore.clear()
            _uiState.update {
                AdminUiState(
                    isConfigured = SupabaseConfig.isConfigured,
                    noticeMessage = "Signed out."
                )
            }
        }
    }

    fun testConnection() {
        viewModelScope.launch {
            _uiState.update { it.copy(connectionStatus = "Testing connection...") }
            runCatching { client.testConnection() }
                .onSuccess {
                    _uiState.update {
                        it.copy(connectionStatus = "Connected to ${SupabaseConfig.projectHost}")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            connectionStatus = "Failed: ${err.message ?: "Check Supabase URL/key and schema."}"
                        )
                    }
                }
        }
    }

    fun refreshAdminData() {
        val current = _uiState.value.session ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            val fresh = ensureFreshSession(current)
            if (fresh == null) {
                forceSignOut("Session expired. Please sign in again.")
                return@launch
            }
            runCatching { fetchAllSnapshot(fresh.accessToken) }
                .onSuccess { snap ->
                    _uiState.update {
                        it.copy(
                            session = fresh,
                            programs = snap.programs,
                            announcements = snap.announcements,
                            ministries = snap.ministries,
                            appContent = snap.appContent,
                            lastSyncedAtMs = System.currentTimeMillis(),
                            isBusy = false
                        )
                    }
                }
                .onFailure { err -> handleWriteOrReadError(err) }
        }
    }

    fun saveProgram(program: ChurchProgram, onSuccess: () -> Unit) {
        val isNew = program.id.isBlank()
        runAuthedAction(
            successMessage = if (isNew) "Program created." else "Program updated.",
            onSuccess = onSuccess
        ) { session ->
            val saved = client.saveProgram(program, session.accessToken)
            _uiState.update { st ->
                val list = if (isNew) {
                    listOf(saved) + st.programs
                } else {
                    st.programs.map { if (it.id == saved.id) saved else it }
                }.sortedByDescending { it.startAtMs }
                st.copy(programs = list, lastSyncedAtMs = System.currentTimeMillis())
            }
        }
    }

    fun deleteProgram(id: String) {
        runAuthedAction(successMessage = "Program deleted.") { session ->
            client.deleteProgram(id, session.accessToken)
            _uiState.update { st ->
                st.copy(
                    programs = st.programs.filterNot { it.id == id },
                    lastSyncedAtMs = System.currentTimeMillis()
                )
            }
        }
    }

    fun saveAnnouncement(announcement: ChurchAnnouncement, onSuccess: () -> Unit) {
        val isNew = announcement.id.isBlank()
        runAuthedAction(
            successMessage = if (isNew) "Announcement posted." else "Announcement updated.",
            onSuccess = onSuccess
        ) { session ->
            val saved = client.saveAnnouncement(announcement, session.accessToken)
            _uiState.update { st ->
                val list = if (isNew) {
                    listOf(saved) + st.announcements
                } else {
                    st.announcements.map { if (it.id == saved.id) saved else it }
                }
                st.copy(announcements = list, lastSyncedAtMs = System.currentTimeMillis())
            }
        }
    }

    fun deleteAnnouncement(id: String) {
        runAuthedAction(successMessage = "Announcement deleted.") { session ->
            client.deleteAnnouncement(id, session.accessToken)
            _uiState.update { st ->
                st.copy(
                    announcements = st.announcements.filterNot { it.id == id },
                    lastSyncedAtMs = System.currentTimeMillis()
                )
            }
        }
    }

    fun saveMinistry(ministry: ChurchMinistry, onSuccess: () -> Unit) {
        val isNew = ministry.id.isBlank()
        runAuthedAction(
            successMessage = if (isNew) "Ministry added." else "Ministry updated.",
            onSuccess = onSuccess
        ) { session ->
            val saved = client.saveMinistry(ministry, session.accessToken)
            _uiState.update { st ->
                val list = if (isNew) {
                    st.ministries + saved
                } else {
                    st.ministries.map { if (it.id == saved.id) saved else it }
                }.sortedWith(compareBy<ChurchMinistry> { it.sortOrder }.thenBy { it.name })
                st.copy(ministries = list, lastSyncedAtMs = System.currentTimeMillis())
            }
        }
    }

    fun deleteMinistry(id: String) {
        runAuthedAction(successMessage = "Ministry deleted.") { session ->
            client.deleteMinistry(id, session.accessToken)
            _uiState.update { st ->
                st.copy(
                    ministries = st.ministries.filterNot { it.id == id },
                    lastSyncedAtMs = System.currentTimeMillis()
                )
            }
        }
    }

    fun saveAppContent(content: AppRemoteContent) {
        runAuthedAction(successMessage = "Daily Word published to Worship app.") { session ->
            val saved = client.upsertAppContent(content, session.userId, session.accessToken)
            _uiState.update {
                it.copy(appContent = saved, lastSyncedAtMs = System.currentTimeMillis())
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, noticeMessage = null) }
    }

    private fun runAuthedAction(
        successMessage: String,
        onSuccess: (() -> Unit)? = null,
        block: suspend (SupabaseSession) -> Unit
    ) {
        val current = _uiState.value.session ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null, noticeMessage = null) }
            val fresh = ensureFreshSession(current)
            if (fresh == null) {
                forceSignOut("Session expired. Please sign in again.")
                return@launch
            }
            _uiState.update { it.copy(session = fresh) }
            runCatching { block(fresh) }
                .onSuccess {
                    _uiState.update { it.copy(isBusy = false, noticeMessage = successMessage) }
                    onSuccess?.invoke()
                }
                .onFailure { err -> handleWriteOrReadError(err) }
        }
    }

    private suspend fun loadProfileAndData(session: SupabaseSession, clearRestoring: Boolean) {
        runCatching {
            val profile = client.fetchProfile(session.userId, session.accessToken)
                ?: AdminProfile(session.userId, session.email, "", "member")
            if (profile.isAdmin) {
                val snap = fetchAllSnapshot(session.accessToken)
                profile to snap
            } else {
                profile to null
            }
        }.onSuccess { (profile, snap) ->
            _uiState.update {
                it.copy(
                    session = session,
                    profile = profile,
                    isRestoringSession = if (clearRestoring) false else it.isRestoringSession,
                    isAuthLoading = false,
                    isBusy = false,
                    programs = snap?.programs ?: it.programs,
                    announcements = snap?.announcements ?: it.announcements,
                    ministries = snap?.ministries ?: it.ministries,
                    appContent = snap?.appContent ?: it.appContent,
                    lastSyncedAtMs = if (snap != null) System.currentTimeMillis() else it.lastSyncedAtMs
                )
            }
        }.onFailure { err ->
            if (err is AdminSupabaseException && err.statusCode == 401) {
                forceSignOut("Session expired. Please sign in again.")
            } else {
                _uiState.update {
                    it.copy(
                        isRestoringSession = if (clearRestoring) false else it.isRestoringSession,
                        isAuthLoading = false,
                        isBusy = false,
                        errorMessage = err.message ?: "Failed to verify administrator profile."
                    )
                }
            }
        }
    }

    private suspend fun fetchAllSnapshot(accessToken: String): AdminSnapshot = coroutineScope {
        val programsDef = async { client.fetchAllPrograms(accessToken) }
        val noticesDef = async { client.fetchAllAnnouncements(accessToken) }
        val ministriesDef = async { client.fetchAllMinistries(accessToken) }
        val contentDef = async { runCatching { client.fetchAppContent() }.getOrNull() }
        AdminSnapshot(
            programs = programsDef.await(),
            announcements = noticesDef.await(),
            ministries = ministriesDef.await(),
            appContent = contentDef.await()
        )
    }

    private suspend fun ensureFreshSession(session: SupabaseSession): SupabaseSession? {
        if (!session.isExpired()) return session
        if (session.refreshToken.isBlank()) return null
        return runCatching {
            val refreshed = client.refreshSession(session.refreshToken)
            sessionStore.save(refreshed)
            refreshed
        }.getOrNull()
    }

    private suspend fun forceSignOut(message: String) {
        sessionStore.clear()
        _uiState.update {
            AdminUiState(
                isConfigured = SupabaseConfig.isConfigured,
                errorMessage = message
            )
        }
    }

    private fun handleWriteOrReadError(err: Throwable) {
        if (err is AdminSupabaseException && err.statusCode == 401) {
            viewModelScope.launch { forceSignOut("Session expired. Please sign in again.") }
        } else {
            _uiState.update {
                it.copy(
                    isBusy = false,
                    errorMessage = err.message ?: "Operation failed. Please check your connection."
                )
            }
        }
    }

    private data class AdminSnapshot(
        val programs: List<ChurchProgram>,
        val announcements: List<ChurchAnnouncement>,
        val ministries: List<ChurchMinistry>,
        val appContent: AppRemoteContent?
    )
}
