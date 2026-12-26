package com.zafm.admin.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.zafm.admin.theme.AdminBrandColors
import com.zafm.admin.ui.components.AdminCrestMark
import com.zafm.admin.ui.components.AdminGradientButton
import com.zafm.admin.ui.components.AdminHeroBackdrop
import com.zafm.admin.ui.components.AdminPillBadge
import com.zafm.admin.ui.components.adminTextFieldColors

@Composable
fun RestoringSessionView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(AdminBrandColors.CanopyDark, AdminBrandColors.CanopyAbyss)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            AdminCrestMark(size = 104.dp)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "ZAFM Admin",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Restoring encrypted staff session…",
                    style = MaterialTheme.typography.bodySmall,
                    color = AdminBrandColors.GoldSoft.copy(alpha = 0.85f)
                )
            }
            CircularProgressIndicator(
                color = AdminBrandColors.Gold,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun AdminAuthView(
    badgeLabel: String,
    isLoading: Boolean,
    error: String?,
    notice: String?,
    connectionStatus: String?,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onTestConnection: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    var isSignUp by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Atmospheric full-bleed Sanctuary Hero
        AdminHeroBackdrop(
            modifier = Modifier
                .fillMaxWidth()
                .height(268.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AdminCrestMark(size = 86.dp)
                Spacer(modifier = Modifier.height(14.dp))
                AdminPillBadge(
                    text = badgeLabel,
                    containerColor = AdminBrandColors.Gold.copy(alpha = 0.20f),
                    contentColor = AdminBrandColors.GoldSoft,
                    dotColor = AdminBrandColors.Gold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "ZAFM Admin",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Ministry Publishing & Stewardship Console",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Overlapping elevated auth card
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (isDark) 4.dp else 10.dp,
            modifier = Modifier
                .offset(y = (-28).dp)
                .padding(horizontal = 18.dp)
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .border(
                    width = 0.8.dp,
                    color = if (isDark) AdminBrandColors.Gold.copy(alpha = 0.28f)
                    else AdminBrandColors.LightHairline,
                    shape = RoundedCornerShape(28.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Segmented Mode Pill Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AuthModeTab(
                        label = "Sign In",
                        selected = !isSignUp,
                        onClick = { isSignUp = false },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_mode_signin_tab")
                    )
                    AuthModeTab(
                        label = "Request Access",
                        selected = isSignUp,
                        onClick = { isSignUp = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_mode_signup_tab")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isSignUp) "Create staff account" else "Welcome back",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isSignUp) {
                            "New accounts require admin promotion inside Supabase before editing."
                        } else {
                            "Sign in with your authorized ZAFM staff credentials."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(
                    visible = isSignUp,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = adminTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 2.dp)
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Staff Email") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_email_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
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
                    shape = RoundedCornerShape(14.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )

                error?.let {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
                notice?.let {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                AdminGradientButton(
                    text = if (isSignUp) "Request Staff Access" else "Enter Admin Console",
                    icon = Icons.Filled.AdminPanelSettings,
                    isLoading = isLoading,
                    enabled = !isLoading,
                    onClick = {
                        if (isSignUp) onSignUp(fullName, email, password)
                        else onSignIn(email, password)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_auth_submit_button")
                )

                HorizontalDivider(
                    thickness = 0.6.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // Connection status strip inside card footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = AdminBrandColors.Gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Secured via Supabase · ${SupabaseConfig.projectHost}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Secondary diagnostic pill below overlapping card
        Column(
            modifier = Modifier
                .offset(y = (-14).dp)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onTestConnection,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_test_connection_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudDone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Verify Supabase Connection")
            }
            connectionStatus?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(
                if (selected) Modifier.shadow(2.dp, RoundedCornerShape(12.dp))
                else Modifier
            )
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    selected && isDark -> AdminBrandColors.BrandStart
                    selected -> Color.White
                    else -> Color.Transparent
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = when {
                selected && isDark -> Color.White
                selected -> AdminBrandColors.BrandStart
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
fun SetupGuideView(
    badgeLabel: String,
    onCopySql: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val sampleSql = "update public.profiles set role = 'admin' where lower(email) = lower('your-email@zafm.org');"
    var copied by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AdminHeroBackdrop(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(AdminBrandColors.Gold.copy(alpha = 0.2f))
                        .border(1.2.dp, AdminBrandColors.Gold.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = AdminBrandColors.GoldSoft,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                AdminPillBadge(
                    text = badgeLabel,
                    containerColor = AdminBrandColors.Gold.copy(alpha = 0.20f),
                    contentColor = AdminBrandColors.GoldSoft
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Connect Supabase",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "One-time setup to unlock live publishing",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (isDark) 2.dp else 8.dp,
            modifier = Modifier
                .offset(y = (-24).dp)
                .padding(horizontal = 18.dp)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Setup Checklist",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                TimelineStep("1", "Configure Secrets", "Set SUPABASE_URL and SUPABASE_ANON_KEY in AI Studio Secrets or your local .env file.")
                TimelineStep("2", "Run Database Schema", "Execute supabase/schema.sql once in Supabase SQL Editor to create tables and Row Level Security rules.")
                TimelineStep("3", "Build & Sign In", "Build the standalone :admin APK (./gradlew :admin:assembleDebug) and sign in with your staff email.")
                TimelineStep("4", "Promote Admin Role", "Run the SQL snippet below to grant publishing rights to your account:")

                SqlTerminalBox(
                    sql = sampleSql,
                    copied = copied,
                    onCopy = {
                        copied = true
                        onCopySql(sampleSql)
                    },
                    testTag = "admin_copy_setup_sql_button"
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) AdminBrandColors.GoldWashDark else AdminBrandColors.GoldWashLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = if (isDark) AdminBrandColors.GoldSoft else AdminBrandColors.GoldInkLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Never embed your Supabase service_role key inside any Android APK.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = if (isDark) AdminBrandColors.GoldSoft else AdminBrandColors.GoldInkLight
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PendingRoleView(
    badgeLabel: String,
    email: String,
    role: String,
    isLoading: Boolean,
    onCopySql: (String) -> Unit,
    onRefreshRole: () -> Unit,
    onSignOut: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val safeEmail = email.replace("'", "''")
    val sql = "update public.profiles set role = 'admin' where lower(email) = lower('$safeEmail');"
    var copied by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AdminHeroBackdrop(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(AdminBrandColors.Gold.copy(alpha = 0.22f))
                        .border(1.4.dp, AdminBrandColors.Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.HourglassTop,
                        contentDescription = null,
                        tint = AdminBrandColors.GoldSoft,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                AdminPillBadge(
                    text = badgeLabel,
                    containerColor = AdminBrandColors.Gold.copy(alpha = 0.2f),
                    contentColor = AdminBrandColors.GoldSoft
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Awaiting Approval",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Role promotion needed before editing",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (isDark) 2.dp else 8.dp,
            modifier = Modifier
                .offset(y = (-24).dp)
                .padding(horizontal = 18.dp)
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Signed-in identity chip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Badge,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = email,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Current role: ${role.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Compact status steps
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ApprovalProgressRow("Account verified & signed in", completed = true)
                    ApprovalProgressRow("Run promotion SQL in Supabase", completed = false)
                    ApprovalProgressRow("Tap Re-check below to unlock console", completed = false)
                }

                SqlTerminalBox(
                    sql = sql,
                    copied = copied,
                    onCopy = {
                        copied = true
                        onCopySql(sql)
                    },
                    testTag = "admin_copy_promotion_sql_button"
                )

                AdminGradientButton(
                    text = "Re-check Admin Role",
                    icon = Icons.Filled.Refresh,
                    isLoading = isLoading,
                    enabled = !isLoading,
                    onClick = onRefreshRole,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_recheck_role_button")
                )

                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }
        }
    }
}

@Composable
private fun ApprovalProgressRow(text: String, completed: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = if (completed) AdminBrandColors.BrandStart else MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (completed) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (completed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TimelineStep(number: String, title: String, body: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(AdminBrandColors.BrandStart),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = AdminBrandColors.GoldSoft
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SqlTerminalBox(
    sql: String,
    copied: Boolean,
    onCopy: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AdminBrandColors.TerminalBg)
            .border(1.dp, AdminBrandColors.TerminalBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.04f))
                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "SUPABASE SQL EDITOR",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = AdminBrandColors.GoldSoft.copy(alpha = 0.85f)
            )
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onCopy)
                    .padding(horizontal = 10.dp)
                    .testTag(testTag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                    contentDescription = "Copy SQL",
                    tint = if (copied) AdminBrandColors.EmeraldSoft else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (copied) "Copied" else "Copy",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (copied) AdminBrandColors.EmeraldSoft else Color.White.copy(alpha = 0.85f)
                )
            }
        }
        Text(
            text = sql,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                lineHeight = 18.sp
            ),
            color = AdminBrandColors.TerminalText,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        )
    }
}
