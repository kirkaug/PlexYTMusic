package com.example.plexytmusic.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plexytmusic.util.PlexConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val plexBaseUrl: String = "",
    val plexToken: String = "",
    val saveSuccess: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val plexConfig: PlexConfig,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            plexBaseUrl = plexConfig.baseUrl,
            plexToken = plexConfig.token,
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun onPlexUrlChange(url: String) {
        _uiState.value = _uiState.value.copy(plexBaseUrl = url, saveSuccess = false, error = null)
    }

    fun onPlexTokenChange(token: String) {
        _uiState.value = _uiState.value.copy(plexToken = token, saveSuccess = false, error = null)
    }

    fun savePlexConfig() {
        viewModelScope.launch {
            try {
                plexConfig.save(
                    baseUrl = _uiState.value.plexBaseUrl,
                    token = _uiState.value.plexToken,
                )
                _uiState.value = _uiState.value.copy(saveSuccess = true, error = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message, saveSuccess = false)
            }
        }
    }
}
