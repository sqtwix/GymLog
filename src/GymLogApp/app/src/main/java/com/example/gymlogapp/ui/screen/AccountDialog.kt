package com.example.gymlogapp.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.gymlogapp.R
import com.example.gymlogapp.model.UserProfileResponse
import com.example.gymlogapp.repository.AuthRepository
import com.example.gymlogapp.utils.getErrorMessage
import kotlinx.coroutines.CancellationException

@Composable
fun AccountDialog(authRepository: AuthRepository, onDismiss: () -> Unit) {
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.account_title)) },
        text = {
            when {
                loading -> Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()
                }
                error != null -> Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                profile != null -> Column {
                    AccountRow(stringResource(R.string.account_name), profile!!.username)
                    Spacer(Modifier.height(10.dp))
                    AccountRow(
                        stringResource(R.string.account_birth_date),
                        profile!!.birthDate?.take(10) ?: stringResource(R.string.account_not_specified)
                    )
                    Spacer(Modifier.height(10.dp))
                    AccountRow(stringResource(R.string.account_email), profile!!.email)
                    Spacer(Modifier.height(10.dp))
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
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )
}

@Composable
private fun AccountRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
    }
}
