package com.example.gymlogapp.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.example.gymlogapp.R
import com.example.gymlogapp.model.TrainResponse
import com.example.gymlogapp.repository.WorkoutRepository
import com.example.gymlogapp.ui.theme.DarkPrimary
import com.example.gymlogapp.ui.theme.DarkSecondary
import com.example.gymlogapp.ui.theme.LightPrimary
import com.example.gymlogapp.ui.theme.LightSecondary
import com.example.gymlogapp.utils.getErrorMessage
import kotlinx.coroutines.CancellationException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private data class PieSlice(val label: String, val count: Int, val color: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(workoutRepository: WorkoutRepository) {
    val context = LocalContext.current
    var workouts by remember { mutableStateOf<List<TrainResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var fromInput by remember { mutableStateOf("") }
    var toInput by remember { mutableStateOf("") }
    var datePickerTarget by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(workoutRepository) {
        try {
            workouts = workoutRepository.getWorkouts()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            loadError = getErrorMessage(context, e)
        } finally {
            isLoading = false
        }
    }

    val fromDate = remember(fromInput) { parseInputDate(fromInput) }
    val toDate = remember(toInput) { parseInputDate(toInput) }
    val invalidFrom = fromInput.isNotBlank() && fromDate == null
    val invalidTo = toInput.isNotBlank() && toDate == null
    val invalidRange = !invalidFrom && !invalidTo && fromDate != null && toDate != null && fromDate > toDate
    val periodIsValid = !invalidFrom && !invalidTo && !invalidRange

    val today = remember { formatIsoDate(Date()) }
    val completedInRange = remember(workouts, fromDate, toDate, periodIsValid) {
        if (!periodIsValid) emptyList() else workouts.filter { workout ->
            workout.completed && workout.isoDateOrNull()?.let { date ->
                (fromDate == null || date >= fromDate) && (toDate == null || date <= toDate)
            } == true
        }
    }
    val completedHours = completedInRange.sumOf { it.durationInMinutes } / 60.0
    val futureHours = remember(workouts, today) {
        workouts.filter { it.isoDateOrNull()?.let { date -> date > today } == true }
            .sumOf { it.durationInMinutes } / 60.0
    }

    val chartColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.error,
        if (MaterialTheme.colorScheme.primary == DarkPrimary) DarkSecondary else LightSecondary,
        if (MaterialTheme.colorScheme.primary == DarkPrimary) LightPrimary else DarkPrimary
    )
    val typeSlices = remember(completedInRange, chartColors) {
        completedInRange.groupingBy { it.type.trim().ifBlank { "—" } }.eachCount()
            .toList().sortedByDescending { it.second }
            .mapIndexed { index, (label, count) -> PieSlice(label, count, chartColors[index % chartColors.size]) }
    }
    val locationSlices = remember(completedInRange, chartColors) {
        completedInRange.groupingBy { it.location?.trim()?.takeIf { value -> value.isNotBlank() } ?: context.getString(R.string.analysis_location_unspecified) }
            .eachCount().toList().sortedByDescending { it.second }
            .mapIndexed { index, (label, count) -> PieSlice(label, count, chartColors[index % chartColors.size]) }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.analysis_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.height(12.dp))

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(stringResource(R.string.analysis_period_title), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                DateInputField(
                    label = stringResource(R.string.analysis_from),
                    value = fromInput,
                    onValueChange = { fromInput = formatDateInput(it) },
                    onCalendarClick = { datePickerTarget = "from" }
                )
                Spacer(Modifier.height(8.dp))
                DateInputField(
                    label = stringResource(R.string.analysis_to),
                    value = toInput,
                    onValueChange = { toInput = formatDateInput(it) },
                    onCalendarClick = { datePickerTarget = "to" }
                )
                if (invalidFrom || invalidTo || invalidRange) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(if (invalidRange) R.string.analysis_invalid_range else R.string.analysis_invalid_date),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        if (isLoading) {
            Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (loadError != null) {
            Text(loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(stringResource(R.string.analysis_hours_title), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    MetricRow(stringResource(R.string.analysis_hours_completed), stringResource(R.string.analysis_hours_value, completedHours))
                    Spacer(Modifier.height(8.dp))
                    MetricRow(stringResource(R.string.analysis_hours_future), stringResource(R.string.analysis_hours_value, futureHours))
                }
            }
            Spacer(Modifier.height(12.dp))
            PieChartCard(stringResource(R.string.analysis_types_title), typeSlices)
            Spacer(Modifier.height(12.dp))
            PieChartCard(stringResource(R.string.analysis_locations_title), locationSlices)
        }
    }

    if (datePickerTarget != null) {
        val target = datePickerTarget!!
        val initialDate = if (target == "from") fromDate else toDate
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialDate?.let(::isoDateToUtcMillis))
        DatePickerDialog(
            onDismissRequest = { datePickerTarget = null },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val value = formatUtcMillis(millis)
                        if (target == "from") fromInput = isoToDisplay(value) else toInput = isoToDisplay(value)
                    }
                    datePickerTarget = null
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { datePickerTarget = null }) { Text(stringResource(R.string.action_close)) }
            }
        ) { DatePicker(state = pickerState) }
    }
}

@Composable
private fun DateInputField(label: String, value: String, onValueChange: (String) -> Unit, onCalendarClick: () -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(stringResource(R.string.analysis_date_placeholder)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        trailingIcon = {
            IconButton(onClick = onCalendarClick) {
                Icon(Icons.Default.CalendarMonth, contentDescription = stringResource(R.string.analysis_pick_date))
            }
        }
    )
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun PieChartCard(title: String, slices: List<PieSlice>) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            if (slices.isEmpty()) {
                Text(stringResource(R.string.analysis_no_completed), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(Modifier.size(132.dp)) {
                        val total = slices.sumOf { it.count }.toFloat()
                        var start = -90f
                        slices.forEach { slice ->
                            val sweep = 360f * slice.count / total
                            drawArc(slice.color, start, sweep, useCenter = true)
                            start += sweep
                        }
                    }
                    Spacer(Modifier.size(16.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        slices.forEach { slice ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(Modifier.size(10.dp)) { drawCircle(slice.color) }
                                Spacer(Modifier.size(7.dp))
                                Text(
                                    stringResource(R.string.analysis_legend_item, slice.label, slice.count, slice.count * 100 / slices.sumOf { it.count }),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseInputDate(value: String): String? {
    if (value.length != 10) return null
    val parser = SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("Europe/Moscow")
    }
    val date = runCatching { parser.parse(value) }.getOrNull() ?: return null
    return SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
        timeZone = TimeZone.getTimeZone("Europe/Moscow")
    }.format(date)
}

private fun formatDateInput(raw: String): String {
    val digits = raw.filter(Char::isDigit).take(8)
    return buildString {
        digits.forEachIndexed { index, char ->
            if (index == 2 || index == 4) append('.')
            append(char)
        }
    }
}

private fun TrainResponse.isoDateOrNull(): String? = date.take(10).takeIf { value ->
    value.length == 10 && runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("Europe/Moscow")
        }.parse(value)
    }.getOrNull() != null
}

private fun formatIsoDate(date: Date): String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
    timeZone = TimeZone.getTimeZone("Europe/Moscow")
}.format(date)

private fun isoDateToUtcMillis(date: String): Long? = runCatching {
    val parts = date.split('-').map { it.toInt() }
    Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.ROOT).apply {
        clear()
        set(parts[0], parts[1] - 1, parts[2], 0, 0, 0)
    }.timeInMillis
}.getOrNull()

private fun formatUtcMillis(millis: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}.format(Date(millis))

private fun isoToDisplay(date: String): String = date.split('-').let { "${it[2]}.${it[1]}.${it[0]}" }
