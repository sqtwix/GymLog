package com.example.gymlogapp.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymlogapp.R
import com.example.gymlogapp.model.UserProfileResponse
import com.example.gymlogapp.repository.AuthRepository
import com.example.gymlogapp.utils.getErrorMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(authRepository: AuthRepository, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var profile by remember { mutableStateOf<UserProfileResponse?>(null) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(authRepository) {
        try {
            profile = authRepository.getCurrentProfile()
            profile?.let {
                username = it.username
                birthDate = it.birthDate?.take(10).orEmpty()
                gender = it.gender.orEmpty()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = getErrorMessage(context, e)
        } finally {
            loading = false
        }
    }

    fun saveProfile() {
        val name = username.trim()
        if (name.isEmpty() || name.length > 255) {
            error = context.getString(R.string.account_invalid_name)
            return
        }
        val parsedDate = runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }.parse(birthDate)
        }.getOrNull()
        val dateText = parsedDate?.let {
            SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(it)
        }
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
        if (dateText != birthDate || dateText >= today) {
            error = context.getString(R.string.account_invalid_birth_date)
            return
        }
        if (gender != "M" && gender != "F") {
            error = context.getString(R.string.account_invalid_gender)
            return
        }

        saving = true
        error = null
        scope.launch {
            try {
                profile = authRepository.updateProfile(name, "${birthDate}T00:00:00", gender)
                editing = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = getErrorMessage(context, e)
            } finally {
                saving = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.account_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when {
                loading -> Row(Modifier.fillMaxWidth().padding(top = 32.dp), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
                profile == null -> error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                editing -> {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it; error = null },
                        label = { Text(stringResource(R.string.account_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = birthDate,
                        onValueChange = { birthDate = it; error = null },
                        label = { Text(stringResource(R.string.account_birth_date)) },
                        placeholder = { Text(stringResource(R.string.birth_date_placeholder)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(stringResource(R.string.account_gender), style = MaterialTheme.typography.labelLarge)
                    GenderChoice("M", stringResource(R.string.gender_male), gender) { gender = it; error = null }
                    GenderChoice("F", stringResource(R.string.gender_female), gender) { gender = it; error = null }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = ::saveProfile, enabled = !saving) {
                            if (saving) CircularProgressIndicator(Modifier.height(18.dp), strokeWidth = 2.dp)
                            else Text(stringResource(R.string.action_save))
                        }
                        OutlinedButton(onClick = {
                            profile?.let {
                                username = it.username
                                birthDate = it.birthDate?.take(10).orEmpty()
                                gender = it.gender.orEmpty()
                            }
                            error = null
                            editing = false
                        }, enabled = !saving) { Text(stringResource(R.string.action_cancel)) }
                    }
                }
                else -> {
                    val current = profile!!
                    AccountRow(stringResource(R.string.account_name), current.username)
                    AccountRow(stringResource(R.string.account_birth_date), current.birthDate?.take(10) ?: stringResource(R.string.account_not_specified))
                    AccountRow(stringResource(R.string.account_email), current.email)
                    AccountRow(stringResource(R.string.account_gender), when (current.gender?.uppercase()) {
                        "M" -> stringResource(R.string.gender_male)
                        "F" -> stringResource(R.string.gender_female)
                        else -> stringResource(R.string.account_not_specified)
                    })
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Button(onClick = { error = null; editing = true }) { Text(stringResource(R.string.action_edit)) }
                }
            }
        }
    }
}

@Composable
private fun GenderChoice(value: String, label: String, selected: String, onSelect: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected == value, onClick = { onSelect(value) })
        Text(label)
    }
}

@Composable
private fun AccountRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
    }
}
