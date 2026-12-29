package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zafm.worship.R
import com.example.data.AppReleaseInfo
import com.example.data.AppUpdater
import com.example.ui.AppUpdateStatus
import com.example.ui.AppUpdateUiState
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily

@Composable
fun AppUpdatePromptDialog(
    state: AppUpdateUiState,
    onDownload: (AppReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallOrPermission: () -> Unit,
    onRetryCheck: () -> Unit,
    onOpenInBrowser: (AppReleaseInfo) -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.showPromptDialog) return

    val gold = NeuTheme.colors.goldHighlight
    val emeraldStart = NeuTheme.colors.brandStart
    val emeraldEnd = NeuTheme.colors.brandEnd
    val isDark = NeuTheme.colors.isDark
    val status = state.status
    val isBusy = status is AppUpdateStatus.Downloading || status is AppUpdateStatus.Verifying

    Dialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isBusy,
            dismissOnClickOutside = !isBusy
        )
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = NeuTheme.colors.surface,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, gold.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Emerald & Gold Header Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(emeraldStart, emeraldEnd)))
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
                                .background(gold.copy(alpha = 0.22f))
                                .border(1.2.dp, gold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val headerIcon = when (status) {
                                is AppUpdateStatus.ReadyToInstall -> Icons.Filled.InstallMobile
                                is AppUpdateStatus.Error -> Icons.Filled.ErrorOutline
                                else -> Icons.Filled.SystemUpdate
                            }
                            Icon(
                                imageVector = headerIcon,
                                contentDescription = stringResource(R.string.update_dialog_title),
                                tint = gold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (status) {
                                    is AppUpdateStatus.ReadyToInstall -> stringResource(R.string.update_ready_title)
                                    is AppUpdateStatus.NotConfigured -> stringResource(R.string.update_not_configured_title)
                                    else -> stringResource(R.string.update_dialog_title)
                                },
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            val subtitleText = state.availableRelease?.let {
                                "v${state.currentVersion}  →  v${it.version}"
                            } ?: "Installed: v${state.currentVersion}"
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 0.4.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = gold
                            )
                        }
                    }
                }

                // Body content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (status) {
                        is AppUpdateStatus.NotConfigured -> {
                            Text(
                                text = stringResource(R.string.update_not_configured_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        is AppUpdateStatus.Available -> {
                            ReleaseMetaChips(release = status.release, isDark = isDark)
                            ReleaseNotesBox(notes = status.release.releaseNotes, isDark = isDark)
                            Text(
                                text = stringResource(R.string.update_available_prompt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        is AppUpdateStatus.Downloading -> {
                            val progress = status.progress
                            val pctLabel = progress.percent?.let { "$it%" } ?: "…"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.update_downloading_label),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = pctLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (progress.fraction != null) {
                                LinearProgressIndicator(
                                    progress = { progress.fraction ?: 0f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = emeraldStart,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = emeraldStart,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                            val sizeSummary = if (progress.totalBytes > 0L) {
                                "${AppUpdater.formatBytes(progress.downloadedBytes)} / ${AppUpdater.formatBytes(progress.totalBytes)}"
                            } else {
                                AppUpdater.formatBytes(progress.downloadedBytes)
                            }
                            Text(
                                text = sizeSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        is AppUpdateStatus.Verifying -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = emeraldStart
                                )
                                Text(
                                    text = stringResource(R.string.update_verifying_label),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        is AppUpdateStatus.ReadyToInstall -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(emeraldStart.copy(alpha = if (isDark) 0.22f else 0.08f))
                                    .border(0.75.dp, emeraldStart.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (status.checksumVerified) Icons.Filled.VerifiedUser else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFF66C783) else emeraldStart,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (status.checksumVerified) {
                                        stringResource(R.string.update_verified_ready)
                                    } else {
                                        stringResource(R.string.update_downloaded_ready)
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (status.needsInstallPermission) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(gold.copy(alpha = if (isDark) 0.16f else 0.14f))
                                        .padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Security,
                                        contentDescription = null,
                                        tint = if (isDark) gold else Color(0xFF8C6200),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.update_permission_explanation),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        is AppUpdateStatus.Error -> {
                            Text(
                                text = status.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        else -> Unit
                    }

                    // Primary & Secondary Actions
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        when (status) {
                            is AppUpdateStatus.Available -> {
                                PrimaryUpdateButton(
                                    text = stringResource(R.string.update_action_download_install),
                                    icon = Icons.Filled.Download,
                                    onClick = { onDownload(status.release) },
                                    testTag = "update_download_button"
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { onOpenInBrowser(status.release) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("update_open_browser_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.update_action_github))
                                    }
                                    TextButton(
                                        onClick = onDismiss,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("update_later_button")
                                    ) {
                                        Text(stringResource(R.string.update_action_later))
                                    }
                                }
                            }

                            is AppUpdateStatus.Downloading -> {
                                TextButton(
                                    onClick = onCancelDownload,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .heightIn(min = 48.dp)
                                        .testTag("update_cancel_download_button")
                                ) {
                                    Text(stringResource(R.string.cancel))
                                }
                            }

                            is AppUpdateStatus.Verifying -> Unit

                            is AppUpdateStatus.ReadyToInstall -> {
                                PrimaryUpdateButton(
                                    text = if (status.needsInstallPermission) {
                                        stringResource(R.string.update_action_allow_install)
                                    } else {
                                        stringResource(R.string.update_action_install_now)
                                    },
                                    icon = if (status.needsInstallPermission) {
                                        Icons.Filled.Security
                                    } else {
                                        Icons.Filled.InstallMobile
                                    },
                                    onClick = onInstallOrPermission,
                                    testTag = "update_install_button"
                                )
                                TextButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.update_action_later))
                                }
                            }

                            is AppUpdateStatus.Error -> {
                                PrimaryUpdateButton(
                                    text = stringResource(R.string.retry),
                                    icon = Icons.Filled.Download,
                                    onClick = {
                                        val rel = status.release
                                        if (rel != null) onDownload(rel) else onRetryCheck()
                                    },
                                    testTag = "update_retry_button"
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val rel = status.release
                                    if (rel != null) {
                                        TextButton(
                                            onClick = { onOpenInBrowser(rel) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(stringResource(R.string.update_action_github))
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    TextButton(
                                        onClick = onDismiss,
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(stringResource(R.string.about_close))
                                    }
                                }
                            }

                            else -> {
                                TextButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(stringResource(R.string.about_close))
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
private fun ReleaseMetaChips(release: AppReleaseInfo, isDark: Boolean) {
    val gold = NeuTheme.colors.goldHighlight
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (release.apkSizeBytes > 0L) {
            UpdateMetaBadge(
                text = AppUpdater.formatBytes(release.apkSizeBytes),
                isDark = isDark,
                accent = gold
            )
        }
        UpdateMetaBadge(
            text = if (release.isSignedRelease) "Signed Release" else "Installable APK",
            isDark = isDark,
            accent = if (release.isSignedRelease) Color(0xFF2E9C5C) else gold
        )
        if (!release.sha256AssetUrl.isNullOrBlank()) {
            UpdateMetaBadge(
                text = "SHA-256",
                isDark = isDark,
                accent = Color(0xFF2E9C5C)
            )
        }
    }
}

@Composable
private fun UpdateMetaBadge(text: String, isDark: Boolean, accent: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(accent.copy(alpha = if (isDark) 0.18f else 0.13f))
            .border(0.6.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ReleaseNotesBox(notes: String, isDark: Boolean) {
    val cleanNotes = notes.ifBlank { "Performance improvements, bug fixes, and latest ZAFM updates." }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 160.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.42f else 0.52f))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text(
            text = cleanNotes,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PrimaryUpdateButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val gold = NeuTheme.colors.goldHighlight
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                )
            )
            .border(0.8.dp, gold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = gold,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}
