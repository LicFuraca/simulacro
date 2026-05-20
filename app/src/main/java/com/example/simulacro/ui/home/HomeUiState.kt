package com.example.simulacro.ui.home

import com.example.simulacro.domain.model.Quote

data class HomeUiState(
    val quotes: List<Quote> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
