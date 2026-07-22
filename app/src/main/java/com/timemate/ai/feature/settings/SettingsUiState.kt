package com.timemate.ai.feature.settings

import androidx.compose.runtime.Immutable

@Immutable
data class SettingsUiState(
    val title: String = "Settings",
    val message: String = "Preferences are not set up yet.",
)
