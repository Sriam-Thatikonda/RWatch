package com.baverika.r_watch.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baverika.r_watch.data.config.AppConfig
import com.baverika.r_watch.data.repository.BackupRepository
import com.baverika.r_watch.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val apiKey: String = "",
    val isApiKeyConfigured: Boolean = false,
    val exportedJson: String? = null,
    val messageToast: String? = null
)

class SettingsViewModel(
    private val backupRepository: BackupRepository,
    private val mediaRepository: MediaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        val currentKey = AppConfig.getTmdbApiKey()
        _uiState.value = SettingsUiState(
            apiKey = currentKey,
            isApiKeyConfigured = AppConfig.isTmdbConfigured()
        )
    }

    fun setApiKey(context: Context, key: String) {
        AppConfig.setTmdbApiKey(context, key)
        _uiState.value = _uiState.value.copy(
            apiKey = key,
            isApiKeyConfigured = AppConfig.isTmdbConfigured(),
            messageToast = "TMDB API Key updated."
        )
    }

    fun exportData() {
        viewModelScope.launch {
            val json = backupRepository.exportDataJson()
            _uiState.value = _uiState.value.copy(
                exportedJson = json,
                messageToast = "Backup JSON generated successfully!"
            )
        }
    }

    fun importData(jsonString: String) {
        viewModelScope.launch {
            val result = backupRepository.importDataJson(jsonString)
            result.onSuccess { count ->
                _uiState.value = _uiState.value.copy(
                    messageToast = "Successfully imported $count entries!"
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    messageToast = "Import failed: ${err.message}"
                )
            }
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            mediaRepository.clearSearchHistory()
            _uiState.value = _uiState.value.copy(messageToast = "Search history cleared.")
        }
    }

    fun clearToast() {
        _uiState.value = _uiState.value.copy(messageToast = null)
    }

    class Factory(
        private val backupRepository: BackupRepository,
        private val mediaRepository: MediaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(backupRepository, mediaRepository) as T
        }
    }
}
