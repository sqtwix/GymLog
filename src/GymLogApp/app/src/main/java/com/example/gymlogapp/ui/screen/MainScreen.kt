package com.example.gymlogapp.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.gymlogapp.R
import com.example.gymlogapp.repository.AuthRepository
import com.example.gymlogapp.repository.WorkoutRepository
import com.example.gymlogapp.repository.TipRepository
import com.example.gymlogapp.model.CreateTrainRequest
import com.example.gymlogapp.model.TrainResponse
import com.example.gymlogapp.model.WorkoutLocationOption
import com.example.gymlogapp.model.WorkoutTypeOption
import com.example.gymlogapp.utils.getErrorMessage
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.ContextCompat
import com.example.gymlogapp.notification.WorkoutReminderScheduler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    authRepository: AuthRepository,
    workoutRepository: WorkoutRepository,
    tipRepository: TipRepository
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    var trains by remember { mutableStateOf<List<TrainResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var isDeletingWorkout by remember { mutableStateOf(false) }
    var showAdviceDialog by remember { mutableStateOf(false) }
    var selectedDateStr by remember { mutableStateOf<String?>(null) }
    var currentTrain by remember { mutableStateOf<TrainResponse?>(null) }
    var workoutTypes by remember { mutableStateOf<List<WorkoutTypeOption>>(emptyList()) }
    var workoutLocations by remember { mutableStateOf<List<WorkoutLocationOption>>(emptyList()) }
    var areCatalogsLoaded by remember { mutableStateOf(false) }
    var isCatalogLoading by remember { mutableStateOf(false) }
    var isSavingWorkout by remember { mutableStateOf(false) }
    var catalogErrorMessage by remember { mutableStateOf("") }
    var calendarSelectedDate by remember { mutableStateOf<String?>(null) }

    val workoutDates = remember(trains) {
        trains.mapNotNull { train ->
            train.date.take(10).takeIf { it.length == 10 }
        }.toSet()
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(Unit) {
        try {
            val loadedWorkouts = workoutRepository.getWorkouts()
            trains = loadedWorkouts
            WorkoutReminderScheduler.schedule(context, loadedWorkouts)
        } catch (e: CancellationException) {
            throw e
        } catch (e: ClientRequestException) {
            if (e.response.status.value == 401) {
                authRepository.logout()
                navController.navigate("login") {
                    popUpTo("main") { inclusive = true }
                    launchSingleTop = true
                }
            } else {
                Toast.makeText(context, getErrorMessage(context, e), Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, getErrorMessage(context, e), Toast.LENGTH_LONG).show()
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(showDialog, currentTrain, areCatalogsLoaded) {
        if (showDialog && currentTrain == null && !areCatalogsLoaded) {
            isCatalogLoading = true
            catalogErrorMessage = ""
            try {
                workoutTypes = workoutRepository.getWorkoutTypes()
                workoutLocations = workoutRepository.getWorkoutLocations()
                    .distinctBy { it.location.trim().lowercase(Locale.ROOT) }
                areCatalogsLoaded = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: ClientRequestException) {
                if (e.response.status.value == 401) {
                    authRepository.logout()
                    navController.navigate("login") {
                        popUpTo("main") { inclusive = true }
                        launchSingleTop = true
                    }
                } else {
                    catalogErrorMessage = getErrorMessage(context, e)
                }
            } catch (e: Exception) {
                catalogErrorMessage = getErrorMessage(context, e)
            } finally {
                isCatalogLoading = false
            }
        }
    }

    val username = authRepository.getUsername()
        ?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.placeholder_user_name)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        Surface(
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { navController.navigate("account") },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = stringResource(R.string.account_title),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = username,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }

                IconButton(onClick = { showAdviceDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = stringResource(R.string.advice_title),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedButton(
                    onClick = {
                        authRepository.logout()
                        navController.navigate("login") {
                            popUpTo("main") { inclusive = true }
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_logout))
                }

            }
        }

        if (isLoading) {
            Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Column
        }

        WorkoutCalendar(
            selectedDate = calendarSelectedDate,
            workoutDates = workoutDates,
            onDateSelected = { date ->
                calendarSelectedDate = date
                val workout = trains.find { it.date.startsWith(date) }
                if (workout != null) {
                    selectedDateStr = date
                    currentTrain = workout
                    showDialog = true
                }
            },
            modifier = Modifier
                .padding(top = 12.dp)
                .padding(horizontal = 14.dp)
                .fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            enabled = calendarSelectedDate != null,
            onClick = {
                val dateStr = calendarSelectedDate ?: return@Button

                selectedDateStr = dateStr
                currentTrain = trains.find { it.date.startsWith(dateStr) }
                showDialog = true
            }
        ) {
            Text(stringResource(R.string.action_open_workout))
        }
    }

    if (showAdviceDialog) {
        AdviceDialog(
            tipRepository = tipRepository,
            onDismiss = { showAdviceDialog = false }
        )
    }

    if (showDialog && selectedDateStr != null) {

        val dateStr = selectedDateStr!!

        AlertDialog(
            onDismissRequest = { if (!showDeleteConfirmation) showDialog = false },
            title = { Text(stringResource(R.string.workout_date_title, dateStr)) },
            confirmButton = {
                if (currentTrain != null) {
                    TextButton(onClick = { showDeleteConfirmation = true }) {
                        Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.action_close))
                }
            },
            text = {
                if (currentTrain != null) {
                    Column {
                        Text(stringResource(R.string.workout_type_detail, currentTrain!!.type))
                        Text(stringResource(R.string.workout_duration_detail, currentTrain!!.durationInMinutes))
                        if (currentTrain!!.location != null) {
                            Text(stringResource(R.string.workout_location_detail, currentTrain!!.location!!))
                        }
                        if (currentTrain!!.description != null) {
                            Text(currentTrain!!.description!!)
                        }
                        val today = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
                            timeZone = TimeZone.getTimeZone("Europe/Moscow")
                        }.format(Date())
                        if (currentTrain!!.date.take(10) == today && !currentTrain!!.completed) {
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val workout = currentTrain ?: return@Button
                                    scope.launch {
                                        try {
                                            val completedWorkout = workoutRepository.completeWorkout(workout.id)
                                            trains = trains.map { if (it.id == completedWorkout.id) completedWorkout else it }
                                            WorkoutReminderScheduler.schedule(context, trains)
                                            currentTrain = completedWorkout
                                            Toast.makeText(context, context.getString(R.string.workout_completed), Toast.LENGTH_LONG).show()
                                        } catch (e: CancellationException) {
                                            throw e
                                        } catch (e: Exception) {
                                            Toast.makeText(context, getErrorMessage(context, e), Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(stringResource(R.string.action_complete_workout))
                            }
                        } else if (currentTrain!!.completed) {
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.workout_already_completed), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else {

                    var selectedType by remember(dateStr) { mutableStateOf<WorkoutTypeOption?>(null) }
                    var selectedLocation by remember(dateStr) { mutableStateOf<WorkoutLocationOption?>(null) }
                    var typeMenuExpanded by remember { mutableStateOf(false) }
                    var locationMenuExpanded by remember { mutableStateOf(false) }
                    var durationStr by remember { mutableStateOf("") }
                    var timeStr by remember { mutableStateOf("09:00") }
                    var reminderHoursStr by remember { mutableStateOf("2") }
                    var description by remember { mutableStateOf("") }
                    var attemptedSave by remember { mutableStateOf(false) }
                    val duration = durationStr.toIntOrNull()
                    val durationInvalid = duration == null || duration !in 5..400
                    val reminderHours = reminderHoursStr.toIntOrNull()
                    val timeValid = Regex("(?:[01]\\d|2[0-3]):[0-5]\\d").matches(timeStr)
                    val reminderInvalid = reminderHours == null || reminderHours !in 0..168

                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        if (isCatalogLoading) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        }
                        if (catalogErrorMessage.isNotEmpty()) {
                            Text(
                                text = catalogErrorMessage,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        ExposedDropdownMenuBox(
                            expanded = typeMenuExpanded,
                            onExpandedChange = { typeMenuExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedType?.let { workoutTypeLabel(it.type) }.orEmpty(),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.workout_type_label)) },
                                placeholder = { Text(stringResource(R.string.workout_type_placeholder)) },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                isError = attemptedSave && selectedType == null
                            )
                            ExposedDropdownMenu(
                                expanded = typeMenuExpanded,
                                onDismissRequest = { typeMenuExpanded = false }
                            ) {
                                if (workoutTypes.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.workout_types_empty)) },
                                        onClick = {},
                                        enabled = false
                                    )
                                } else {
                                    workoutTypes.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(workoutTypeLabel(option.type)) },
                                            onClick = {
                                                selectedType = option
                                                typeMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        ExposedDropdownMenuBox(
                            expanded = locationMenuExpanded,
                            onExpandedChange = { locationMenuExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedLocation?.let { workoutLocationLabel(it.location) }
                                    ?: stringResource(R.string.workout_location_unselected),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.workout_location_label)) },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = locationMenuExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = locationMenuExpanded,
                                onDismissRequest = { locationMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.workout_location_unselected)) },
                                    onClick = {
                                        selectedLocation = null
                                        locationMenuExpanded = false
                                    }
                                )
                                workoutLocations.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(workoutLocationLabel(option.location)) },
                                        onClick = {
                                            selectedLocation = option
                                            locationMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = durationStr,
                            onValueChange = { durationStr = it.filter(Char::isDigit).take(3) },
                            label = { Text(stringResource(R.string.workout_duration_label)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = (durationStr.isNotEmpty() || attemptedSave) && durationInvalid,
                            supportingText = {
                                if ((durationStr.isNotEmpty() || attemptedSave) && durationInvalid) {
                                    Text(stringResource(R.string.workout_duration_range_error))
                                }
                            }
                        )

                        OutlinedTextField(
                            value = timeStr,
                            onValueChange = { input ->
                                timeStr = input.filter { it.isDigit() || it == ':' }.take(5)
                            },
                            label = { Text(stringResource(R.string.workout_time_label)) },
                            placeholder = { Text("HH:mm") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                            isError = attemptedSave && !timeValid,
                            supportingText = {
                                if (attemptedSave && !timeValid) Text(stringResource(R.string.workout_time_error))
                            }
                        )

                        OutlinedTextField(
                            value = reminderHoursStr,
                            onValueChange = { reminderHoursStr = it.filter(Char::isDigit).take(3) },
                            label = { Text(stringResource(R.string.workout_reminder_hours_label)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = attemptedSave && reminderInvalid,
                            supportingText = {
                                if (attemptedSave && reminderInvalid) Text(stringResource(R.string.workout_reminder_hours_error))
                            }
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text(stringResource(R.string.workout_description_label)) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(16.dp))

                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isCatalogLoading && !isSavingWorkout,
                            onClick = {
                                attemptedSave = true
                                val workoutTypeId = selectedType?.id
                                val workoutDuration = durationStr.toIntOrNull()
                                if (workoutTypeId == null || workoutDuration == null || workoutDuration !in 5..400 ||
                                    !timeValid || reminderHours == null || reminderHours !in 0..168) {
                                    Toast.makeText(context, R.string.workout_validation_error, Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                scope.launch {
                                    isSavingWorkout = true
                                    try {
                                        workoutRepository.createWorkout(
                                            CreateTrainRequest(
                                                type_id = workoutTypeId,
                                                location_id = selectedLocation?.id,
                                                description = description,
                                                date = "${dateStr}T${timeStr}:00",
                                                durationInMinutes = workoutDuration,
                                                reminderHours = reminderHours
                                            )
                                        )
                                        val updatedWorkouts = workoutRepository.getWorkouts()
                                        trains = updatedWorkouts
                                        WorkoutReminderScheduler.schedule(context, updatedWorkouts)
                                        Toast.makeText(context, R.string.workout_saved, Toast.LENGTH_SHORT).show()
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: Exception) {
                                        Toast.makeText(context, getErrorMessage(context, e), Toast.LENGTH_LONG).show()
                                    } finally {
                                        isSavingWorkout = false
                                        showDialog = false
                                    }
                                }
                            }
                        ) {
                            Text(stringResource(R.string.action_save))
                        }
                    }
                }
            }
        )
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingWorkout) showDeleteConfirmation = false },
            title = { Text(stringResource(R.string.confirm_delete_workout_title)) },
            text = { Text(stringResource(R.string.confirm_delete_workout_message)) },
            confirmButton = {
                TextButton(
                    enabled = !isDeletingWorkout,
                    onClick = {
                        val workout = currentTrain ?: return@TextButton
                        scope.launch {
                            isDeletingWorkout = true
                            try {
                                workoutRepository.deleteWorkout(workout.id)
                                WorkoutReminderScheduler.cancel(context, workout.id)
                                trains = trains.filterNot { it.id == workout.id }
                                WorkoutReminderScheduler.schedule(context, trains)
                                currentTrain = null
                                showDeleteConfirmation = false
                                showDialog = false
                                selectedDateStr = null
                                Toast.makeText(context, R.string.workout_deleted, Toast.LENGTH_SHORT).show()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Toast.makeText(context, getErrorMessage(context, e), Toast.LENGTH_LONG).show()
                            } finally {
                                isDeletingWorkout = false
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingWorkout,
                    onClick = { showDeleteConfirmation = false }
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun WorkoutCalendar(
    selectedDate: String?,
    workoutDates: Set<String>,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = Locale.getDefault()
    val today = Calendar.getInstance(locale)
    var displayedYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    val firstDayOfWeek = Calendar.getInstance(locale).firstDayOfWeek
    val todayString = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())

    val monthCalendar = Calendar.getInstance(locale).apply {
        clear()
        set(displayedYear, displayedMonth, 1)
    }
    val monthTitle = SimpleDateFormat("LLLL yyyy", locale).format(monthCalendar.time)
    val monthDays = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val leadingDays = (monthCalendar.get(Calendar.DAY_OF_WEEK) - firstDayOfWeek + 7) % 7

    val weekdayLabels = remember(locale, firstDayOfWeek) {
        val labels = java.text.DateFormatSymbols.getInstance(locale).shortWeekdays
        (0 until 7).map { offset ->
            val weekday = (firstDayOfWeek - 1 + offset) % 7 + 1
            labels[weekday].replaceFirstChar { it.titlecase(locale) }
        }
    }
    val calendarCells = remember(displayedYear, displayedMonth, leadingDays, monthDays) {
        buildList<Int?> {
            repeat(leadingDays) { add(null) }
            addAll((1..monthDays).map { it })
            while (size % 7 != 0) add(null)
        }
    }

    fun moveMonth(amount: Int) {
        val movedMonth = Calendar.getInstance(locale).apply {
            clear()
            set(displayedYear, displayedMonth, 1)
            add(Calendar.MONTH, amount)
        }
        displayedYear = movedMonth.get(Calendar.YEAR)
        displayedMonth = movedMonth.get(Calendar.MONTH)
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { moveMonth(-1) }) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = stringResource(R.string.calendar_previous_month)
                    )
                }
                Text(
                    text = monthTitle.replaceFirstChar { it.titlecase(locale) },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = { moveMonth(1) }) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = stringResource(R.string.calendar_next_month)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayLabels.forEach { label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f).height(32.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            calendarCells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        if (day == null) {
                            Spacer(Modifier.weight(1f).height(48.dp).padding(2.dp))
                        } else {
                            val date = "%04d-%02d-%02d".format(
                                Locale.ROOT,
                                displayedYear,
                                displayedMonth + 1,
                                day
                            )
                            val isPastDate = date < todayString
                            val isToday = date == todayString
                            val hasWorkout = date in workoutDates
                            val hasUpcomingWorkout = date > todayString && hasWorkout
                            val isSelected = date == selectedDate
                            val dayColor = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                hasUpcomingWorkout -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val textColor = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                isPastDate -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                hasUpcomingWorkout -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Surface(
                                onClick = { onDateSelected(date) },
                                enabled = !isPastDate,
                                modifier = Modifier.weight(1f).height(48.dp).padding(2.dp),
                                shape = CircleShape,
                                color = dayColor,
                                border = if (isToday && !isSelected) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                }
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.toString(),
                                        color = textColor,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (hasWorkout) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 4.dp)
                                                .size(4.dp)
                                                .background(
                                                    color = if (isSelected) {
                                                        MaterialTheme.colorScheme.onPrimary
                                                    } else {
                                                        MaterialTheme.colorScheme.primary
                                                    },
                                                    shape = CircleShape
                                                )
                                        )
                                    }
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
private fun workoutTypeLabel(type: String): String = when (type.trim().lowercase(Locale.ROOT)) {
    "strength" -> stringResource(R.string.workout_type_strength)
    "stretching" -> stringResource(R.string.workout_type_stretching)
    "jogging" -> stringResource(R.string.workout_type_jogging)
    "fitness" -> stringResource(R.string.workout_type_fitness)
    "yoga" -> stringResource(R.string.workout_type_yoga)
    "cardio" -> stringResource(R.string.workout_type_cardio)
    else -> type
}

@Composable
private fun workoutLocationLabel(location: String): String = when (location.trim().lowercase(Locale.ROOT)) {
    "home" -> stringResource(R.string.workout_location_home)
    "gym" -> stringResource(R.string.workout_location_gym)
    "outside" -> stringResource(R.string.workout_location_outside)
    else -> location
}
