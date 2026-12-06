package com.baverika.r_watch.ui.screens.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baverika.r_watch.data.config.AppConfig
import com.baverika.r_watch.data.repository.BackupRepository
import com.baverika.r_watch.data.repository.MediaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsUiState(
    val apiKey: String = "",
    val isApiKeyConfigured: Boolean = false,
    val exportedJson: String? = null,
    val isBackupBusy: Boolean = false,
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
        val trimmed = key.trim()
        AppConfig.setTmdbApiKey(context, trimmed)
        _uiState.value = _uiState.value.copy(
            apiKey = trimmed,
            isApiKeyConfigured = AppConfig.isTmdbConfigured(),
            messageToast = if (trimmed.isNotBlank()) "TMDB API Key saved." else "TMDB API Key cleared."
        )
    }

    fun exportData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBackupBusy = true)
            val json = backupRepository.exportDataJson()
            _uiState.value = _uiState.value.copy(
                exportedJson = json,
                isBackupBusy = false
            )
        }
    }

    fun clearExportedJson() {
        _uiState.value = _uiState.value.copy(exportedJson = null)
    }

    fun exportDataToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBackupBusy = true)
            val result = runCatching {
                val json = backupRepository.exportDataJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: throw IllegalStateException("Unable to open destination file.")
                }
            }
            _uiState.value = _uiState.value.copy(
                isBackupBusy = false,
                messageToast = result.fold(
                    onSuccess = { "Backup saved to .json file!" },
                    onFailure = { err -> "Save failed: ${err.message}" }
                )
            )
        }
    }

    fun importData(jsonString: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBackupBusy = true)
            val result = backupRepository.importDataJson(jsonString)
            _uiState.value = _uiState.value.copy(
                isBackupBusy = false,
                messageToast = result.fold(
                    onSuccess = { count -> "Successfully imported $count entries!" },
                    onFailure = { err -> "Import failed: ${err.message}" }
                )
            )
        }
    }

    fun importDataFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBackupBusy = true)
            val jsonResult = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: throw IllegalStateException("Unable to read selected file.")
                }
            }
            val result = jsonResult.fold(
                onSuccess = { json -> backupRepository.importDataJson(json) },
                onFailure = { err -> Result.failure(err) }
            )
            _uiState.value = _uiState.value.copy(
                isBackupBusy = false,
                messageToast = result.fold(
                    onSuccess = { count -> "Successfully imported $count entries from file!" },
                    onFailure = { err -> "Import failed: ${err.message}" }
                )
            )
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
