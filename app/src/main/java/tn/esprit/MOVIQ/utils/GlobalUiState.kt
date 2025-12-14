package tn.esprit.MOVIQ.utils

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow

object GlobalUiState {
    private val _hasServerError = MutableStateFlow(false)
    val hasServerError = _hasServerError.asStateFlow()

    fun setServerError(hasError: Boolean) {
        _hasServerError.value = hasError
    }

    private val _errorEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errorEvent: SharedFlow<String> = _errorEvent

    fun showTransientError(message: String) {
        _errorEvent.tryEmit(message)
    }
}
