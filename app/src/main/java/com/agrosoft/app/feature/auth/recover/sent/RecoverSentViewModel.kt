package com.agrosoft.app.feature.auth.recover.sent

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.agrosoft.app.core.navigation.AppRoutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RecoverSentViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RecoverSentUiState(email = savedStateHandle[AppRoutes.ARG_EMAIL] ?: "")
    )
    val uiState: StateFlow<RecoverSentUiState> = _uiState.asStateFlow()
}
