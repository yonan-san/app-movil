package com.agrosoft.app.feature.auth.verify

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.agrosoft.app.core.navigation.AppRoutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class VerifyViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _uiState = MutableStateFlow(
        VerifyUiState(maskedEmail = maskEmail(savedStateHandle[AppRoutes.ARG_EMAIL] ?: ""))
    )
    val uiState: StateFlow<VerifyUiState> = _uiState.asStateFlow()

    fun onCodeChange(code: String) {
        _uiState.update { it.copy(code = code) }
    }

    private fun maskEmail(email: String): String {
        val hidden = "•••••••"
        return if (email.contains('@')) hidden + "@" + email.substringAfterLast('@') else hidden + email.takeLast(4)
    }
}
