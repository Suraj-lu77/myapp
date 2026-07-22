package com.timemate.ai.feature.home

import androidx.compose.runtime.Immutable

@Immutable
data class HomeUiState(
    val title: String = "Home",
    val message: String = "Your daily planning overview will appear here.",
)
