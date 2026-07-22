package com.timemate.ai.feature.calendar

import androidx.compose.runtime.Immutable

@Immutable
data class CalendarUiState(
    val title: String = "Calendar",
    val message: String = "Calendar planning will be added in a later phase.",
)
