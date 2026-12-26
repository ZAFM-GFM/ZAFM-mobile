package com.zafm.admin.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zafm.admin.data.AdminReleaseInfo
import com.zafm.admin.model.AppRemoteContent
import com.zafm.admin.model.ChurchAnnouncement
import com.zafm.admin.model.ChurchMinistry
import com.zafm.admin.model.ChurchProgram
import com.zafm.admin.model.FeedbackItem
import com.zafm.admin.model.FeedbackStatus
import com.zafm.admin.model.ProgramStatus
import com.zafm.admin.theme.AdminBrandColors
import com.zafm.admin.ui.components.AdminCrestMark
import com.zafm.admin.ui.components.AdminFloatingBottomNav
import com.zafm.admin.ui.components.AdminHeroBackdrop
import com.zafm.admin.ui.components.AdminSideNavRail
import com.zafm.admin.ui.components.AdminTab
import com.zafm.admin.ui.components.AdminUpdatePromptDialog
import kotlinx.coroutines.launch

private enum class DeleteTargetType { PROGRAM, ANNOUNCEMENT, MINISTRY, FEEDBACK }

private data class DeleteTarget(val type: DeleteTargetType, val id: String, val label: String)

private const val ADMIN_BADGE_LABEL = "STANDALONE CONSOLE"

@Composable
fun AdminAppScreen(
    state: AdminUiState,
    updateState: AdminUpdateUiState = AdminUpdateUiState(),
    onSignIn: (email: String, password: String) -> Unit,
    onSignUp: (fullName: String, email: String, password: String) -> Unit,
    onRefreshRole: () -> Unit,
    onSignOut: () -> Unit,
    onRefreshAdminData: () -> Unit,
    onTestConnection: () -> Unit,
    onSaveProgram: (ChurchProgram, () -> Unit) -> Unit,
    onDeleteProgram: (String) -> Unit,
    onSaveAnnouncement: (ChurchAnnouncement, () -> Unit) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onSaveMinistry: (ChurchMinistry, () -> Unit) -> Unit,
    onDeleteMinistry: (String) -> Unit,
    onSaveAppContent: (AppRemoteContent) -> Unit,
    onUpdateFeedback: (String, FeedbackStatus, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onDeleteFeedback: (String) -> Unit = {},
    onUploadBanner: (Uri, (String) -> Unit, (String) -> Unit) -> Unit = { _, _, _ -> },
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateDialog: () -> Unit = {},
    onDownloadUpdate: (AdminReleaseInfo) -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onInstallUpdate: () -> Unit = {},
    onOpenUpdateInBrowser: (AdminReleaseInfo) -> Unit = {},
    onDismissUpdateDialog: () -> Unit = {},
    onClearMessages: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(AdminTab.PROGRAMS) }
    var editingProgram by remember { mutableStateOf<ChurchProgram?>(null) }
    var showProgramEditor by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<ChurchAnnouncement?>(null) }
    var showAnnouncementEditor by remember { mutableStateOf(false) }
    var editingMinistry by remember { mutableStateOf<ChurchMinistry?>(null) }
    var showMinistryEditor by remember { mutableStateOf(false) }
    var selectedFeedback by remember { mutableStateOf<FeedbackItem?>(null) }
    var pendingDelete by remember { mutableStateOf<DeleteTarget?>(null) }

    LaunchedEffect(state.noticeMessage, state.errorMessage) {
        val msg = state.noticeMessage ?: state.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearMessages()
        }
    }

    val copyText: (String, String) -> Unit = { label, text ->
        val cm = context.getSystemService(ClipboardManager::class.java)
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        scope.launch { snackbarHostState.showSnackbar("$label copied to clipboard") }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = if (state.isVerifiedAdmin) 84.dp else 12.dp)
            )
        }
    ) { _ ->
        when {
            !state.isConfigured -> SetupGuideView(
                badgeLabel = ADMIN_BADGE_LABEL,
                onCopySql = { copyText("Admin SQL", it) }
            )

            state.isRestoringSession -> RestoringSessionView()

            !state.isSignedIn -> AdminAuthView(
                badgeLabel = ADMIN_BADGE_LABEL,
                isLoading = state.isAuthLoading,
                error = state.errorMessage,
                notice = state.noticeMessage,
                connectionStatus = state.connectionStatus,
                onSignIn = onSignIn,
                onSignUp = onSignUp,
                onTestConnection = onTestConnection
            )

            !state.isVerifiedAdmin -> PendingRoleView(
                badgeLabel = ADMIN_BADGE_LABEL,
                email = state.session?.email.orEmpty(),
                role = state.profile?.role ?: "member",
                isLoading = state.isAuthLoading,
                onCopySql = { copyText("Promotion SQL", it) },
                onRefreshRole = onRefreshRole,
                onSignOut = onSignOut
            )

            else -> BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useSideRail = maxWidth >= 840.dp
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useSideRail) {
                        AdminSideNavRail(
                            activeTab = activeTab,
                            newFeedbackCount = state.newFeedbackCount,
                            onSelectTab = { activeTab = it }
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Atmospheric Emerald & Gold Dashboard Header
                            AdminHeroBackdrop(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .windowInsetsPadding(WindowInsets.statusBars)
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (!useSideRail) {
                                        AdminCrestMark(size = 42.dp)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ADMIN_BADGE_LABEL,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                letterSpacing = 1.4.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = AdminBrandColors.GoldSoft
                                        )
                                        Text(
                                            text = "ZAFM Admin",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White
                                        )
                                    }
                                    IconButton(
                                        onClick = onRefreshAdminData,
                                        enabled = !state.isBusy,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.12f))
                                            .testTag("admin_refresh_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = "Refresh admin records",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = onSignOut,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(AdminBrandColors.Gold.copy(alpha = 0.18f))
                                            .testTag("admin_sign_out_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Logout,
                                            contentDescription = "Sign out",
                                            tint = AdminBrandColors.GoldSoft,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                            // Thin gold accent rule beneath hero
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                AdminBrandColors.BrandStart,
                                                AdminBrandColors.Gold,
                                                AdminBrandColors.BrandEnd
                                            )
                                        )
                                    )
                            )

                            if (state.isBusy) {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth().height(2.5.dp),
                                    color = AdminBrandColors.Gold,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                AnimatedContent(
                                    targetState = activeTab,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 780.dp),
                                    label = "admin_tab_transition"
                                ) { tab ->
                                    when (tab) {
                                        AdminTab.PROGRAMS -> ProgramsTab(
                                            programs = state.programs,
                                            totalNotices = state.announcements.size,
                                            totalMinistries = state.ministries.size,
                                            newFeedbackCount = state.newFeedbackCount,
                                            onOpenFeedback = { activeTab = AdminTab.FEEDBACK },
                                            onAdd = {
                                                editingProgram = null
                                                showProgramEditor = true
                                            },
                                            onEdit = {
                                                editingProgram = it
                                                showProgramEditor = true
                                            },
                                            onDuplicate = { p ->
                                                editingProgram = p.copy(
                                                    id = "",
                                                    title = "${p.title} (Copy)",
                                                    status = ProgramStatus.DRAFT
                                                )
                                                showProgramEditor = true
                                            },
                                            onTogglePublish = { p ->
                                                val next = if (p.isPublished) ProgramStatus.DRAFT else ProgramStatus.PUBLISHED
                                                onSaveProgram(p.copy(status = next)) {}
                                            },
                                            onToggleFeatured = { p ->
                                                onSaveProgram(p.copy(isFeatured = !p.isFeatured)) {}
                                            },
                                            onDelete = { p ->
                                                pendingDelete = DeleteTarget(DeleteTargetType.PROGRAM, p.id, p.title)
                                            }
                                        )

                                        AdminTab.NOTICES -> NoticesTab(
                                            items = state.announcements,
                                            onAdd = {
                                                editingAnnouncement = null
                                                showAnnouncementEditor = true
                                            },
                                            onEdit = {
                                                editingAnnouncement = it
                                                showAnnouncementEditor = true
                                            },
                                            onTogglePublish = { item ->
                                                onSaveAnnouncement(item.copy(isPublished = !item.isPublished)) {}
                                            },
                                            onDelete = { item ->
                                                pendingDelete = DeleteTarget(DeleteTargetType.ANNOUNCEMENT, item.id, item.title)
                                            }
                                        )

                                        AdminTab.MINISTRIES -> MinistriesTab(
                                            items = state.ministries,
                                            onAdd = {
                                                editingMinistry = null
                                                showMinistryEditor = true
                                            },
                                            onEdit = {
                                                editingMinistry = it
                                                showMinistryEditor = true
                                            },
                                            onToggleActive = { item ->
                                                onSaveMinistry(item.copy(isActive = !item.isActive)) {}
                                            },
                                            onDelete = { item ->
                                                pendingDelete = DeleteTarget(DeleteTargetType.MINISTRY, item.id, item.name)
                                            }
                                        )

                                        AdminTab.FEEDBACK -> FeedbackTab(
                                            items = state.feedback,
                                            onSelect = { selectedFeedback = it },
                                            onQuickMark = { item, nextStatus ->
                                                onUpdateFeedback(item.id, nextStatus, item.adminNote) {}
                                            },
                                            onDelete = { item ->
                                                pendingDelete = DeleteTarget(DeleteTargetType.FEEDBACK, item.id, item.displayTitle)
                                            }
                                        )

                                        AdminTab.DAILY_WORD -> Column(modifier = Modifier.fillMaxSize()) {
                                            if (!useSideRail) {
                                                StudioSectionSwitch(
                                                    isSystemSelected = false,
                                                    onSelectDailyWord = { activeTab = AdminTab.DAILY_WORD },
                                                    onSelectSystem = { activeTab = AdminTab.STATUS }
                                                )
                                            }
                                            Box(modifier = Modifier.weight(1f)) {
                                                DailyWordTab(
                                                    current = state.appContent,
                                                    isBusy = state.isBusy,
                                                    onSave = onSaveAppContent
                                                )
                                            }
                                        }

                                        AdminTab.STATUS -> Column(modifier = Modifier.fillMaxSize()) {
                                            if (!useSideRail) {
                                                StudioSectionSwitch(
                                                    isSystemSelected = true,
                                                    onSelectDailyWord = { activeTab = AdminTab.DAILY_WORD },
                                                    onSelectSystem = { activeTab = AdminTab.STATUS }
                                                )
                                            }
                                            Box(modifier = Modifier.weight(1f)) {
                                                StatusTab(
                                                    email = state.session?.email.orEmpty(),
                                                    role = state.profile?.role ?: "admin",
                                                    lastSyncedAtMs = state.lastSyncedAtMs,
                                                    connectionStatus = state.connectionStatus,
                                                    programCount = state.programs.size,
                                                    noticeCount = state.announcements.size,
                                                    ministryCount = state.ministries.size,
                                                    feedbackCount = state.feedback.size,
                                                    updateState = updateState,
                                                    onCheckForUpdates = onCheckForUpdates,
                                                    onOpenUpdateDialog = onOpenUpdateDialog,
                                                    onDownloadUpdate = onDownloadUpdate,
                                                    onInstallUpdate = onInstallUpdate,
                                                    onTestConnection = onTestConnection,
                                                    onRefreshAll = onRefreshAdminData,
                                                    onSignOut = onSignOut
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Contextual Floating Action Button for CRUD tabs
                        val fabLabel = when (activeTab) {
                            AdminTab.PROGRAMS -> "New Program"
                            AdminTab.NOTICES -> "New Notice"
                            AdminTab.MINISTRIES -> "Add Ministry"
                            else -> null
                        }
                        val fabTag = when (activeTab) {
                            AdminTab.PROGRAMS -> "admin_add_program_button"
                            AdminTab.NOTICES -> "admin_add_notice_button"
                            AdminTab.MINISTRIES -> "admin_add_ministry_button"
                            else -> ""
                        }
                        androidx.compose.animation.AnimatedVisibility(
                            visible = fabLabel != null,
                            enter = fadeIn() + scaleIn(),
                            exit = fadeOut() + scaleOut(),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(
                                    end = 18.dp,
                                    bottom = if (useSideRail) 20.dp else 90.dp
                                )
                        ) {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    when (activeTab) {
                                        AdminTab.PROGRAMS -> {
                                            editingProgram = null
                                            showProgramEditor = true
                                        }
                                        AdminTab.NOTICES -> {
                                            editingAnnouncement = null
                                            showAnnouncementEditor = true
                                        }
                                        AdminTab.MINISTRIES -> {
                                            editingMinistry = null
                                            showMinistryEditor = true
                                        }
                                        else -> Unit
                                    }
                                },
                                containerColor = AdminBrandColors.BrandStart,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(18.dp),
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                                modifier = Modifier
                                    .border(0.9.dp, AdminBrandColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                                    .testTag(fabTag)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = AdminBrandColors.GoldSoft
                                )
                                Text(
                                    text = fabLabel.orEmpty(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                            }
                        }

                        // Floating Bottom Navigation Dock (compact/medium)
                        if (!useSideRail) {
                            AdminFloatingBottomNav(
                                activeTab = activeTab,
                                newFeedbackCount = state.newFeedbackCount,
                                onSelectTab = { activeTab = it },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showProgramEditor) {
        ProgramEditorSheet(
            initial = editingProgram,
            isBusy = state.isBusy,
            isUploadingBanner = state.isUploadingBanner,
            onUploadBanner = onUploadBanner,
            onCopyPrompt = { prompt -> copyText("ChatGPT Banner Prompt", prompt) },
            onSave = { p -> onSaveProgram(p) { showProgramEditor = false } },
            onDismiss = { showProgramEditor = false }
        )
    }

    if (showAnnouncementEditor) {
        AnnouncementEditorSheet(
            initial = editingAnnouncement,
            isBusy = state.isBusy,
            onSave = { a -> onSaveAnnouncement(a) { showAnnouncementEditor = false } },
            onDismiss = { showAnnouncementEditor = false }
        )
    }

    if (showMinistryEditor) {
        MinistryEditorSheet(
            initial = editingMinistry,
            isBusy = state.isBusy,
            onSave = { m -> onSaveMinistry(m) { showMinistryEditor = false } },
            onDismiss = { showMinistryEditor = false }
        )
    }

    selectedFeedback?.let { item ->
        FeedbackDetailSheet(
            item = item,
            isBusy = state.isBusy,
            onSave = { status, note ->
                onUpdateFeedback(item.id, status, note) { selectedFeedback = null }
            },
            onCopy = copyText,
            onDelete = {
                selectedFeedback = null
                pendingDelete = DeleteTarget(DeleteTargetType.FEEDBACK, item.id, item.displayTitle)
            },
            onDismiss = { selectedFeedback = null }
        )
    }

    pendingDelete?.let { target ->
        AdminDeleteConfirmSheet(
            title = "Delete \"${target.label}\"?",
            message = "This permanently removes the record from Supabase.",
            onConfirm = {
                when (target.type) {
                    DeleteTargetType.PROGRAM -> onDeleteProgram(target.id)
                    DeleteTargetType.ANNOUNCEMENT -> onDeleteAnnouncement(target.id)
                    DeleteTargetType.MINISTRY -> onDeleteMinistry(target.id)
                    DeleteTargetType.FEEDBACK -> onDeleteFeedback(target.id)
                }
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }

    AdminUpdatePromptDialog(
        state = updateState,
        onDownload = onDownloadUpdate,
        onCancelDownload = onCancelUpdateDownload,
        onInstallOrPermission = onInstallUpdate,
        onRetryCheck = onCheckForUpdates,
        onOpenInBrowser = onOpenUpdateInBrowser,
        onDismiss = onDismissUpdateDialog
    )
}
