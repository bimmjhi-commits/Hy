package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.CopyHistoryItem
import com.example.data.PreviewTextSize
import com.example.data.ThemePreferencesRepository
import com.example.domain.FontStyleItem
import com.example.domain.RepeatShape
import com.example.domain.UnicodeFontConverter
import com.example.domain.WordRepeaterEngine
import com.example.domain.WordRepeaterResult
import com.example.notifications.LocalReminderScheduler
import com.example.ui.theme.AppThemeMode
import com.example.update.AppUpdateChecker
import com.example.update.AppUpdateInfo
import com.example.update.UpdateCheckOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class StyleFontUiState(
    val inputText: String = "",
    val styles: List<FontStyleItem> = emptyList(),
)

data class WordRepeaterUiState(
    val wordInput: String = "",
    val limitInput: String = WordRepeaterEngine.DEFAULT_LIMIT.toString(),
    val selectedShape: RepeatShape = RepeatShape.NORMAL,
    val result: WordRepeaterResult = WordRepeaterResult("", 0, 0, 0),
)

class StylishTextViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = ThemePreferencesRepository(application.applicationContext)
    private val sampleText = application.getString(R.string.style_font_sample_text)

    val themeMode: StateFlow<AppThemeMode> = preferencesRepository.themeModeFlow
    val previewTextSize: StateFlow<PreviewTextSize> = preferencesRepository.previewTextSizeFlow
    val favoriteStyleIds: StateFlow<Set<String>> = preferencesRepository.favoriteStyleIdsFlow
    val copyHistory: StateFlow<List<CopyHistoryItem>> = preferencesRepository.copyHistoryFlow
    val notificationsEnabled: StateFlow<Boolean> = preferencesRepository.notificationsEnabledFlow

    private val _styleFontState = MutableStateFlow(
        StyleFontUiState(
            inputText = "",
            styles = UnicodeFontConverter.generateAllStyles(sampleText),
        ),
    )
    val styleFontState: StateFlow<StyleFontUiState> = _styleFontState.asStateFlow()

    private val _wordInput = MutableStateFlow("")
    private val _limitInput = MutableStateFlow(WordRepeaterEngine.DEFAULT_LIMIT.toString())
    private val _selectedShape = MutableStateFlow(RepeatShape.NORMAL)
    private val _repeaterResult = MutableStateFlow(WordRepeaterResult("", 0, 0, 0))

    val wordRepeaterState: StateFlow<WordRepeaterUiState> = combine(
        _wordInput,
        _limitInput,
        _selectedShape,
        _repeaterResult,
    ) { word, limitStr, shape, result ->
        WordRepeaterUiState(
            wordInput = word,
            limitInput = limitStr,
            selectedShape = shape,
            result = result,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WordRepeaterUiState(),
    )

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _updateInfo = MutableStateFlow<AppUpdateInfo?>(null)
    val updateInfo: StateFlow<AppUpdateInfo?> = _updateInfo.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private var toastJob: Job? = null
    private var repeatJob: Job? = null
    private var updateCheckJob: Job? = null

    init {
        checkForUpdate(manual = false)
    }

    fun onStyleInputChange(newText: String) {
        val effectiveText = newText.ifEmpty { sampleText }
        _styleFontState.value = StyleFontUiState(
            inputText = newText,
            styles = UnicodeFontConverter.generateAllStyles(effectiveText),
        )
    }

    fun onRepeaterWordChange(newWord: String) {
        _wordInput.value = newWord
    }

    fun onRepeaterLimitChange(newLimitRaw: String) {
        val digitsOnly = newLimitRaw.filter { it.isDigit() }.take(5)
        _limitInput.value = digitsOnly
    }

    fun onShapeSelected(shape: RepeatShape) {
        _selectedShape.value = shape
        if (_repeaterResult.value.output.isNotEmpty() && _wordInput.value.isNotEmpty()) {
            generateRepeatedOutput()
        }
    }

    fun generateRepeatedOutput(): Boolean {
        val text = _wordInput.value
        if (text.isEmpty()) {
            return false
        }
        val limit = (_limitInput.value.toIntOrNull() ?: WordRepeaterEngine.DEFAULT_LIMIT)
            .coerceIn(1, WordRepeaterEngine.MAX_REPEAT_COUNT)
        _limitInput.value = limit.toString()
        val shape = _selectedShape.value

        repeatJob?.cancel()
        repeatJob = viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                WordRepeaterEngine.repeatWithShape(
                    text = text,
                    limit = limit,
                    shape = shape,
                    newLine = true,
                )
            }
            _repeaterResult.value = result
        }
        return true
    }

    fun resetWordRepeater() {
        repeatJob?.cancel()
        _wordInput.value = ""
        _limitInput.value = WordRepeaterEngine.DEFAULT_LIMIT.toString()
        _repeaterResult.value = WordRepeaterResult("", 0, 0, 0)
    }

    fun setThemeMode(mode: AppThemeMode) {
        preferencesRepository.setThemeMode(mode)
    }

    fun setPreviewTextSize(size: PreviewTextSize) {
        preferencesRepository.setPreviewTextSize(size)
    }

    fun toggleFavoriteStyle(styleId: String) {
        preferencesRepository.toggleFavoriteStyle(styleId)
    }

    fun recordCopyHistory(text: String, sourceLabel: String) {
        preferencesRepository.addHistoryItem(text, sourceLabel)
    }

    fun clearCopyHistory() {
        preferencesRepository.clearHistory()
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        preferencesRepository.setNotificationsEnabled(enabled)
        if (enabled) {
            LocalReminderScheduler.scheduleNextFromNow(getApplication())
        } else {
            LocalReminderScheduler.cancelAll(getApplication())
        }
    }

    fun ensureNotificationScheduleIfEnabled() {
        LocalReminderScheduler.ensureScheduled(getApplication())
    }

    fun checkForUpdate(manual: Boolean) {
        updateCheckJob?.cancel()
        updateCheckJob = viewModelScope.launch {
            if (manual) {
                _isCheckingUpdate.value = true
            }
            val outcome = AppUpdateChecker.checkUpdate()
            _isCheckingUpdate.value = false
            when (outcome) {
                is UpdateCheckOutcome.Available -> {
                    _updateInfo.value = outcome.info
                }
                UpdateCheckOutcome.UpToDate -> {
                    if (manual) {
                        showToast(getApplication<Application>().getString(R.string.update_latest_toast))
                    }
                }
                UpdateCheckOutcome.Failed -> {
                    if (manual) {
                        showToast(getApplication<Application>().getString(R.string.update_offline_toast))
                    }
                }
            }
        }
    }

    fun dismissUpdateDialog() {
        if (_updateInfo.value?.forceUpdate != true) {
            _updateInfo.value = null
        }
    }

    fun showToast(message: String, durationMs: Long = 1800L) {
        toastJob?.cancel()
        _toastMessage.update { message }
        toastJob = viewModelScope.launch {
            delay(durationMs)
            _toastMessage.update { null }
        }
    }
}
