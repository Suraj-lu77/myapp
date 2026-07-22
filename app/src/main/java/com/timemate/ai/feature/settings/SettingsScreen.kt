package com.timemate.ai.feature.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.timemate.ai.ui.components.TimeMatePlaceholderScreen

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(uiState = uiState)
}

@Composable
fun SettingsScreen(uiState: SettingsUiState) {
    TimeMatePlaceholderScreen(
        title = uiState.title,
        message = uiState.message,
        icon = Icons.Outlined.Settings,
    )
}
