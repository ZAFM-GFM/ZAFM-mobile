package com.example.adminpreview.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.adminpreview.model.AnnouncementPriority
import com.example.adminpreview.model.ChurchAnnouncement
import com.example.adminpreview.model.ChurchMinistry
import com.example.adminpreview.model.ChurchProgram
import com.example.adminpreview.model.DateFormatters
import com.example.adminpreview.model.ProgramStatus
import com.example.adminpreview.model.buildProgramBannerPrompt
import com.example.adminpreview.model.sanitizeHttpUrl
import com.example.adminpreview.theme.AdminBrandColors
import com.example.adminpreview.ui.components.AdminGradientButton
import com.example.adminpreview.ui.components.adminTextFieldColors
import java.util.Calendar
import java.util.Locale

@Composable
private fun SheetDragHandle() {
    Box(
        modifier = Modifier
            .padding(top = 12.dp, bottom = 6.dp)
            .width(42.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
private fun SheetHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FormSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            letterSpacing = 1.1.sp,
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun ValidationBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramEditorSheet(
    initial: ChurchProgram?,
    isBusy: Boolean,
    isUploadingBanner: Boolean = false,
    onUploadBanner: (Uri, (String) -> Unit, (String) -> Unit) -> Unit = { _, _, _ -> },
    onCopyPrompt: (String) -> Unit = {},
    onSave: (ChurchProgram) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val defaultStart = remember(initial) {
        initial?.startAtMs ?: Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var category by remember(initial) { mutableStateOf(initial?.category ?: "Worship") }
    var startDate by remember(initial) { mutableStateOf(DateFormatters.formatDateInput(defaultStart)) }
    var startTime by remember(initial) { mutableStateOf(DateFormatters.formatTimeInput(defaultStart)) }
    var endDate by remember(initial) { mutableStateOf(initial?.endAtMs?.let { DateFormatters.formatDateInput(it) }.orEmpty()) }
    var endTime by remember(initial) { mutableStateOf(initial?.endAtMs?.let { DateFormatters.formatTimeInput(it) }.orEmpty()) }
    var location by remember(initial) { mutableStateOf(initial?.location.orEmpty()) }
    var speaker by remember(initial) { mutableStateOf(initial?.speakerOrHost.orEmpty()) }
    var contactInfo by remember(initial) { mutableStateOf(initial?.contactInfo.orEmpty()) }
    var bannerUrl by remember(initial) { mutableStateOf(initial?.bannerUrl.orEmpty()) }
    var isFeatured by remember(initial) { mutableStateOf(initial?.isFeatured ?: false) }
    var isPublished by remember(initial) { mutableStateOf(initial?.status == ProgramStatus.PUBLISHED) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var uploadError by remember { mutableStateOf<String?>(null) }
    var showPromptBuilder by remember { mutableStateOf(false) }
    var promptCopied by remember { mutableStateOf(false) }

    val aiPrompt = remember(title, category, startDate, startTime, endDate, endTime, location, speaker, contactInfo, description) {
        buildProgramBannerPrompt(
            title = title,
            category = category,
            startDate = startDate,
            startTime = startTime,
            endDate = endDate,
            endTime = endTime,
            location = location,
            speaker = speaker,
            contactInfo = contactInfo,
            description = description
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            uploadError = null
            onUploadBanner(
                uri,
                { uploadedUrl -> bannerUrl = uploadedUrl; validationError = null },
                { err -> uploadError = err }
            )
        }
    }

    val openDatePicker: (String, (String) -> Unit) -> Unit = { current, onPicked ->
        val cal = Calendar.getInstance()
        DateFormatters.parseLocalDateAndTime(current, "09:00")?.let { cal.timeInMillis = it }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                onPicked(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day))
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val openTimePicker: (String, (String) -> Unit) -> Unit = { current, onPicked ->
        val parts = current.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 9
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                onPicked(String.format(Locale.US, "%02d:%02d", hourOfDay, minute))
            },
            h,
            m,
            true
        ).show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeader(
                title = if (initial == null || initial.id.isBlank()) "New Program" else "Edit Program",
                subtitle = "Configure schedule, venue, and publishing visibility"
            )

            FormSectionLabel("Basics")

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; validationError = null },
                label = { Text("Program Title *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_program_title_input")
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(ChurchProgram.CATEGORIES, key = { it }) { cat ->
                    val selected = category == cat
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) AdminBrandColors.BrandStart
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            )
                            .border(
                                0.8.dp,
                                if (selected) AdminBrandColors.Gold.copy(alpha = 0.65f)
                                else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(50)
                            )
                            .clickable { category = cat }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            FormSectionLabel("Schedule")

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PickerChipField(
                    label = "Start Date *",
                    value = startDate,
                    icon = Icons.Filled.CalendarMonth,
                    onClick = { openDatePicker(startDate) { startDate = it } },
                    modifier = Modifier.weight(1f)
                )
                PickerChipField(
                    label = "Start Time *",
                    value = startTime,
                    icon = Icons.Filled.Schedule,
                    onClick = { openTimePicker(startTime) { startTime = it } },
                    modifier = Modifier.weight(0.85f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PickerChipField(
                    label = "End Date (opt.)",
                    value = endDate.ifBlank { "Same day" },
                    icon = Icons.Filled.CalendarMonth,
                    onClick = { openDatePicker(endDate.ifBlank { startDate }) { endDate = it } },
                    modifier = Modifier.weight(1f)
                )
                PickerChipField(
                    label = "End Time (opt.)",
                    value = endTime.ifBlank { "Set time" },
                    icon = Icons.Filled.Schedule,
                    onClick = { openTimePicker(endTime.ifBlank { "11:00" }) { endTime = it } },
                    modifier = Modifier.weight(0.85f)
                )
            }

            FormSectionLabel("Details")

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Venue / Location") },
                leadingIcon = { Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.primary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = speaker,
                onValueChange = { speaker = it },
                label = { Text("Speaker / Host") },
                leadingIcon = { Icon(Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.primary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = contactInfo,
                onValueChange = { contactInfo = it },
                label = { Text("Contact Phone / Email") },
                leadingIcon = { Icon(Icons.Filled.Phone, null, tint = MaterialTheme.colorScheme.primary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Program Description") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            FormSectionLabel("Event Banner & AI Design")

            // Banner Preview + Supabase Storage Upload Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isDark) AdminBrandColors.DarkSurfaceVar else Color(0xFFFAF9F5),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 16:9 Live Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isDark) AdminBrandColors.DarkSurface
                                else Color(0xFFEDEBE3)
                            )
                            .border(
                                0.8.dp,
                                if (bannerUrl.isNotBlank()) AdminBrandColors.Gold.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bannerUrl.isNotBlank()) {
                            AsyncImage(
                                model = bannerUrl,
                                contentDescription = "Program banner preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            IconButton(
                                onClick = { bannerUrl = ""; uploadError = null },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .testTag("admin_remove_banner_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove banner image",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "16:9 Program Banner",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Upload from gallery or create in ChatGPT using your prompt below",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        if (isUploadingBanner) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(Color.Black.copy(alpha = 0.55f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = AdminBrandColors.GoldSoft,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "Uploading to Supabase…",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Action Row: Upload + Toggle AI Prompt Builder
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminGradientButton(
                            text = if (bannerUrl.isBlank()) "Upload Banner" else "Replace Image",
                            icon = Icons.Filled.CloudUpload,
                            isLoading = isUploadingBanner,
                            enabled = !isUploadingBanner && !isBusy,
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1.1f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_upload_banner_button")
                        )
                        OutlinedButton(
                            onClick = { showPromptBuilder = !showPromptBuilder; promptCopied = false },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_toggle_ai_prompt_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = AdminBrandColors.Gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AI Prompt",
                                maxLines = 1,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = if (showPromptBuilder) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    uploadError?.let { ValidationBanner(it) }

                    // Collapsible Smart ChatGPT Prompt Builder
                    AnimatedVisibility(visible = showPromptBuilder) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDark) AdminBrandColors.CanopyDark.copy(alpha = 0.7f) else Color(0xFFF0F5F1),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.8.dp, AdminBrandColors.Gold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = AdminBrandColors.Gold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "ChatGPT Banner Prompt",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "Auto-filled with your title, date, venue, speaker, and description above. Copy and paste into ChatGPT to generate your banner, then tap Upload Banner.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(0.6.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                                ) {
                                    Text(
                                        text = aiPrompt,
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                AdminGradientButton(
                                    text = if (promptCopied) "Prompt Copied!" else "Copy Prompt for ChatGPT",
                                    icon = if (promptCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                    onClick = {
                                        onCopyPrompt(aiPrompt)
                                        promptCopied = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_copy_ai_prompt_button")
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = bannerUrl,
                        onValueChange = { bannerUrl = it; validationError = null; uploadError = null },
                        label = { Text("Or paste Banner Image URL (https://)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = adminTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            FormSectionLabel("Visibility")

            AdminSwitchCard(
                icon = Icons.Filled.Star,
                title = "Feature on Programs Hero",
                subtitle = "Highlights this event at the top of ZAFM Worship",
                checked = isFeatured,
                onCheckedChange = { isFeatured = it }
            )
            AdminSwitchCard(
                icon = Icons.Filled.Visibility,
                title = "Publish Immediately",
                subtitle = if (isPublished) "Visible live to all church members" else "Saved quietly as a draft",
                checked = isPublished,
                onCheckedChange = { isPublished = it }
            )

            validationError?.let { ValidationBanner(it) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 52.dp)
                ) {
                    Text("Cancel")
                }
                AdminGradientButton(
                    text = if (isPublished) "Save & Publish" else "Save Draft",
                    icon = Icons.Filled.Check,
                    isLoading = isBusy,
                    enabled = !isBusy,
                    onClick = {
                        val trimmedTitle = title.trim()
                        if (trimmedTitle.isEmpty()) {
                            validationError = "Please enter a program title."
                            return@AdminGradientButton
                        }
                        val startMs = DateFormatters.parseLocalDateAndTime(startDate, startTime)
                        if (startMs == null) {
                            validationError = "Please choose a valid start date and time."
                            return@AdminGradientButton
                        }
                        val endMs = if (endTime.isNotBlank() || endDate.isNotBlank()) {
                            DateFormatters.parseLocalDateAndTime(
                                endDate.ifBlank { startDate },
                                endTime.ifBlank { "11:00" }
                            )
                        } else null
                        if (endMs != null && endMs <= startMs) {
                            validationError = "End time must be after start time."
                            return@AdminGradientButton
                        }
                        val cleanUrl = sanitizeHttpUrl(bannerUrl)
                        if (cleanUrl == null) {
                            validationError = "Banner URL must start with https:// or http://."
                            return@AdminGradientButton
                        }
                        onSave(
                            ChurchProgram(
                                id = initial?.id.orEmpty(),
                                title = trimmedTitle,
                                description = description.trim(),
                                category = category,
                                status = if (isPublished) ProgramStatus.PUBLISHED else ProgramStatus.DRAFT,
                                startAtMs = startMs,
                                endAtMs = endMs,
                                location = location.trim(),
                                speakerOrHost = speaker.trim(),
                                contactInfo = contactInfo.trim(),
                                bannerUrl = cleanUrl,
                                isFeatured = isFeatured
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("admin_program_save_button")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementEditorSheet(
    initial: ChurchAnnouncement?,
    isBusy: Boolean,
    onSave: (ChurchAnnouncement) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var body by remember(initial) { mutableStateOf(initial?.body.orEmpty()) }
    var priority by remember(initial) { mutableStateOf(initial?.priority ?: AnnouncementPriority.NORMAL) }
    var expiresDate by remember(initial) {
        mutableStateOf(initial?.expiresAtMs?.let { DateFormatters.formatDateInput(it) }.orEmpty())
    }
    var isPublished by remember(initial) { mutableStateOf(initial?.isPublished ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeader(
                title = if (initial == null || initial.id.isBlank()) "New Announcement" else "Edit Announcement",
                subtitle = "Keep members informed with timely church notices"
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; error = null },
                label = { Text("Headline *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_notice_title_input")
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Message Details") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            FormSectionLabel("Priority")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnnouncementPriority.entries.forEach { p ->
                    val selected = priority == p
                    val activeColor = if (p == AnnouncementPriority.URGENT) MaterialTheme.colorScheme.error
                    else AdminBrandColors.BrandStart
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) activeColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                            .border(
                                0.8.dp,
                                if (selected) activeColor else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { priority = p },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = p.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            PickerChipField(
                label = "Expiry Date (optional)",
                value = expiresDate.ifBlank { "No expiry date" },
                icon = Icons.Filled.CalendarMonth,
                onClick = {
                    val cal = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            expiresDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
                        },
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH),
                        cal.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            )
            AdminSwitchCard(
                icon = Icons.Filled.Visibility,
                title = "Published Notice",
                subtitle = if (isPublished) "Displayed in ZAFM Worship notices" else "Hidden draft",
                checked = isPublished,
                onCheckedChange = { isPublished = it }
            )
            error?.let { ValidationBanner(it) }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 52.dp)
                ) { Text("Cancel") }
                AdminGradientButton(
                    text = "Save Notice",
                    icon = Icons.Filled.Check,
                    isLoading = isBusy,
                    enabled = !isBusy,
                    onClick = {
                        if (title.trim().isEmpty()) {
                            error = "Please enter an announcement headline."
                            return@AdminGradientButton
                        }
                        val expiry = if (expiresDate.isNotBlank()) {
                            DateFormatters.parseLocalDateAndTime(expiresDate, "23:59")
                        } else null
                        onSave(
                            ChurchAnnouncement(
                                id = initial?.id.orEmpty(),
                                title = title.trim(),
                                body = body.trim(),
                                priority = priority,
                                isPublished = isPublished,
                                expiresAtMs = expiry
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("admin_notice_save_button")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MinistryEditorSheet(
    initial: ChurchMinistry?,
    isBusy: Boolean,
    onSave: (ChurchMinistry) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var leader by remember(initial) { mutableStateOf(initial?.leaderName.orEmpty()) }
    var schedule by remember(initial) { mutableStateOf(initial?.meetingSchedule.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var contact by remember(initial) { mutableStateOf(initial?.contactInfo.orEmpty()) }
    var sortOrderText by remember(initial) { mutableStateOf((initial?.sortOrder ?: 0).toString()) }
    var isActive by remember(initial) { mutableStateOf(initial?.isActive ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeader(
                title = if (initial == null || initial.id.isBlank()) "Add Ministry" else "Edit Ministry",
                subtitle = "Department leadership, meeting times, and contact info"
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text("Ministry / Department Name *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_ministry_name_input")
            )
            OutlinedTextField(
                value = leader,
                onValueChange = { leader = it },
                label = { Text("Leader Name") },
                leadingIcon = { Icon(Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.primary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = schedule,
                onValueChange = { schedule = it },
                label = { Text("Meeting Schedule (e.g. Saturdays 14:00)") },
                leadingIcon = { Icon(Icons.Filled.Schedule, null, tint = MaterialTheme.colorScheme.primary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = contact,
                onValueChange = { contact = it },
                label = { Text("Contact Phone / Email") },
                leadingIcon = { Icon(Icons.Filled.Phone, null, tint = MaterialTheme.colorScheme.primary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Short Description") },
                minLines = 2,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = sortOrderText,
                onValueChange = { sortOrderText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Display Order (0 = first)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            AdminSwitchCard(
                icon = Icons.Filled.Visibility,
                title = "Active Ministry",
                subtitle = if (isActive) "Open to members in Join a Ministry" else "Temporarily hidden",
                checked = isActive,
                onCheckedChange = { isActive = it }
            )
            error?.let { ValidationBanner(it) }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 52.dp)
                ) { Text("Cancel") }
                AdminGradientButton(
                    text = "Save Ministry",
                    icon = Icons.Filled.Check,
                    isLoading = isBusy,
                    enabled = !isBusy,
                    onClick = {
                        if (name.trim().isEmpty()) {
                            error = "Please enter a ministry name."
                            return@AdminGradientButton
                        }
                        onSave(
                            ChurchMinistry(
                                id = initial?.id.orEmpty(),
                                name = name.trim(),
                                leaderName = leader.trim(),
                                meetingSchedule = schedule.trim(),
                                description = description.trim(),
                                contactInfo = contact.trim(),
                                isActive = isActive,
                                sortOrder = sortOrderText.toIntOrNull() ?: 0
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("admin_ministry_save_button")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDeleteConfirmSheet(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            AdminGradientButton(
                text = "Delete Permanently",
                icon = Icons.Filled.DeleteForever,
                isDestructive = true,
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_confirm_delete_button")
            )
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
            ) {
                Text("Keep Record")
            }
        }
    }
}

@Composable
private fun PickerChipField(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (isDark) AdminBrandColors.DarkSurfaceVar else Color(0xFFFAF9F5))
                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminSwitchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) AdminBrandColors.DarkSurfaceVar else Color(0xFFFAF9F5))
            .border(
                width = 0.8.dp,
                color = if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AdminBrandColors.BrandStart,
                checkedBorderColor = AdminBrandColors.Gold.copy(alpha = 0.55f)
            )
        )
    }
}
