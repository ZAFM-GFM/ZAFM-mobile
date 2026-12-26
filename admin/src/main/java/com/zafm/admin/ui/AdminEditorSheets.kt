package com.zafm.admin.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zafm.admin.model.AnnouncementPriority
import com.zafm.admin.model.ChurchAnnouncement
import com.zafm.admin.model.ChurchMinistry
import com.zafm.admin.model.ChurchProgram
import com.zafm.admin.model.DateFormatters
import com.zafm.admin.model.ProgramStatus
import com.zafm.admin.model.sanitizeHttpUrl
import com.zafm.admin.theme.AdminBrandColors
import java.util.Calendar
import java.util.Locale

@Composable
private fun SheetDragHandle() {
    Box(
        modifier = Modifier
            .padding(top = 12.dp, bottom = 8.dp)
            .width(40.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramEditorSheet(
    initial: ChurchProgram?,
    isBusy: Boolean,
    onSave: (ChurchProgram) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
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
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null || initial.id.isBlank()) "New Program" else "Edit Program",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; validationError = null },
                label = { Text("Program Title *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_program_title_input")
            )

            Text(
                text = "Category",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) AdminBrandColors.BrandStart
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            )
                            .border(
                                0.8.dp,
                                if (selected) AdminBrandColors.Gold.copy(alpha = 0.7f)
                                else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { category = cat }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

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
                    label = "End Date (optional)",
                    value = endDate.ifBlank { "Same day" },
                    icon = Icons.Filled.CalendarMonth,
                    onClick = { openDatePicker(endDate.ifBlank { startDate }) { endDate = it } },
                    modifier = Modifier.weight(1f)
                )
                PickerChipField(
                    label = "End Time (optional)",
                    value = endTime.ifBlank { "Set time" },
                    icon = Icons.Filled.Schedule,
                    onClick = { openTimePicker(endTime.ifBlank { "11:00" }) { endTime = it } },
                    modifier = Modifier.weight(0.85f)
                )
            }

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Venue / Location") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = speaker,
                onValueChange = { speaker = it },
                label = { Text("Speaker / Host") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = contactInfo,
                onValueChange = { contactInfo = it },
                label = { Text("Contact Phone / Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Program Details / Description") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bannerUrl,
                onValueChange = { bannerUrl = it; validationError = null },
                label = { Text("Banner Image URL (optional https://)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            AdminSwitchRow(
                label = "Featured on Programs hero",
                checked = isFeatured,
                onCheckedChange = { isFeatured = it }
            )
            AdminSwitchRow(
                label = "Published (visible in Worship app)",
                checked = isPublished,
                onCheckedChange = { isPublished = it }
            )

            validationError?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val trimmedTitle = title.trim()
                        if (trimmedTitle.isEmpty()) {
                            validationError = "Please enter a program title."
                            return@Button
                        }
                        val startMs = DateFormatters.parseLocalDateAndTime(startDate, startTime)
                        if (startMs == null) {
                            validationError = "Please choose a valid start date and time."
                            return@Button
                        }
                        val endMs = if (endTime.isNotBlank() || endDate.isNotBlank()) {
                            DateFormatters.parseLocalDateAndTime(
                                endDate.ifBlank { startDate },
                                endTime.ifBlank { "11:00" }
                            )
                        } else null
                        if (endMs != null && endMs <= startMs) {
                            validationError = "End time must be after start time."
                            return@Button
                        }
                        val cleanUrl = sanitizeHttpUrl(bannerUrl)
                        if (cleanUrl == null) {
                            validationError = "Banner URL must start with https:// or http://."
                            return@Button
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
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminBrandColors.BrandStart),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_program_save_button")
                ) {
                    Text(if (isPublished) "Save & Publish" else "Save Draft", color = Color.White)
                }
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
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null || initial.id.isBlank()) "New Announcement" else "Edit Announcement",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; error = null },
                label = { Text("Headline *") },
                singleLine = true,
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
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnnouncementPriority.entries.forEach { p ->
                    val selected = priority == p
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) {
                                    if (p == AnnouncementPriority.URGENT) MaterialTheme.colorScheme.error
                                    else AdminBrandColors.BrandStart
                                } else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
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
                value = expiresDate.ifBlank { "No expiry" },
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
            AdminSwitchRow(
                label = "Published (visible in Worship app)",
                checked = isPublished,
                onCheckedChange = { isPublished = it }
            )
            error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) { Text("Cancel") }
                Button(
                    onClick = {
                        if (title.trim().isEmpty()) {
                            error = "Please enter an announcement headline."
                            return@Button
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
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminBrandColors.BrandStart),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_notice_save_button")
                ) { Text("Save Notice", color = Color.White) }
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
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null || initial.id.isBlank()) "Add Ministry" else "Edit Ministry",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text("Ministry / Department Name *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_ministry_name_input")
            )
            OutlinedTextField(
                value = leader,
                onValueChange = { leader = it },
                label = { Text("Leader Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = schedule,
                onValueChange = { schedule = it },
                label = { Text("Meeting Schedule (e.g. Saturdays 14:00)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = contact,
                onValueChange = { contact = it },
                label = { Text("Contact Phone / Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Short Description") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = sortOrderText,
                onValueChange = { sortOrderText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Display Order (0 = first)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            AdminSwitchRow(
                label = "Active (visible in Join a Ministry)",
                checked = isActive,
                onCheckedChange = { isActive = it }
            )
            error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) { Text("Cancel") }
                Button(
                    onClick = {
                        if (name.trim().isEmpty()) {
                            error = "Please enter a ministry name."
                            return@Button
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
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminBrandColors.BrandStart),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_ministry_save_button")
                ) { Text("Save Ministry", color = Color.White) }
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
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("admin_confirm_delete_button")
            ) {
                Text("Delete Permanently", color = MaterialTheme.colorScheme.onError)
            }
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("Cancel")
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
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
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
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
