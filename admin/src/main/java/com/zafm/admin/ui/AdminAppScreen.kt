package com.zafm.admin.ui

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zafm.admin.data.SupabaseConfig
import com.zafm.admin.model.AnnouncementPriority
import com.zafm.admin.model.AppRemoteContent
import com.zafm.admin.model.ChurchAnnouncement
import com.zafm.admin.model.ChurchMinistry
import com.zafm.admin.model.ChurchProgram
import com.zafm.admin.model.DateFormatters
import com.zafm.admin.model.ProgramStatus
import com.zafm.admin.theme.AdminBrandColors
import kotlinx.coroutines.launch

private enum class AdminTab(val label: String) {
    PROGRAMS("Programs"),
    NOTICES("Notices"),
    MINISTRIES("Ministries"),
    DAILY_WORD("Daily Word"),
    STATUS("Status")
}

private enum class DeleteTargetType { PROGRAM, ANNOUNCEMENT, MINISTRY }

private data class DeleteTarget(val type: DeleteTargetType, val id: String, val label: String)

@Composable
fun AdminAppScreen(
    state: AdminUiState,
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
        scope.launch { snackbarHostState.showSnackbar("$label copied") }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Standalone Emerald & Gold Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(AdminBrandColors.BrandEnd, AdminBrandColors.CanopyDark)
                        )
                    )
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 780.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AdminBrandColors.Gold.copy(alpha = 0.16f))
                            .border(1.dp, AdminBrandColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "ZAFM Admin",
                            tint = AdminBrandColors.Gold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "STANDALONE CONSOLE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AdminBrandColors.Gold
                        )
                        Text(
                            text = "ZAFM Admin",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                    }
                    if (state.isVerifiedAdmin) {
                        IconButton(
                            onClick = onRefreshAdminData,
                            enabled = !state.isBusy,
                            modifier = Modifier.testTag("admin_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Refresh admin records",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("admin_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign out",
                                tint = AdminBrandColors.Gold,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            when {
                !state.isConfigured -> SetupGuideView(onCopySql = { copyText("Admin SQL", it) })
                state.isRestoringSession -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Restoring encrypted admin session...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                !state.isSignedIn -> AdminAuthView(
                    isLoading = state.isAuthLoading,
                    error = state.errorMessage,
                    notice = state.noticeMessage,
                    connectionStatus = state.connectionStatus,
                    onSignIn = onSignIn,
                    onSignUp = onSignUp,
                    onTestConnection = onTestConnection
                )
                !state.isVerifiedAdmin -> PendingRoleView(
                    email = state.session?.email.orEmpty(),
                    role = state.profile?.role ?: "member",
                    isLoading = state.isAuthLoading,
                    onCopySql = { copyText("Promotion SQL", it) },
                    onRefreshRole = onRefreshRole,
                    onSignOut = onSignOut
                )
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 780.dp)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KpiCard("Published", state.programs.count { it.isPublished }.toString(), Modifier.weight(1f))
                            KpiCard("Drafts", state.programs.count { !it.isPublished }.toString(), Modifier.weight(1f))
                            KpiCard("Notices", state.announcements.size.toString(), Modifier.weight(1f))
                            KpiCard("Ministries", state.ministries.size.toString(), Modifier.weight(1f))
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(AdminTab.entries, key = { it.name }) { tab ->
                                val selected = activeTab == tab
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) AdminBrandColors.BrandStart
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .border(
                                            0.8.dp,
                                            if (selected) AdminBrandColors.Gold.copy(alpha = 0.7f)
                                            else MaterialTheme.colorScheme.outlineVariant,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { activeTab = tab }
                                        .padding(horizontal = 16.dp)
                                        .testTag("admin_tab_${tab.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = 0.7.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    if (state.isBusy) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 780.dp)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        when (activeTab) {
                            AdminTab.PROGRAMS -> ProgramsTab(
                                programs = state.programs,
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

                            AdminTab.DAILY_WORD -> DailyWordTab(
                                current = state.appContent,
                                isBusy = state.isBusy,
                                onSave = onSaveAppContent
                            )

                            AdminTab.STATUS -> StatusTab(
                                email = state.session?.email.orEmpty(),
                                role = state.profile?.role ?: "admin",
                                lastSyncedAtMs = state.lastSyncedAtMs,
                                connectionStatus = state.connectionStatus,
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

    if (showProgramEditor) {
        ProgramEditorSheet(
            initial = editingProgram,
            isBusy = state.isBusy,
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

    pendingDelete?.let { target ->
        AdminDeleteConfirmSheet(
            title = "Delete \"${target.label}\"?",
            message = "This permanently removes the record from Supabase for all ZAFM Worship users.",
            onConfirm = {
                when (target.type) {
                    DeleteTargetType.PROGRAM -> onDeleteProgram(target.id)
                    DeleteTargetType.ANNOUNCEMENT -> onDeleteAnnouncement(target.id)
                    DeleteTargetType.MINISTRY -> onDeleteMinistry(target.id)
                }
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun SetupGuideView(onCopySql: (String) -> Unit) {
    val isDark = isSystemInDarkTheme()
    val sampleSql = "update public.profiles set role = 'admin' where lower(email) = lower('your-email@zafm.org');"
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(AdminBrandColors.Gold.copy(alpha = 0.18f))
                .border(1.dp, AdminBrandColors.Gold.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CloudOff,
                contentDescription = null,
                tint = if (isDark) AdminBrandColors.Gold else AdminBrandColors.GoldInkLight,
                modifier = Modifier.size(30.dp)
            )
        }
        Text(
            text = "Supabase Setup Needed",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "This standalone ZAFM Admin app manages live programs, notices, ministries, and daily scripture for the separate ZAFM Worship client app.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 520.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .border(0.8.dp, AdminBrandColors.Gold.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SetupStepRow("1", "Open the AI Studio Secrets panel and set SUPABASE_URL and SUPABASE_ANON_KEY from your Supabase project settings.")
                SetupStepRow("2", "Run supabase/schema.sql once in Supabase Dashboard → SQL Editor to create tables and Row Level Security rules.")
                SetupStepRow("3", "Build the standalone :admin APK (./gradlew :admin:assembleDebug) and sign in with your staff account.")
                SetupStepRow("4", "Promote your email to admin in Supabase SQL Editor:")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(12.dp)
                ) {
                    Text(
                        text = sampleSql,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                OutlinedButton(
                    onClick = { onCopySql(sampleSql) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_copy_setup_sql_button")
                ) {
                    Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Copy Admin Promotion SQL")
                }
            }
        }
        Text(
            text = "Never put your Supabase service_role key inside any Android app.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SetupStepRow(step: String, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(AdminBrandColors.BrandStart),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AdminAuthView(
    isLoading: Boolean,
    error: String?,
    notice: String?,
    connectionStatus: String?,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onTestConnection: () -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(AdminBrandColors.BrandStart.copy(alpha = 0.14f))
                .border(1.dp, AdminBrandColors.Gold.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AdminPanelSettings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        }
        Text(
            text = if (isSignUp) "Request Admin Account" else "Administrator Sign In",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Connected to ${SupabaseConfig.projectHost}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .border(0.8.dp, AdminBrandColors.Gold.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isSignUp) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Admin Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_email_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password"
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )

                error?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                notice?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        if (isSignUp) onSignUp(fullName, email, password)
                        else onSignIn(email, password)
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminBrandColors.BrandStart),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("admin_auth_submit_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(strokeWidth = 2.dp, color = Color.White, modifier = Modifier.size(18.dp))
                    } else {
                        Text(if (isSignUp) "Create Account" else "Sign In", color = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { isSignUp = !isSignUp },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSignUp) "Already have an account? Sign In" else "Need a staff account? Create Account",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onTestConnection,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("admin_test_connection_button")
        ) {
            Icon(Icons.Filled.CloudDone, null, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Test Supabase Connection")
        }
        connectionStatus?.let {
            Text(text = it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PendingRoleView(
    email: String,
    role: String,
    isLoading: Boolean,
    onCopySql: (String) -> Unit,
    onRefreshRole: () -> Unit,
    onSignOut: () -> Unit
) {
    val safeEmail = email.replace("'", "''")
    val sql = "update public.profiles set role = 'admin' where lower(email) = lower('$safeEmail');"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(Icons.Filled.CheckCircle, null, tint = AdminBrandColors.Gold, modifier = Modifier.size(48.dp))
        Text(
            text = "Awaiting Admin Approval",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Signed in as $email (current role: $role). Only administrators promoted in Supabase can edit church content.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 480.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(0.8.dp, AdminBrandColors.Gold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Text(
                text = sql,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        OutlinedButton(
            onClick = { onCopySql(sql) },
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Copy Promotion SQL")
        }
        Button(
            onClick = onRefreshRole,
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = AdminBrandColors.BrandStart),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .heightIn(min = 48.dp)
                .testTag("admin_recheck_role_button")
        ) {
            Text("Re-check Admin Role", color = Color.White)
        }
        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text("Sign Out")
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.border(0.75.dp, AdminBrandColors.Gold.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProgramsTab(
    programs: List<ChurchProgram>,
    onAdd: () -> Unit,
    onEdit: (ChurchProgram) -> Unit,
    onDuplicate: (ChurchProgram) -> Unit,
    onTogglePublish: (ChurchProgram) -> Unit,
    onToggleFeatured: (ChurchProgram) -> Unit,
    onDelete: (ChurchProgram) -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    val shown = remember(programs, filter, query) {
        val q = query.trim()
        programs.filter { p ->
            val matchesFilter = when (filter) {
                "Published" -> p.isPublished
                "Drafts" -> !p.isPublished
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                p.title.contains(q, ignoreCase = true) ||
                p.location.contains(q, ignoreCase = true) ||
                p.category.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }.sortedByDescending { it.startAtMs }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search programs by title, venue, category") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_program_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("All", "Published", "Drafts").forEach { f ->
                    val selected = filter == f
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                else Color.Transparent
                            )
                            .border(
                                0.75.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { filter = f }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = f,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = onAdd,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminBrandColors.BrandStart),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_add_program_button")
                ) {
                    Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New", color = Color.White)
                }
            }
        }

        if (shown.isEmpty()) {
            item {
                EmptyTabCard(
                    title = if (query.isBlank()) "No programs yet" else "No matching programs",
                    body = if (query.isBlank()) "Tap New to publish your first ZAFM service or special event." else "Try clearing your search or changing the status filter."
                )
            }
        } else {
            items(shown, key = { "adm_prog_${it.id}" }) { p ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.75.dp, AdminBrandColors.Gold.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${p.category.uppercase()} · ${if (p.isPublished) "PUBLISHED" else "DRAFT"}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = if (p.isPublished) MaterialTheme.colorScheme.primary else AdminBrandColors.GoldInkLight
                                )
                                Text(
                                    text = p.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${p.formattedDate()} · ${p.formattedTimeRange()}" +
                                        if (p.location.isNotBlank()) " · ${p.location}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onToggleFeatured(p) }) {
                                Icon(
                                    imageVector = if (p.isFeatured) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = if (p.isFeatured) "Unfeature program" else "Feature program",
                                    tint = if (p.isFeatured) AdminBrandColors.Gold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Switch(checked = p.isPublished, onCheckedChange = { onTogglePublish(p) })
                                Text(
                                    text = if (p.isPublished) "Live" else "Hidden",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Row {
                                IconButton(onClick = { onDuplicate(p) }) {
                                    Icon(Icons.Filled.ContentPaste, "Duplicate program", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onEdit(p) }) {
                                    Icon(Icons.Filled.Edit, "Edit program", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDelete(p) }) {
                                    Icon(Icons.Filled.DeleteOutline, "Delete program", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoticesTab(
    items: List<ChurchAnnouncement>,
    onAdd: () -> Unit,
    onEdit: (ChurchAnnouncement) -> Unit,
    onTogglePublish: (ChurchAnnouncement) -> Unit,
    onDelete: (ChurchAnnouncement) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = onAdd,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminBrandColors.BrandStart),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_add_notice_button")
                ) {
                    Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Notice", color = Color.White)
                }
            }
        }
        if (items.isEmpty()) {
            item { EmptyTabCard("No announcements", "Post important church updates and urgent notices here.") }
        } else {
            items(items, key = { "adm_notice_${it.id}" }) { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.75.dp, AdminBrandColors.Gold.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${item.priority.label.uppercase()} · ${if (item.isPublished) "PUBLISHED" else "DRAFT"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = if (item.priority == AnnouncementPriority.URGENT) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (item.body.isNotBlank()) {
                            Text(
                                text = item.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        item.expiresAtMs?.let { exp ->
                            Text(
                                text = "Expires: ${DateFormatters.formatDate(exp)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Switch(checked = item.isPublished, onCheckedChange = { onTogglePublish(item) })
                                Text(if (item.isPublished) "Live" else "Hidden", style = MaterialTheme.typography.labelSmall)
                            }
                            Row {
                                IconButton(onClick = { onEdit(item) }) {
                                    Icon(Icons.Filled.Edit, "Edit announcement", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDelete(item) }) {
                                    Icon(Icons.Filled.DeleteOutline, "Delete announcement", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinistriesTab(
    items: List<ChurchMinistry>,
    onAdd: () -> Unit,
    onEdit: (ChurchMinistry) -> Unit,
    onToggleActive: (ChurchMinistry) -> Unit,
    onDelete: (ChurchMinistry) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = onAdd,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminBrandColors.BrandStart),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_add_ministry_button")
                ) {
                    Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Ministry", color = Color.White)
                }
            }
        }
        if (items.isEmpty()) {
            item { EmptyTabCard("No ministries listed", "Add choir, youth, intercession, and outreach departments.") }
        } else {
            items(items, key = { "adm_min_${it.id}" }) { m ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.75.dp, AdminBrandColors.Gold.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = m.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (m.meetingSchedule.isNotBlank()) {
                            Text(text = m.meetingSchedule, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        if (m.leaderName.isNotBlank()) {
                            Text(text = "Lead: ${m.leaderName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Switch(checked = m.isActive, onCheckedChange = { onToggleActive(m) })
                                Text(if (m.isActive) "Active" else "Hidden", style = MaterialTheme.typography.labelSmall)
                            }
                            Row {
                                IconButton(onClick = { onEdit(m) }) {
                                    Icon(Icons.Filled.Edit, "Edit ministry", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDelete(m) }) {
                                    Icon(Icons.Filled.DeleteOutline, "Delete ministry", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyWordTab(
    current: AppRemoteContent?,
    isBusy: Boolean,
    onSave: (AppRemoteContent) -> Unit
) {
    var quote by remember(current) { mutableStateOf(current?.dailyVerseQuote.orEmpty()) }
    var reference by remember(current) { mutableStateOf(current?.dailyVerseRef.orEmpty()) }
    var motto by remember(current) {
        mutableStateOf(current?.churchMotto?.ifBlank { "Faith Moves Mountains" } ?: "Faith Moves Mountains")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Home Screen Scripture & Motto",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Changes published here appear in the Home Daily Scripture banner for all ZAFM Worship users.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = quote,
            onValueChange = { quote = it },
            label = { Text("Daily Scripture Quote") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = reference,
            onValueChange = { reference = it },
            label = { Text("Scripture Reference (e.g. Luke 1:37)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = motto,
            onValueChange = { motto = it },
            label = { Text("Ministry Motto") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                onSave(
                    AppRemoteContent(
                        id = "default",
                        dailyVerseQuote = quote.trim(),
                        dailyVerseRef = reference.trim(),
                        churchMotto = motto.trim().ifBlank { "Faith Moves Mountains" }
                    )
                )
            },
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = AdminBrandColors.BrandStart),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("admin_publish_daily_word_button")
        ) {
            Text("Publish to Worship App", color = Color.White)
        }
    }
}

@Composable
private fun StatusTab(
    email: String,
    role: String,
    lastSyncedAtMs: Long?,
    connectionStatus: String?,
    onTestConnection: () -> Unit,
    onRefreshAll: () -> Unit,
    onSignOut: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(0.75.dp, AdminBrandColors.Gold.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Supabase Project", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(SupabaseConfig.projectHost, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Text("Signed-in Admin", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$email ($role)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Text("Last Sync", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    lastSyncedAtMs?.let { DateFormatters.formatShortDateTime(it) } ?: "Not synced yet",
                    style = MaterialTheme.typography.bodySmall
                )
                connectionStatus?.let {
                    HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Button(
            onClick = onTestConnection,
            colors = ButtonDefaults.buttonColors(containerColor = AdminBrandColors.BrandStart),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Text("Test Supabase Connection", color = Color.White)
        }
        OutlinedButton(
            onClick = onRefreshAll,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Text("Sync All Admin Records")
        }
        OutlinedButton(
            onClick = onSignOut,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Text("Sign Out")
        }
    }
}

@Composable
private fun EmptyTabCard(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
