package com.example.ui.sheets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChoirData
import com.example.data.ChoirEvent
import com.example.data.EventKind
import com.example.data.ItalyClock
import com.example.data.VoiceSection
import com.example.ui.theme.Avorio
import com.example.ui.theme.BluArdesia
import com.example.ui.theme.BluArdesiaContainer
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaContainer
import com.example.ui.theme.TerracottaDeep
import com.example.ui.theme.VerdeSalvia
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionPickerSheet(
    selectedSection: VoiceSection?,
    onSelectSection: (VoiceSection) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Avorio
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.section_sheet_title),
                style = MaterialTheme.typography.headlineMedium,
                color = BluArdesia
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.section_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                VoiceSection.entries.forEach { section ->
                    val isSelected = section == selectedSection
                    Surface(
                        onClick = { onSelectSection(section) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_section_${section.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) BluArdesia else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.2.dp,
                            if (isSelected) BluArdesia else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color.White.copy(alpha = 0.16f) else TerracottaContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = section.shortCode,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (isSelected) Avorio else TerracottaDeep
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = section.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) Avorio else BluArdesia
                                )
                                Text(
                                    text = section.registerHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) {
                                        Avorio.copy(alpha = 0.8f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Avorio,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbsenceMessageSheet(
    targetEvent: ChoirEvent,
    section: VoiceSection,
    onMessageCopied: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var copied by remember { mutableStateOf(false) }

    val messageText = if (targetEvent.kind == EventKind.CONCERT) {
        stringResource(
            R.string.absence_message_concert_template,
            targetEvent.formattedFullDate,
            targetEvent.formattedTimeRange,
            targetEvent.location,
            section.displayName
        )
    } else {
        stringResource(
            R.string.absence_message_template,
            targetEvent.formattedFullDate,
            targetEvent.formattedTimeRange,
            targetEvent.location,
            section.displayName
        )
    }

    val copyButtonBg by animateColorAsState(
        targetValue = if (copied) VerdeSalvia else Terracotta,
        label = "copyBtnColor"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Avorio
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.absence_sheet_title),
                style = MaterialTheme.typography.headlineMedium,
                color = BluArdesia
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.absence_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Stationery preview card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("absence_message_preview"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = BluArdesiaContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "A: ELENA",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BluArdesia,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = targetEvent.formattedFullDate.replaceFirstChar { it.titlecase() },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = messageText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Messaggio per Elena", messageText)
                        clipboard.setPrimaryClip(clip)
                        copied = true
                        onMessageCopied()
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("copy_absence_message_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = copyButtonBg,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_message),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (copied) {
                            stringResource(R.string.absence_copied_button)
                        } else {
                            stringResource(R.string.absence_copy_button)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, messageText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Invia messaggio a Elena"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("share_absence_message_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, BluArdesia),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BluArdesia)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.cd_share_message),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.absence_share_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    selectedSection: VoiceSection?,
    fakeDateEnabled: Boolean,
    fakeDateMillis: Long,
    onOpenSectionPicker: () -> Unit,
    onToggleFakeDate: (Boolean) -> Unit,
    onSetFakeDateMillis: (Long) -> Unit,
    onResetRealTime: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Avorio
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = BluArdesia
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Voice section quick shortcut (if already selected)
            if (selectedSection != null) {
                Surface(
                    onClick = {
                        onDismiss()
                        onOpenSectionPicker()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_section_voice),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = selectedSection.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = BluArdesia
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(18.dp))
            }

            // Discreet "Data finta di sistema" card
            Text(
                text = stringResource(R.string.settings_fake_date_title),
                style = MaterialTheme.typography.titleLarge,
                color = BluArdesia
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.settings_fake_date_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (fakeDateEnabled) Terracotta.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.settings_fake_date_toggle),
                            style = MaterialTheme.typography.titleMedium,
                            color = BluArdesia,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = fakeDateEnabled,
                            onCheckedChange = onToggleFakeDate,
                            modifier = Modifier.testTag("fake_date_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Terracotta
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("pick_fake_date_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BluArdesia)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = ItalyClock.formatDateOnly(fakeDateMillis)
                                    .substringAfter(" "),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            modifier = Modifier
                                .weight(0.9f)
                                .height(48.dp)
                                .testTag("pick_fake_time_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BluArdesia)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = ItalyClock.formatTimeOnly(fakeDateMillis),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.settings_presets_label).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ChoirData.fakeDatePresets.forEach { preset ->
                            val isActive = fakeDateEnabled && preset.epochMillis == fakeDateMillis
                            FilterChip(
                                selected = isActive,
                                onClick = { onSetFakeDateMillis(preset.epochMillis) },
                                label = {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("preset_${preset.id}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TerracottaContainer,
                                    selectedLabelColor = TerracottaDeep
                                )
                            )
                        }
                    }

                    if (fakeDateEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(
                            onClick = onResetRealTime,
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("reset_real_date_button"),
                            colors = ButtonDefaults.textButtonColors(contentColor = BluArdesia)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestartAlt,
                                contentDescription = stringResource(R.string.cd_reset_date),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = stringResource(R.string.settings_reset_real_time))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "${stringResource(R.string.choir_name)} · ${stringResource(R.string.choir_years)}\nNessun dato personale o registro presenze è raccolto da questa app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_done_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluArdesia, contentColor = Avorio)
            ) {
                Text(text = stringResource(R.string.settings_done))
            }
        }
    }

    if (showDatePicker) {
        val currentParts = ItalyClock.getParts(fakeDateMillis)
        val initialUtcMillis = remember(fakeDateMillis) {
            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            utcCal.clear()
            utcCal.set(
                currentParts.get(Calendar.YEAR),
                currentParts.get(Calendar.MONTH),
                currentParts.get(Calendar.DAY_OF_MONTH),
                12, 0, 0
            )
            utcCal.timeInMillis
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val selectedUtc = datePickerState.selectedDateMillis
                    if (selectedUtc != null) {
                        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = selectedUtc
                        }
                        val updatedMillis = ItalyClock.toEpochMillis(
                            year = utcCal.get(Calendar.YEAR),
                            month = utcCal.get(Calendar.MONTH) + 1,
                            day = utcCal.get(Calendar.DAY_OF_MONTH),
                            hour = currentParts.get(Calendar.HOUR_OF_DAY),
                            minute = currentParts.get(Calendar.MINUTE)
                        )
                        onSetFakeDateMillis(updatedMillis)
                    }
                    showDatePicker = false
                }) {
                    Text(stringResource(R.string.settings_confirm), color = Terracotta)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.settings_cancel), color = BluArdesia)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val currentParts = ItalyClock.getParts(fakeDateMillis)
        val timePickerState = rememberTimePickerState(
            initialHour = currentParts.get(Calendar.HOUR_OF_DAY),
            initialMinute = currentParts.get(Calendar.MINUTE),
            is24Hour = true
        )

        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = Avorio,
            title = {
                Text(
                    text = stringResource(R.string.settings_pick_time),
                    style = MaterialTheme.typography.headlineMedium,
                    color = BluArdesia
                )
            },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            selectorColor = Terracotta,
                            timeSelectorSelectedContainerColor = TerracottaContainer,
                            timeSelectorSelectedContentColor = TerracottaDeep
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val updatedMillis = ItalyClock.toEpochMillis(
                        year = currentParts.get(Calendar.YEAR),
                        month = currentParts.get(Calendar.MONTH) + 1,
                        day = currentParts.get(Calendar.DAY_OF_MONTH),
                        hour = timePickerState.hour,
                        minute = timePickerState.minute
                    )
                    onSetFakeDateMillis(updatedMillis)
                    showTimePicker = false
                }) {
                    Text(stringResource(R.string.settings_confirm), color = Terracotta)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.settings_cancel), color = BluArdesia)
                }
            }
        )
    }
}
