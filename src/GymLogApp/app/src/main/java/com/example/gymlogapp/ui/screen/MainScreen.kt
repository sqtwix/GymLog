package com.example.gymlogapp.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    authRepository: AuthRepository,
    workoutRepository: WorkoutRepository
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var trains by remember { mutableStateOf<List<TrainResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showDialog by remember { mutableStateOf(false) }
    var selectedDateStr by remember { mutableStateOf<String?>(null) }
    var currentTrain by remember { mutableStateOf<TrainResponse?>(null) }
    var workoutTypes by remember { mutableStateOf<List<WorkoutTypeOption>>(emptyList()) }
    var workoutLocations by remember { mutableStateOf<List<WorkoutLocationOption>>(emptyList()) }
    var areCatalogsLoaded by remember { mutableStateOf(false) }
    var isCatalogLoading by remember { mutableStateOf(false) }
    var isSavingWorkout by remember { mutableStateOf(false) }
    var catalogErrorMessage by remember { mutableStateOf("") }

    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val datePickerState = rememberDatePickerState()

    LaunchedEffect(Unit) {
        try {
            trains = workoutRepository.getWorkouts()
        } catch (e: CancellationException) {
            throw e
        } catch (e: ClientRequestException) {
            if (e.response.status.value == 401 || e.response.status.value == 403) {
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
                areCatalogsLoaded = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: ClientRequestException) {
                if (e.response.status.value == 401 || e.response.status.value == 403) {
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
                Text(
                    text = stringResource(R.string.greeting, username),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )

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

        Card(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            DatePicker(
                modifier = Modifier.height(480.dp),
                state = datePickerState,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    subheadContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        Spacer(Modifier.height(16.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            onClick = {
                val millis = datePickerState.selectedDateMillis ?: return@Button
                val date = Date(millis)
                val dateStr = dateFormat.format(date)

                selectedDateStr = dateStr
                currentTrain = trains.find { it.date.startsWith(dateStr) }
                showDialog = true
            }
        ) {
            Text(stringResource(R.string.action_open_workout))
        }
    }

    if (showDialog && selectedDateStr != null) {

        val dateStr = selectedDateStr!!

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.workout_date_title, dateStr)) },
            confirmButton = {},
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
                    }
                } else {

                    var selectedType by remember(dateStr) { mutableStateOf<WorkoutTypeOption?>(null) }
                    var selectedLocation by remember(dateStr) { mutableStateOf<WorkoutLocationOption?>(null) }
                    var typeMenuExpanded by remember { mutableStateOf(false) }
                    var locationMenuExpanded by remember { mutableStateOf(false) }
                    var durationStr by remember { mutableStateOf("") }
                    var description by remember { mutableStateOf("") }
                    var attemptedSave by remember { mutableStateOf(false) }
                    val duration = durationStr.toIntOrNull()
                    val durationInvalid = duration == null || duration !in 5..400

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
                                if (workoutTypeId == null || workoutDuration == null || workoutDuration !in 5..400) {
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
                                                date = "${dateStr}T00:00:00",
                                                durationInMinutes = workoutDuration
                                            )
                                        )
                                        trains = workoutRepository.getWorkouts()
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
