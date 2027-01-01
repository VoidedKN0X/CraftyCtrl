@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.vknxworks.craftyctrl.ui.screens

import com.vknxworks.craftyctrl.ui.components.CtrlButton
import com.vknxworks.craftyctrl.ui.components.CtrlDialog
import com.vknxworks.craftyctrl.ui.components.CtrlSecondaryButton
import com.vknxworks.craftyctrl.ui.components.CtrlSheet
import com.vknxworks.craftyctrl.ui.components.CtrlSwitch
import com.vknxworks.craftyctrl.ui.components.CtrlTextField
import com.vknxworks.craftyctrl.ui.components.PageMessages
import com.vknxworks.craftyctrl.ui.theme.Mono
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vknxworks.craftyctrl.data.BackupConfig
import com.vknxworks.craftyctrl.data.CronFault
import com.vknxworks.craftyctrl.data.ScheduleSaved
import com.vknxworks.craftyctrl.data.ScheduledTask
import com.vknxworks.craftyctrl.data.TaskAction
import com.vknxworks.craftyctrl.data.TaskState
import com.vknxworks.craftyctrl.data.Timing
import com.vknxworks.craftyctrl.data.MAX_DAYS
import com.vknxworks.craftyctrl.data.cronFault
import com.vknxworks.craftyctrl.ui.SectionLabel
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import androidx.annotation.StringRes
import com.vknxworks.craftyctrl.R
import com.vknxworks.craftyctrl.str
import androidx.compose.ui.res.stringResource

@Composable
private fun unitLabel(u: String): String = when (u) {
    "minutes" -> stringResource(R.string.unit_minutes)
    "hours" -> stringResource(R.string.unit_hours)
    "days" -> stringResource(R.string.unit_days)
    else -> u
}

private val timeRegex = Regex("""^([01]?\d|2[0-3]):([0-5]\d)$""")

/**
 * Create or edit a scheduled task. [existing] null means a new task; [preset] fixes the action
 * (e.g. a backup schedule added from a backup profile).
 */
@Composable
fun TaskEditorSheet(
    existing: ScheduledTask?,
    backups: List<BackupConfig>,
    saving: Boolean,
    preset: Pair<TaskAction, String?>? = null,
    onDismiss: () -> Unit,
    onSave: (ScheduledTask?, JsonObject, (ScheduleSaved) -> Unit) -> Unit,
    onDelete: (ScheduledTask) -> Unit,
    messages: PageMessages,
) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // The schedule as Crafty has it; null for a new one, and when it turned out to be gone.
    var had by remember { mutableStateOf(existing) }
    // The fields as they opened: what wasn't touched goes back as Crafty had it.
    var opened by remember { mutableStateOf(TaskState.of(existing, preset)) }
    var s by remember { mutableStateOf(opened) }
    // What became of the last save, when that isn't what was asked; shown until the next one.
    var outcome by remember { mutableStateOf(if (existing?.lacks != null) R.string.saving_repairs_it else null) }
    var confirmDelete by remember { mutableStateOf(false) }

    val unsupported = existing != null && (existing.kind == null || existing.intervalType == "reaction")
    // The chosen backup profile isn't one of the server's any more.
    val lost = s.action == TaskAction.BACKUP && s.actionId != null && backups.isNotEmpty() && backups.all { it.id != null && it.id != s.actionId }
    val inDays = s.timing == Timing.INTERVAL && s.unit == "days"

    val error: String? = when {
        unsupported -> stringResource(R.string.this_task_type_can_only_be)
        s.action == TaskAction.COMMAND && s.command.isBlank() -> stringResource(R.string.enter_the_command_to_run)
        lost -> stringResource(R.string.choose_another_profile)
        s.timing == Timing.INTERVAL && (s.every.toIntOrNull() ?: 0) < 1 -> stringResource(R.string.repeat_interval_must_be_at_least)
        inDays && s.every.toInt() > MAX_DAYS -> stringResource(R.string.repeat_at_most_days, MAX_DAYS)
        (s.timing == Timing.DAILY || inDays) && !timeRegex.matches(s.at.trim()) -> stringResource(R.string.use_24_hour_time)
        // What the web panel saved may have names in it, like "mon".
        s.timing == Timing.CRON && !(had != null && s.sameTiming(opened)) && cronFault(s.cron) != null ->
            stringResource(if (cronFault(s.cron) == CronFault.WEEKDAY) R.string.cron_weekdays else R.string.cron_needs_5_fields)
        (s.delay.toIntOrNull() ?: -1) < 0 -> stringResource(R.string.delay_must_be_0_or_more)
        else -> null
    }

    fun save() {
        outcome = null
        onSave(had, s.fields(opened, had, s.action.label)) { saved ->
            when (saved) {
                is ScheduleSaved.Yes, ScheduleSaved.Unchecked -> onDismiss()
                // The page keeps what was entered; the next Save makes the schedule anew.
                ScheduleSaved.Gone -> { had = null; outcome = R.string.schedule_gone }
                ScheduleSaved.NotThere -> { had = null; outcome = R.string.schedule_not_there_save }
                ScheduleSaved.Differs -> outcome = R.string.schedule_differs
                // The next Save goes to this one, not to a second.
                is ScheduleSaved.TooLong -> {
                    saved.made?.let { had = it; opened = TaskState.of(it) }
                    outcome = R.string.schedule_too_long
                }
            }
        }
    }

    CtrlSheet(onDismissRequest = onDismiss, sheetState = sheet, messages = messages) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                if (had == null) stringResource(R.string.new_schedule) else stringResource(R.string.edit_schedule),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            CtrlTextField(
                value = s.name, onValueChange = { s = s.copy(name = it.take(64)) },
                label = { Text(stringResource(R.string.name)) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )

            SectionLabel(stringResource(R.string.action))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskAction.entries.forEach { a ->
                    FilterChip(
                        selected = s.action == a,
                        onClick = { s = s.copy(action = a) },
                        enabled = preset == null,
                        label = { Text(a.label) },
                    )
                }
            }
            when (s.action) {
                TaskAction.COMMAND -> CtrlTextField(
                    value = s.command, onValueChange = { s = s.copy(command = it.replace("\n", " ")) },
                    label = { Text(stringResource(R.string.command_without)) }, singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = Mono),
                    modifier = Modifier.fillMaxWidth(),
                )
                TaskAction.BACKUP -> if (backups.size > 1 || lost) {
                    Text(stringResource(R.string.backup_profile), style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        backups.forEach { b ->
                            FilterChip(
                                selected = s.actionId == b.id || (s.actionId == null && b.isDefault),
                                onClick = { s = s.copy(actionId = b.id) },
                                label = { Text(b.name) },
                            )
                        }
                    }
                }
                else -> Unit
            }

            SectionLabel(stringResource(R.string.when_label))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                Timing.entries.forEachIndexed { i, t ->
                    SegmentedButton(
                        selected = s.timing == t,
                        onClick = { s = s.copy(timing = t) },
                        shape = SegmentedButtonDefaults.itemShape(i, Timing.entries.size),
                    ) { Text(t.label) }
                }
            }
            when (s.timing) {
                Timing.INTERVAL -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.every), style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.width(10.dp))
                    CtrlTextField(
                        value = s.every, onValueChange = { v -> s = s.copy(every = v.filter { it.isDigit() }.take(6)) },
                        singleLine = true, modifier = Modifier.width(88.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    Spacer(Modifier.width(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("minutes", "hours", "days").forEach { u ->
                            FilterChip(selected = s.unit == u, onClick = { s = s.copy(unit = u) }, label = { Text(unitLabel(u)) })
                        }
                    }
                }
                Timing.DAILY -> Unit
                Timing.CRON -> CtrlTextField(
                    value = s.cron, onValueChange = { s = s.copy(cron = it.take(64)) },
                    label = { Text(stringResource(R.string.cron_minute_hour_day_month_weekday)) }, singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = Mono),
                    // Elsewhere cron counts them from Sunday.
                    supportingText = {
                        val weekdays = s.cron.trim().split(Regex("\\s+")).getOrNull(4).let { it != null && it != "*" }
                        Text(stringResource(if (weekdays) R.string.cron_weekdays else R.string.example_0_3_runs_at_03))
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (s.timing == Timing.DAILY || inDays) {
                CtrlTextField(
                    value = s.at, onValueChange = { s = s.copy(at = it.filter { c -> c.isDigit() || c == ':' }.take(5)) },
                    label = { Text(stringResource(R.string.time_24_hour_server_s_clock)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            CtrlTextField(
                value = s.delay, onValueChange = { v -> s = s.copy(delay = v.filter { it.isDigit() }.take(5)) },
                label = { Text(stringResource(R.string.delay_before_running_seconds)) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            ToggleRow(stringResource(R.string.enabled), s.enabled) { s = s.copy(enabled = it) }
            ToggleRow(stringResource(R.string.run_once_then_delete), s.oneTime) { s = s.copy(oneTime = it) }

            (error ?: outcome?.let { stringResource(it) })?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (had != null) {
                    CtrlSecondaryButton(onClick = { confirmDelete = true }, enabled = !saving) {
                        Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                CtrlButton(onClick = ::save, enabled = error == null && !saving) {
                    if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text(stringResource(R.string.save))
                }
            }
        }
    }

    had?.takeIf { confirmDelete }?.let { task ->
        CtrlDialog(
            sensitive = true,
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_this_schedule)) },
            scrolls = true,
            text = { Text(stringResource(R.string.x_will_stop_running_this_can, task.name)) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete(task) }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

/** Edit a backup profile's settings (location and exclusions stay in the web panel). */
@Composable
fun BackupEditorSheet(
    config: BackupConfig,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (JsonObject) -> Unit,
    messages: PageMessages,
) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(config.name) }
    var keep by remember { mutableStateOf(config.maxBackups?.toString() ?: "0") }
    var compress by remember { mutableStateOf(config.compress) }
    var shutdown by remember { mutableStateOf(config.shutdown) }
    var before by remember { mutableStateOf(config.before) }
    var after by remember { mutableStateOf(config.after) }

    val error = when {
        name.trim().length < 3 -> stringResource(R.string.name_needs_at_least_3_characters)
        keep.toIntOrNull() == null -> stringResource(R.string.enter_how_many_backups_to_keep)
        else -> null
    }

    CtrlSheet(onDismissRequest = onDismiss, sheetState = sheet, messages = messages) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.backup_settings), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            CtrlTextField(
                value = name, onValueChange = { name = it.take(64) },
                label = { Text(stringResource(R.string.name)) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            CtrlTextField(
                value = keep, onValueChange = { v -> keep = v.filter { it.isDigit() }.take(4) },
                label = { Text(stringResource(R.string.backups_to_keep)) },
                supportingText = { Text(stringResource(R.string.older_backups_are_deleted_beyond_this)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            ToggleRow(stringResource(R.string.compress_backups), compress) { compress = it }
            ToggleRow(stringResource(R.string.stop_the_server_while_backing_up), shutdown) { shutdown = it }
            CtrlTextField(
                value = before, onValueChange = { before = it.replace("\n", " ") },
                label = { Text(stringResource(R.string.console_command_before_backup)) }, singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = Mono),
                modifier = Modifier.fillMaxWidth(),
            )
            CtrlTextField(
                value = after, onValueChange = { after = it.replace("\n", " ") },
                label = { Text(stringResource(R.string.console_command_after_backup)) }, singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = Mono),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                stringResource(R.string.backup_location_and_excluded_folders_can),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                CtrlButton(
                    enabled = error == null && !saving,
                    onClick = {
                        onSave(buildJsonObject {
                            put("backup_name", name.trim())
                            put("max_backups", keep.toInt())
                            put("compress", compress)
                            put("shutdown", shutdown)
                            put("before", before.trim().removePrefix("/"))
                            put("after", after.trim().removePrefix("/"))
                        })
                    },
                ) {
                    if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text(stringResource(R.string.save))
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        CtrlSwitch(checked = checked, onCheckedChange = onChange)
    }
}
