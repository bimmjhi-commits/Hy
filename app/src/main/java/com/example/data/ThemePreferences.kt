package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

enum class PreviewTextSize(val fontSizeSp: Int, val lineHeightSp: Int) {
    SMALL(fontSizeSp = 15, lineHeightSp = 22),
    MEDIUM(fontSizeSp = 18, lineHeightSp = 25),
    LARGE(fontSizeSp = 22, lineHeightSp = 30),
}

data class CopyHistoryItem(
    val id: String,
    val text: String,
    val sourceLabel: String,
    val timestampMillis: Long,
)

class ThemePreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(readThemeMode())
    val themeModeFlow: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _previewTextSize = MutableStateFlow(readPreviewTextSize())
    val previewTextSizeFlow: StateFlow<PreviewTextSize> = _previewTextSize.asStateFlow()

    private val _favoriteStyleIds = MutableStateFlow(readFavoriteStyleIds())
    val favoriteStyleIdsFlow: StateFlow<Set<String>> = _favoriteStyleIds.asStateFlow()

    private val _copyHistory = MutableStateFlow(readCopyHistory())
    val copyHistoryFlow: StateFlow<List<CopyHistoryItem>> = _copyHistory.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(readNotificationsEnabled())
    val notificationsEnabledFlow: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit { putString(KEY_THEME_MODE, mode.name) }
        _themeMode.value = mode
    }

    fun setPreviewTextSize(size: PreviewTextSize) {
        prefs.edit { putString(KEY_PREVIEW_TEXT_SIZE, size.name) }
        _previewTextSize.value = size
    }

    fun toggleFavoriteStyle(styleId: String) {
        val updated = _favoriteStyleIds.value.toMutableSet()
        if (!updated.add(styleId)) {
            updated.remove(styleId)
        }
        prefs.edit { putStringSet(KEY_FAVORITE_STYLES, HashSet(updated)) }
        _favoriteStyleIds.value = updated
    }

    fun addHistoryItem(text: String, sourceLabel: String) {
        if (text.isBlank()) return
        val now = System.currentTimeMillis()
        val deduped = _copyHistory.value.filterNot { it.text == text && it.sourceLabel == sourceLabel }
        val newItem = CopyHistoryItem(
            id = "${now}_${text.hashCode()}",
            text = text,
            sourceLabel = sourceLabel,
            timestampMillis = now,
        )
        val updated = (listOf(newItem) + deduped).take(MAX_HISTORY_ITEMS)
        saveCopyHistory(updated)
        _copyHistory.value = updated
    }

    fun clearHistory() {
        prefs.edit { remove(KEY_COPY_HISTORY) }
        _copyHistory.value = emptyList()
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled) }
        _notificationsEnabled.value = enabled
    }

    fun consumeAndFlipNotificationMessageIndex(): Int {
        val current = prefs.getInt(KEY_NOTIFICATION_MSG_INDEX, 0).let { if (it == 1) 1 else 0 }
        val next = if (current == 0) 1 else 0
        prefs.edit { putInt(KEY_NOTIFICATION_MSG_INDEX, next) }
        return current
    }

    fun getNextNotificationAtMillis(): Long {
        return prefs.getLong(KEY_NEXT_NOTIFICATION_AT, 0L)
    }

    fun setNextNotificationAtMillis(timestampMillis: Long) {
        prefs.edit { putLong(KEY_NEXT_NOTIFICATION_AT, timestampMillis) }
    }

    fun clearNextNotificationAtMillis() {
        prefs.edit { remove(KEY_NEXT_NOTIFICATION_AT) }
    }

    private fun readNotificationsEnabled(): Boolean {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
    }

    private fun readThemeMode(): AppThemeMode {
        return when (prefs.getString(KEY_THEME_MODE, null)) {
            AppThemeMode.DARK_SOFT.name -> AppThemeMode.DARK_SOFT
            else -> AppThemeMode.LIGHT_SOFT
        }
    }

    private fun readPreviewTextSize(): PreviewTextSize {
        return when (prefs.getString(KEY_PREVIEW_TEXT_SIZE, null)) {
            PreviewTextSize.SMALL.name -> PreviewTextSize.SMALL
            PreviewTextSize.LARGE.name -> PreviewTextSize.LARGE
            else -> PreviewTextSize.MEDIUM
        }
    }

    private fun readFavoriteStyleIds(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITE_STYLES, emptySet())?.toSet() ?: emptySet()
    }

    private fun readCopyHistory(): List<CopyHistoryItem> {
        val raw = prefs.getString(KEY_COPY_HISTORY, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val text = obj.optString("text", "")
                    if (text.isNotEmpty()) {
                        add(
                            CopyHistoryItem(
                                id = obj.optString("id", "${i}_${text.hashCode()}"),
                                text = text,
                                sourceLabel = obj.optString("sourceLabel", ""),
                                timestampMillis = obj.optLong("timestampMillis", 0L),
                            ),
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCopyHistory(items: List<CopyHistoryItem>) {
        val array = JSONArray()
        for (item in items) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("text", item.text)
                put("sourceLabel", item.sourceLabel)
                put("timestampMillis", item.timestampMillis)
            }
            array.put(obj)
        }
        prefs.edit { putString(KEY_COPY_HISTORY, array.toString()) }
    }

    companion object {
        private const val PREFS_NAME = "stylishtext_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_PREVIEW_TEXT_SIZE = "preview_text_size"
        private const val KEY_FAVORITE_STYLES = "favorite_style_ids"
        private const val KEY_COPY_HISTORY = "copy_history_json"
        private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        private const val KEY_NOTIFICATION_MSG_INDEX = "notification_message_index"
        private const val KEY_NEXT_NOTIFICATION_AT = "next_notification_at_millis"
        private const val MAX_HISTORY_ITEMS = 50
    }
}
