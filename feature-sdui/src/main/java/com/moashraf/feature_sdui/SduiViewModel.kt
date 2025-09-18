package com.moashraf.feature_sdui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moashraf.core.model.Action
import com.moashraf.core.model.SduiEnvelope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SduiUiState {
    data object Loading : SduiUiState
    data class Error(val message: String) : SduiUiState
    data class Success(val envelope: SduiEnvelope) : SduiUiState
}

@HiltViewModel
class SduiViewModel @Inject constructor(
    private val repository: SduiRepositoryExt
) : ViewModel() {

    private val _uiState = MutableStateFlow<SduiUiState>(SduiUiState.Loading)
    val uiState: StateFlow<SduiUiState> = _uiState.asStateFlow()

    fun load(screenId: String) {
        _uiState.value = SduiUiState.Loading
        viewModelScope.launch {
            repository.getScreen(screenId).collect { result ->
                _uiState.value = result.fold(
                    onSuccess = { SduiUiState.Success(it) },
                    onFailure = { SduiUiState.Error(it.message ?: "Unknown error") }
                )
            }
        }
    }

    fun onAction(action: Action) {
        // TODO: Implement action handling (navigation, submit). For now, NO-OP.
    }
} 