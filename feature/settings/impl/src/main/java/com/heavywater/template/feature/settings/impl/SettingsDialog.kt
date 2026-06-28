package com.virginactive.feature.settings.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.virginactive.core.model.DarkThemeConfig
import com.virginactive.core.model.UserData
import com.virginactive.core.designsystem.theme.supportsDynamicTheming

@Composable
fun SettingsDialog(
    onDismiss: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settingsUiState by viewModel.settingsUiState.collectAsStateWithLifecycle()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.feature_settings_impl_title)) },
        text = {
            when (val state = settingsUiState) {
                is SettingsUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                is SettingsUiState.Success -> {
                    SettingsContent(
                        userData = state.userData,
                        onDarkThemeConfigChange = viewModel::updateDarkThemeConfig,
                        onDynamicColorChange = viewModel::updateDynamicColor,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_button_ok)) }
        },
        dismissButton = {
            TextButton(
                onClick = viewModel::logout,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(stringResource(R.string.settings_button_logout))
            }
        },
    )
}

@Composable
private fun SettingsContent(
    userData: UserData,
    onDarkThemeConfigChange: (DarkThemeConfig) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.feature_settings_impl_dark_mode_preference), style = MaterialTheme.typography.titleSmall)
        listOf(
            DarkThemeConfig.FOLLOW_SYSTEM to stringResource(R.string.feature_settings_impl_dark_mode_config_system_default),
            DarkThemeConfig.LIGHT to stringResource(R.string.feature_settings_impl_dark_mode_config_light),
            DarkThemeConfig.DARK to stringResource(R.string.feature_settings_impl_dark_mode_config_dark),
        ).forEach { (config, label) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = userData.darkThemeConfig == config,
                        role = Role.RadioButton,
                        onClick = { onDarkThemeConfigChange(config) },
                    )
                    .padding(vertical = 4.dp),
            ) {
                RadioButton(
                    selected = userData.darkThemeConfig == config,
                    onClick = null,
                )
                Spacer(Modifier.width(8.dp))
                Text(label)
            }
        }

        if (supportsDynamicTheming()) {
            HorizontalDivider()
            Text(stringResource(R.string.feature_settings_impl_color_preference), style = MaterialTheme.typography.titleSmall)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.feature_settings_impl_dynamic_color_preference),
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = userData.useDynamicColor,
                    onCheckedChange = onDynamicColorChange,
                )
            }
        }
    }
}
