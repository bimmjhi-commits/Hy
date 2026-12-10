package com.example.update

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersion: String,
    val apkSize: String,
    val changelogLines: List<String>,
    val apkUrl: String,
    val forceUpdate: Boolean,
)

sealed interface UpdateCheckOutcome {
    data class Available(val info: AppUpdateInfo) : UpdateCheckOutcome
    data object UpToDate : UpdateCheckOutcome
    data object Failed : UpdateCheckOutcome
}

object AppUpdateChecker {
    const val CURRENT_VERSION: String = BuildConfig.VERSION_NAME
    const val VERSION_JSON_URL: String =
        "https://raw.githubusercontent.com/bimmjhi-commits/Hy/main/version.json"

    suspend fun checkUpdate(
        versionUrl: String = VERSION_JSON_URL,
        currentVersion: String = CURRENT_VERSION,
    ): UpdateCheckOutcome = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val separator = if (versionUrl.contains('?')) '&' else '?'
            val noCacheUrl = "${versionUrl}${separator}t=${System.currentTimeMillis()}"
            connection = (URL(noCacheUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                useCaches = false
                defaultUseCaches = false
                setRequestProperty("Cache-Control", "no-store, no-cache, must-revalidate")
                setRequestProperty("Pragma", "no-cache")
            }

            if (connection.responseCode !in 200..299) {
                return@withContext UpdateCheckOutcome.Failed
            }

            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val info = parseVersionJson(body) ?: return@withContext UpdateCheckOutcome.Failed
            if (isNewerVersion(info.latestVersion, currentVersion) && info.apkUrl.isNotBlank()) {
                UpdateCheckOutcome.Available(info)
            } else {
                UpdateCheckOutcome.UpToDate
            }
        } catch (_: Exception) {
            UpdateCheckOutcome.Failed
        } finally {
            connection?.disconnect()
        }
    }

    fun parseVersionJson(rawJson: String): AppUpdateInfo? {
        val fields = parseFlatJsonObject(rawJson) ?: return null
        val latestVersion = fields["latest_version"]?.trim().orEmpty()
        if (latestVersion.isEmpty()) return null

        val apkSize = fields["apk_size"]?.trim().orEmpty()
        val apkUrl = fields["apk_url"]?.trim().orEmpty()
        val forceUpdate = fields["force_update"]?.trim()?.equals("true", ignoreCase = true) == true
        val changelogRaw = fields["changelog"].orEmpty()

        val lines = changelogRaw
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { line ->
                line.removePrefix("•")
                    .removePrefix("-")
                    .removePrefix("*")
                    .trim()
            }
            .filter { it.isNotEmpty() }

        return AppUpdateInfo(
            latestVersion = latestVersion,
            apkSize = apkSize,
            changelogLines = lines,
            apkUrl = apkUrl,
            forceUpdate = forceUpdate,
        )
    }

    private fun parseFlatJsonObject(raw: String): Map<String, String>? {
        val text = raw.trim()
        if (!text.startsWith("{") || !text.endsWith("}")) return null

        val result = LinkedHashMap<String, String>()
        var i = 1
        val n = text.length - 1

        fun skipWs() {
            while (i < n && text[i].isWhitespace()) i++
        }

        fun readQuotedString(): String? {
            if (i >= n || text[i] != '"') return null
            i++
            val sb = StringBuilder()
            while (i < n) {
                val ch = text[i++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (i >= n) return null
                        when (val esc = text[i++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (i + 4 > n) return null
                                val hex = text.substring(i, i + 4)
                                val code = hex.toIntOrNull(16) ?: return null
                                sb.append(code.toChar())
                                i += 4
                            }
                            else -> sb.append(esc)
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            return null
        }

        while (i < n) {
            skipWs()
            if (i >= n) break
            if (text[i] == ',') {
                i++
                continue
            }
            val key = readQuotedString() ?: return null
            skipWs()
            if (i >= n || text[i] != ':') return null
            i++
            skipWs()
            if (i >= n) return null
            val value = if (text[i] == '"') {
                readQuotedString() ?: return null
            } else {
                val start = i
                while (i < n && text[i] != ',' && text[i] != '}') i++
                text.substring(start, i).trim()
            }
            result[key] = value
        }
        return result
    }

    fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = parseVersionParts(latest)
        val currentParts = parseVersionParts(current)
        if (latestParts.isEmpty()) return false
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun parseVersionParts(version: String): List<Int> {
        val clean = version.trim().removePrefix("v").removePrefix("V")
        return clean.split('.', '-', '_')
            .mapNotNull { part -> part.takeWhile { it.isDigit() }.toIntOrNull() }
    }
}
