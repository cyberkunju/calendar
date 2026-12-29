package com.bharatcalendar.ui.components

import com.bharatcalendar.ui.copy.BirthdayMode
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bharatcalendar.R
import com.bharatcalendar.data.events.MoonDay
import com.bharatcalendar.data.events.STARS
import com.bharatcalendar.data.events.TITHIS
import com.bharatcalendar.data.events.moonDays
import com.bharatcalendar.data.events.suggestedDays
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.model.UserEvent
import com.bharatcalendar.ui.CalendarCoverage
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.util.UUID

/**
 * A birthday kept by the moon, asked one question at a time: the traditional
 * month, then the birth star (tithi for Gujarati), then whose it is.
 */
@Composable
fun MoonBirthdayDialog(
    loadDays: suspend () -> List<DayEntity>,
    onSave: (List<UserEvent>) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val appDensity = LocalDensity.current
    // Malayalam keeps birthdays by star, Gujarati by tithi.
    val byStar = strings.copy.birthday == BirthdayMode.STAR
    val days by produceState(emptyList<DayEntity>()) { value = loadDays() }
    var month by rememberSaveable { mutableIntStateOf(0) }
    var wanted by rememberSaveable { mutableIntStateOf(0) }
    val step = if (month == 0) 0 else if (wanted == 0) 1 else 2
    val back: () -> Unit = {
        when (step) {
            2 -> wanted = 0
            1 -> month = 0
            else -> onDismiss()
        }
    }

    Dialog(
        onDismissRequest = back,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        KeepTextScale(appDensity) {
            val scheme = MaterialTheme.colorScheme
            Surface(modifier = Modifier.fillMaxSize(), color = scheme.surface) {
                Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = back) {
                            Icon(
                                painter = painterResource(R.drawable.ic_back),
                                contentDescription = strings.text(strings.copy.back),
                                tint = scheme.onSurface,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = strings.text(
                                when (step) {
                                    0 -> strings.copy.chooseBirthMonth
                                    1 -> strings.copy.chooseBirthDay
                                    else -> strings.copy.whoseBirthday
                                }
                            ),
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = strings.headingFont),
                            color = scheme.onSurface,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                    if (days.isEmpty()) return@Column
                    // Each step starts at its own top.
                    val scroll = remember(step) { androidx.compose.foundation.ScrollState(0) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(scroll)
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 24.dp)
                    ) {
                        when (step) {
                            0 -> NameGrid(monthNames(days), onPick = { month = it })
                            1 -> NameGrid(dayNames(days, byStar), onPick = { wanted = it })
                            else -> NameAndDays(days, byStar, month, wanted, onSave)
                        }
                    }
                }
            }
        }
    }
}

private fun monthNames(days: List<DayEntity>): List<Pair<Int, Copy>> =
    days.distinctBy { it.traditionalMonthIndex }
        .sortedBy { it.traditionalMonthIndex }
        .map { it.traditionalMonthIndex to Copy(it.traditionalMonthNative, it.traditionalMonthEnglish) }

private fun dayNames(days: List<DayEntity>, byStar: Boolean): List<Pair<Int, Copy>> =
    days.mapNotNull { day ->
        if (byStar) {
            val index = day.nakshatraIndex ?: return@mapNotNull null
            index to Copy(day.nakshatraNative.orEmpty(), day.nakshatraEnglish.orEmpty())
        } else {
            val index = day.tithiIndex ?: return@mapNotNull null
            index to Copy(
                "${day.pakshaNative.orEmpty()} ${day.tithiNative.orEmpty()}".trim(),
                "${day.pakshaEnglish.orEmpty()} ${day.tithiEnglish.orEmpty()}".trim()
            )
        }
    }.distinctBy { it.first }.sortedBy { it.first }

@Composable
private fun NameGrid(options: List<Pair<Int, Copy>>, onPick: (Int) -> Unit) {
    val strings = LocalAppStrings.current
    PickerGrid(
        options = options,
        selected = null,
        onSelect = { onPick(it.first) },
        cellHeight = 56.dp
    ) { option, color ->
        FitText(
            text = strings.text(option.second),
            style = MaterialTheme.typography.labelLarge,
            color = color,
            modifier = Modifier.fillMaxWidth(),
            minFontSize = 10.sp
        )
    }
}

@Composable
private fun NameAndDays(
    days: List<DayEntity>,
    byStar: Boolean,
    month: Int,
    wanted: Int,
    onSave: (List<UserEvent>) -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val access = rememberNotificationAccess()
    val found = remember(days, month, wanted) {
        moonDays(days, month, wanted, if (byStar) STARS else TITHIS) {
            if (byStar) it.nakshatraIndex else it.tithiIndex
        }
    }
    val inYear = found.filter { CalendarCoverage.contains(LocalDate.ofEpochDay(it.epochDay)) }
    var name by rememberSaveable { mutableStateOf("") }
    var remind by rememberSaveable { mutableStateOf(false) }
    var chosen by rememberSaveable(month, wanted) {
        mutableStateOf(suggestedDays(found).intersect(inYear.map { it.epochDay }.toSet()).toList())
    }

    OutlinedTextField(
        value = name,
        onValueChange = { name = it.take(40) },
        label = { Text(strings.text(strings.copy.eventName)) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = scheme.onSurface,
            focusedLabelColor = scheme.onSurface,
            cursorColor = scheme.onSurface,
            unfocusedBorderColor = accents.ruleStrong
        ),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.size(16.dp))
    Text(
        text = strings.text(if (inYear.isEmpty()) strings.copy.noDayIn2027 else strings.copy.daysIn2027),
        style = MaterialTheme.typography.titleMedium,
        color = scheme.onSurface
    )
    inYear.forEach { day ->
        DayChoice(days, day, day.epochDay in chosen) { checked ->
            chosen = if (checked) chosen + day.epochDay else chosen - day.epochDay
        }
    }
    Text(
        text = strings.text(strings.copy.customNote),
        style = MaterialTheme.typography.bodySmall,
        color = scheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 8.dp)
    )
    SwitchRow(
        label = strings.text(strings.copy.remindMe),
        checked = remind,
        onCheckedChange = {
            remind = it
            if (it) access.request()
        },
        note = strings.text(strings.copy.remindWholeDay)
    )
    if (remind) NotificationsOffNotice(access)
    Spacer(Modifier.size(8.dp))
    val title = strings.format(strings.copy.birthdayTitle, name.trim())
    QuietButton(
        text = strings.text(strings.copy.save),
        onClick = {
            val now = System.currentTimeMillis()
            onSave(
                chosen.sorted().map {
                    UserEvent(
                        id = UUID.randomUUID().toString(),
                        title = title,
                        epochDay = it,
                        remind = remind,
                        savedAt = now
                    )
                }
            )
        },
        enabled = name.isNotBlank() && chosen.isNotEmpty(),
        filled = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun DayChoice(
    days: List<DayEntity>,
    found: MoonDay,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = scheme.onSurface,
                checkmarkColor = scheme.surface
            )
        )
        Spacer(Modifier.width(12.dp))
        Column {
            val date = LocalDate.ofEpochDay(found.epochDay)
            Text(
                text = strings.text(strings.gregorianDateCopy(date)),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurface
            )
            val entity = days.firstOrNull { it.epochDay == found.epochDay }
            strings.traditionalDateCopy(entity)?.let {
                Text(
                    text = strings.text(it),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            if (!found.atSunrise) {
                Text(
                    text = strings.text(strings.copy.notAtSunrise),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        }
    }
}
