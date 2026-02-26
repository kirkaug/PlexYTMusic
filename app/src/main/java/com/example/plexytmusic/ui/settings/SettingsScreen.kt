package com.example.plexytmusic.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Plex section ────────────────────────────────────────────────────
            Text("Plex Server", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = uiState.plexBaseUrl,
                onValueChange = viewModel::onPlexUrlChange,
                label = { Text("Server URL") },
                placeholder = { Text("http://192.168.1.10:32400") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )

            var showToken by remember { mutableStateOf(false) }
            OutlinedTextField(
                value = uiState.plexToken,
                onValueChange = viewModel::onPlexTokenChange,
                label = { Text("X-Plex-Token") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showToken = !showToken }) {
                        Icon(
                            if (showToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showToken) "Hide token" else "Show token",
                        )
                    }
                },
            )

            Text(
                text = "Find your token at: plex.tv/claim or in your Plex server logs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )

            Button(
                onClick = viewModel::savePlexConfig,
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.plexBaseUrl.isNotBlank() && uiState.plexToken.isNotBlank(),
            ) {
                Icon(Icons.Default.Check, null)
                Spacer(Modifier.width(8.dp))
                Text("Save Plex Settings")
            }

            if (uiState.saveSuccess) {
                Text(
                    text = "Settings saved!",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (uiState.error != null) {
                Text(
                    text = uiState.error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            HorizontalDivider()

            // ── YouTube Music note ────────────────────────────────────────────
            Text("YouTube Music", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "YouTube Music is available without login for search and playback via open-source stream extraction. " +
                    "Note: This uses reverse-engineered access and may be affected by YouTube API changes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }
    }
}
