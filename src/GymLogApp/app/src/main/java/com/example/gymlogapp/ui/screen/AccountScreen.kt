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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.gymlogapp.R
import com.example.gymlogapp.model.UserProfileResponse
import com.example.gymlogapp.repository.AuthRepository
import com.example.gymlogapp.utils.getErrorMessage
import kotlinx.coroutines.CancellationException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(authRepository: AuthRepository, onBack: () -> Unit) {
    val context = LocalContext.current
    var profile by remember { mutableStateOf<UserProfileResponse?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(authRepository) {
        try {
            profile = authRepository.getCurrentProfile()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = getErrorMessage(context, e)
        } finally {
            loading = false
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            when {
                loading -> Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                    horizontalArrangement = Arrangement.Center
                ) { CircularProgressIndicator() }
                error != null -> Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                profile != null -> {
                    AccountRow(stringResource(R.string.account_name), profile!!.username)
                    AccountRow(
                        stringResource(R.string.account_birth_date),
                        profile!!.birthDate?.take(10) ?: stringResource(R.string.account_not_specified)
                    )
                    AccountRow(stringResource(R.string.account_email), profile!!.email)
                    AccountRow(
                        stringResource(R.string.account_gender),
                        when (profile!!.gender?.uppercase()) {
                            "M" -> stringResource(R.string.gender_male)
                            "F" -> stringResource(R.string.gender_female)
                            else -> stringResource(R.string.account_not_specified)
                        }
                    )
                }
            }
        }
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
