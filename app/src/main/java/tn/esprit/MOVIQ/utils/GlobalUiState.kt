package tn.esprit.MOVIQ.utils

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object GlobalUiState {
    private val _hasServerError = MutableStateFlow(false)
    val hasServerError = _hasServerError.asStateFlow()

    fun setServerError(hasError: Boolean) {
        _hasServerError.value = hasError
    }
}
