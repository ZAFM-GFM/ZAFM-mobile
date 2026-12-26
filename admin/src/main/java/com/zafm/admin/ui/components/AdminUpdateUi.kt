package com.zafm.admin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zafm.admin.data.AdminAppUpdater
import com.zafm.admin.data.AdminReleaseInfo
import com.zafm.admin.theme.AdminBrandColors
import com.zafm.admin.ui.AdminUpdateStatus
import com.zafm.admin.ui.AdminUpdateUiState

@Composable
fun AdminUpdateCard(
    updateState: AdminUpdateUiState,
    onCheckForUpdates: () -> Unit,
    onOpenPrompt: () -> Unit,
    onDownload: (AdminReleaseInfo) -> Unit,
    onInstallOrPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val status = updateState.status

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (isDark) 0.dp else 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (updateState.hasUpdateBadge) 1.2.dp else 0.8.dp,
                color = if (updateState.hasUpdateBadge) AdminBrandColors.Gold else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (updateState.hasUpdateBadge) AdminBrandColors.Gold.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (status) {
                            is AdminUpdateStatus.UpToDate -> Icons.Filled.CheckCircle
                            is AdminUpdateStatus.ReadyToInstall -> Icons.Filled.InstallMobile
                            else -> Icons.Filled.SystemUpdate
                        },
                        contentDescription = "App Updates",
                        tint = if (updateState.hasUpdateBadge) AdminBrandColors.Gold else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "App Updates",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val statusLine = when (status) {
                        AdminUpdateStatus.Idle -> "Installed: v${updateState.currentVersion}"
                        AdminUpdateStatus.NotConfigured -> "v${updateState.currentVersion} · Enabled automatically in GitHub builds"
                        AdminUpdateStatus.Checking -> "Checking GitHub Releases…"
                        is AdminUpdateStatus.UpToDate -> "Up to date (v${status.version})"
                        is AdminUpdateStatus.Available -> "Update available: v${status.release.version}"
                        is AdminUpdateStatus.Downloading -> {
                            val pct = status.progress.percent?.let { " $it%" }.orEmpty()
                            "Downloading v${status.release.version}…$pct"
                        }
                        is AdminUpdateStatus.Verifying -> "Verifying integrity…"
                        is AdminUpdateStatus.ReadyToInstall -> "Ready to install v${status.release.version}"
                        is AdminUpdateStatus.Error -> status.message
                    }
                    Text(
                        text = statusLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = when {
                            status is AdminUpdateStatus.Error -> MaterialTheme.colorScheme.error
                            updateState.hasUpdateBadge -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            if (status is AdminUpdateStatus.Downloading) {
                val frac = status.progress.fraction
                if (frac != null) {
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = AdminBrandColors.BrandStart
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = AdminBrandColors.BrandStart
                    )
                }
            }

            when (status) {
                is AdminUpdateStatus.Available -> {
                    AdminGradientButton(
                        text = "Download & Install v${status.release.version}",
                        icon = Icons.Filled.Download,
                        onClick = { onDownload(status.release) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_update_download_card_button")
                    )
                    OutlinedButton(
                        onClick = onOpenPrompt,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("View Release Notes")
                    }
                }
                is AdminUpdateStatus.ReadyToInstall -> {
                    AdminGradientButton(
                        text = if (status.needsInstallPermission) "Allow App Installs" else "Install v${status.release.version} Now",
                        icon = if (status.needsInstallPermission) Icons.Filled.Security else Icons.Filled.InstallMobile,
                        onClick = onInstallOrPermission,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_update_install_card_button")
                    )
                }
                is AdminUpdateStatus.Checking, is AdminUpdateStatus.Verifying -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = AdminBrandColors.BrandStart
                        )
                        Text(
                            text = if (status is AdminUpdateStatus.Verifying) "Checking SHA-256 checksum…" else "Checking for new release…",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                else -> {
                    OutlinedButton(
                        onClick = onCheckForUpdates,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_check_updates_button")
                    ) {
                        Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Check for Updates")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminUpdatePromptDialog(
    state: AdminUpdateUiState,
    onDownload: (AdminReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallOrPermission: () -> Unit,
    onRetryCheck: () -> Unit,
    onOpenInBrowser: (AdminReleaseInfo) -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.showPromptDialog) return

    val isDark = isSystemInDarkTheme()
    val status = state.status
    val isBusy = status is AdminUpdateStatus.Downloading || status is AdminUpdateStatus.Verifying

    Dialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isBusy,
            dismissOnClickOutside = !isBusy
        )
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, AdminBrandColors.Gold.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(AdminBrandColors.BrandStart, AdminBrandColors.BrandEnd)))
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AdminBrandColors.Gold.copy(alpha = 0.22f))
                                .border(1.2.dp, AdminBrandColors.Gold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (status) {
                                    is AdminUpdateStatus.ReadyToInstall -> Icons.Filled.InstallMobile
                                    is AdminUpdateStatus.Error -> Icons.Filled.ErrorOutline
                                    else -> Icons.Filled.SystemUpdate
                                },
                                contentDescription = "Admin App Update",
                                tint = AdminBrandColors.GoldSoft,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (status) {
                                    is AdminUpdateStatus.ReadyToInstall -> "Ready to Install"
                                    is AdminUpdateStatus.NotConfigured -> "Updates Not Linked Yet"
                                    else -> "Admin Update Available"
                                },
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = state.availableRelease?.let { "v${state.currentVersion}  →  v${it.version}" }
                                    ?: "Installed: v${state.currentVersion}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = AdminBrandColors.GoldSoft
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (status) {
                        AdminUpdateStatus.NotConfigured -> {
                            Text(
                                text = "Build ZAFM Admin from GitHub Actions to link automatic updates directly to your repository releases.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        is AdminUpdateStatus.Available -> {
                            Text(
                                text = "Size: ${AdminAppUpdater.formatBytes(status.release.apkSizeBytes)} · ${if (status.release.isSignedRelease) "Signed Release" else "Installable APK"}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 160.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.6f))
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = status.release.releaseNotes.ifBlank { "Bug fixes and improvements for ZAFM Admin." },
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        is AdminUpdateStatus.Downloading -> {
                            val p = status.progress
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Downloading update…", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = p.percent?.let { "$it%" } ?: "…",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (p.fraction != null) {
                                LinearProgressIndicator(
                                    progress = { p.fraction ?: 0f },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = AdminBrandColors.BrandStart
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = AdminBrandColors.BrandStart
                                )
                            }
                            Text(
                                text = if (p.totalBytes > 0L) {
                                    "${AdminAppUpdater.formatBytes(p.downloadedBytes)} / ${AdminAppUpdater.formatBytes(p.totalBytes)}"
                                } else {
                                    AdminAppUpdater.formatBytes(p.downloadedBytes)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        is AdminUpdateStatus.Verifying -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = AdminBrandColors.BrandStart
                                )
                                Text("Verifying file integrity (SHA-256)…", style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        is AdminUpdateStatus.ReadyToInstall -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AdminBrandColors.BrandStart.copy(alpha = if (isDark) 0.22f else 0.08f))
                                    .padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (status.checksumVerified) Icons.Filled.VerifiedUser else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (status.checksumVerified) {
                                        "Verified and ready to install."
                                    } else {
                                        "Download complete. Ready to install."
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (status.needsInstallPermission) {
                                Text(
                                    text = "Allow ZAFM Admin to install unknown apps in Android Settings, then return to tap Install Now.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        is AdminUpdateStatus.Error -> {
                            Text(
                                text = status.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        else -> Unit
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        when (status) {
                            is AdminUpdateStatus.Available -> {
                                AdminGradientButton(
                                    text = "Download & Install",
                                    icon = Icons.Filled.Download,
                                    onClick = { onDownload(status.release) },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_update_download_button")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(
                                        onClick = { onOpenInBrowser(status.release) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("GitHub")
                                    }
                                    TextButton(
                                        onClick = onDismiss,
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Later")
                                    }
                                }
                            }
                            is AdminUpdateStatus.Downloading -> {
                                TextButton(
                                    onClick = onCancelDownload,
                                    modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                                ) {
                                    Text("Cancel")
                                }
                            }
                            is AdminUpdateStatus.Verifying -> Unit
                            is AdminUpdateStatus.ReadyToInstall -> {
                                AdminGradientButton(
                                    text = if (status.needsInstallPermission) "Allow App Installs" else "Install Now",
                                    icon = if (status.needsInstallPermission) Icons.Filled.Security else Icons.Filled.InstallMobile,
                                    onClick = onInstallOrPermission,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_update_install_button")
                                )
                                TextButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                                ) {
                                    Text("Later")
                                }
                            }
                            is AdminUpdateStatus.Error -> {
                                AdminGradientButton(
                                    text = "Retry",
                                    icon = Icons.Filled.Download,
                                    onClick = {
                                        val rel = status.release
                                        if (rel != null) onDownload(rel) else onRetryCheck()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                TextButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                                ) {
                                    Text("Close")
                                }
                            }
                            else -> {
                                TextButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                                ) {
                                    Text("Close")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
