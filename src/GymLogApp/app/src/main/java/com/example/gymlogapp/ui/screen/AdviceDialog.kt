package com.example.gymlogapp.ui.screen

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import com.example.gymlogapp.model.TipResponse
import com.example.gymlogapp.repository.TipRepository
import com.example.gymlogapp.utils.getErrorMessage
import kotlinx.coroutines.CancellationException
import java.util.Locale

@Composable
fun AdviceDialog(tipRepository: TipRepository, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val language = context.resources.configuration.locales.get(0)?.language
        ?.takeIf { it == "ru" || it == "en" }
        ?: Locale.getDefault().language.takeIf { it == "ru" || it == "en" }
        ?: "en"

    var tip by remember { mutableStateOf<TipResponse?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableStateOf(0) }

    LaunchedEffect(language, reloadKey) {
        loading = true
        error = null
        try {
            tip = tipRepository.getRandomTip(language)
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
        icon = { Icon(Icons.Default.Lightbulb, contentDescription = null) },
        title = {
            Text(
                stringResource(R.string.advice_title),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            when {
                loading -> Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.size(12.dp))
                    Text(stringResource(R.string.advice_loading))
                }
                error != null -> Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                tip != null -> Text(tip!!.text, style = MaterialTheme.typography.bodyLarge)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !loading,
                onClick = { reloadKey++ }
            ) {
                Text(stringResource(if (error == null) R.string.advice_next else R.string.action_retry))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )
}
