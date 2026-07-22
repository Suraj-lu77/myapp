package com.timemate.ai.feature.ai

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.timemate.ai.ui.components.TimeMatePlaceholderScreen

@Composable
fun AiPlaceholderRoute(
    viewModel: AiViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AiPlaceholderScreen(uiState = uiState)
}

@Composable
fun AiPlaceholderScreen(uiState: AiUiState) {
    TimeMatePlaceholderScreen(
        title = uiState.title,
        message = uiState.message,
        icon = Icons.Outlined.AutoAwesome,
    )
}
