package com.bharatcalendar.ui.components

import com.bharatcalendar.ui.copy.BirthdayMode
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.bharatcalendar.model.UserEvent
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

private const val NO_TIME = -1
private const val TITLE_LIMIT = 60

/** Adds or changes one event: a name, and if wanted a time and a reminder. */
@Composable
fun EventEditor(
    date: LocalDate,
    existing: UserEvent?,
    onSave: (UserEvent) -> Unit,
    onDelete: (String) -> Unit,
    onAddBirthday: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val appDensity = LocalDensity.current
    val access = rememberNotificationAccess()
    var title by rememberSaveable { mutableStateOf(existing?.title.orEmpty()) }
    var minute by rememberSaveable { mutableIntStateOf(existing?.minuteOfDay ?: NO_TIME) }
    var remind by rememberSaveable { mutableStateOf(existing?.remind ?: false) }
    var pickingTime by rememberSaveable { mutableStateOf(false) }
    var confirmingDelete by rememberSaveable { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        KeepTextScale(appDensity) {
            val scheme = MaterialTheme.colorScheme
            val accents = LocalCalendarAccents.current
            val focus = LocalFocusManager.current
            Surface(color = scheme.surfaceContainerLow, shape = MaterialTheme.shapes.large) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column {
                        Text(
                            text = strings.text(
                                if (existing == null) strings.copy.addEvent else strings.copy.editEvent
                            ),
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = strings.headingFont),
                            color = scheme.onSurface
                        )
                        Text(
                            text = strings.text(strings.gregorianDateCopy(date)),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(TITLE_LIMIT) },
                        label = { Text(strings.text(strings.copy.eventName)) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = scheme.onSurface,
                            focusedLabelColor = scheme.onSurface,
                            cursorColor = scheme.onSurface,
                            unfocusedBorderColor = accents.ruleStrong
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    QuietButton(
                        text = if (minute == NO_TIME) {
                            strings.text(strings.copy.addTime)
                        } else {
                            AppStrings.clockTime(minute)
                        },
                        onClick = {
                            focus.clearFocus()
                            pickingTime = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (minute != NO_TIME) {
                        TextLink(strings.text(strings.copy.removeTime)) { minute = NO_TIME }
                    }
                    SwitchRow(
                        label = strings.text(strings.copy.remindMe),
                        checked = remind,
                        onCheckedChange = {
                            remind = it
                            if (it) access.request()
                        },
                        note = strings.text(
                            if (minute == NO_TIME) strings.copy.remindWholeDay else strings.copy.remindAtTime
                        )
                    )
                    if (remind) {
                        val time = if (minute == NO_TIME) LocalTime.of(8, 0) else
                            LocalTime.of(minute / 60, minute % 60)
                        if (date.atTime(time).isBefore(java.time.LocalDateTime.now())) {
                            Text(
                                text = strings.text(strings.copy.remindPassed),
                                style = MaterialTheme.typography.bodySmall,
                                color = accents.red
                            )
                        }
                        NotificationsOffNotice(access)
                    }
                    QuietButton(
                        text = strings.text(strings.copy.save),
                        onClick = {
                            onSave(
                                UserEvent(
                                    id = existing?.id ?: UUID.randomUUID().toString(),
                                    title = title.trim(),
                                    epochDay = date.toEpochDay(),
                                    minuteOfDay = minute.takeIf { it != NO_TIME },
                                    remind = remind,
                                    savedAt = System.currentTimeMillis()
                                )
                            )
                        },
                        enabled = title.isNotBlank(),
                        filled = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuietButton(
                            text = strings.text(strings.copy.cancel),
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        )
                        if (existing != null) {
                            // Asks once more, so one stray tap cannot lose an event.
                            QuietButton(
                                text = strings.text(strings.copy.delete) +
                                    if (confirmingDelete) "?" else "",
                                onClick = {
                                    if (confirmingDelete) onDelete(existing.id) else confirmingDelete = true
                                },
                                color = accents.red,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (existing == null) {
                        if (strings.copy.birthday != BirthdayMode.NONE) {
                    TextLink(strings.text(strings.copy.moonBirthday), onAddBirthday)
                }
                    }
                }
            }
            if (pickingTime) {
                TimeDialog(
                    initialMinute = if (minute == NO_TIME) 9 * 60 else minute,
                    onDismiss = { pickingTime = false },
                    onPick = {
                        minute = it
                        pickingTime = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(initialMinute: Int, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    val strings = LocalAppStrings.current
    val appDensity = LocalDensity.current
    val state = rememberTimePickerState(initialMinute / 60, initialMinute % 60, is24Hour = false)
    Dialog(onDismissRequest = onDismiss) {
        KeepTextScale(appDensity) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimePicker(state = state)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuietButton(
                            text = strings.text(strings.copy.cancel),
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        )
                        QuietButton(
                            text = strings.text(strings.copy.ok),
                            onClick = { onPick(state.hour * 60 + state.minute) },
                            filled = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/** A secondary action written as underlined words. */
@Composable
internal fun TextLink(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .wrapContentHeight(),
        style = MaterialTheme.typography.labelLarge.copy(textDecoration = TextDecoration.Underline),
        color = MaterialTheme.colorScheme.onSurface
    )
}
