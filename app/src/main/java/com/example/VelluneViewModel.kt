package com.example

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

const val VELLUNE_HOME_URL = "https://vellune7.ai.studio/"

enum class VelluneTab {
    WEB_APP,
    QUICK_LINKS,
    NOTES,
    SHELL_SETTINGS
}

data class SavedLink(
    val id: String,
    val title: String,
    val url: String,
    val tag: String,
    val isBuiltIn: Boolean = false
)

data class SessionNote(
    val id: String,
    val title: String,
    val content: String,
    val pageUrl: String,
    val timestamp: String
)

data class VelluneUiState(
    val activeTab: VelluneTab = VelluneTab.WEB_APP,
    val currentUrl: String = VELLUNE_HOME_URL,
    val pendingLoadUrl: String? = null,
    val pageTitle: String = "Vellune",
    val isLoading: Boolean = true,
    val loadingProgress: Int = 15,
    val hasError: Boolean = false,
    val errorMessage: String? = null,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isImmersiveMode: Boolean = false,
    val isFloatingPillExpanded: Boolean = false,
    val isDesktopMode: Boolean = false,
    val isDarkTheme: Boolean = true,
    val zoomPercent: Int = 100,
    val savedLinks: List<SavedLink> = emptyList(),
    val sessionNotes: List<SessionNote> = emptyList(),
    val statusMessage: String? = null
)

class VelluneViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("vellune_shell_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<VelluneUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): VelluneUiState {
        val isDark = prefs.getBoolean("is_dark_theme", true)
        val isDesktop = prefs.getBoolean("is_desktop_mode", false)
        val isImmersive = prefs.getBoolean("is_immersive_mode", false)
        val zoom = prefs.getInt("zoom_percent", 100)

        val defaultLinks = listOf(
            SavedLink(
                id = "builtin-home",
                title = "Vellune Studio Home",
                url = VELLUNE_HOME_URL,
                tag = "Primary App",
                isBuiltIn = true
            ),
            SavedLink(
                id = "builtin-dashboard",
                title = "Vellune Workspace",
                url = "${VELLUNE_HOME_URL}#workspace",
                tag = "Workspace",
                isBuiltIn = true
            ),
            SavedLink(
                id = "builtin-explore",
                title = "Vellune Explore",
                url = "${VELLUNE_HOME_URL}#explore",
                tag = "Discovery",
                isBuiltIn = true
            )
        )

        val customLinksJson = prefs.getString("saved_links_json", null)
        val customLinks = mutableListOf<SavedLink>()
        if (!customLinksJson.isNullOrBlank()) {
            try {
                val arr = JSONArray(customLinksJson)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    customLinks.add(
                        SavedLink(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = obj.optString("title", "Vellune Link"),
                            url = obj.optString("url", VELLUNE_HOME_URL),
                            tag = obj.optString("tag", "Saved"),
                            isBuiltIn = false
                        )
                    )
                }
            } catch (_: Exception) {
            }
        }

        val notesJson = prefs.getString("session_notes_json", null)
        val loadedNotes = mutableListOf<SessionNote>()
        if (!notesJson.isNullOrBlank()) {
            try {
                val arr = JSONArray(notesJson)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    loadedNotes.add(
                        SessionNote(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = obj.optString("title", "Note"),
                            content = obj.optString("content", ""),
                            pageUrl = obj.optString("pageUrl", VELLUNE_HOME_URL),
                            timestamp = obj.optString("timestamp", "")
                        )
                    )
                }
            } catch (_: Exception) {
            }
        } else {
            loadedNotes.add(
                SessionNote(
                    id = "welcome-note",
                    title = "Vellune Android App Tip",
                    content = "Use the Fullscreen button in the top bar to expand vellune7.ai.studio edge-to-edge. You can also bookmark any sub-page or capture quick notes right here.",
                    pageUrl = VELLUNE_HOME_URL,
                    timestamp = formatNow()
                )
            )
        }

        return VelluneUiState(
            isDarkTheme = isDark,
            isDesktopMode = isDesktop,
            isImmersiveMode = isImmersive,
            zoomPercent = zoom,
            savedLinks = defaultLinks + customLinks,
            sessionNotes = loadedNotes
        )
    }

    fun selectTab(tab: VelluneTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun navigateToUrl(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return
        val normalized = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("#") || trimmed.startsWith("/") -> {
                val suffix = trimmed.removePrefix("/")
                "$VELLUNE_HOME_URL$suffix"
            }
            else -> "https://$trimmed"
        }
        _uiState.update {
            it.copy(
                activeTab = VelluneTab.WEB_APP,
                currentUrl = normalized,
                pendingLoadUrl = normalized,
                hasError = false,
                errorMessage = null,
                isLoading = true
            )
        }
    }

    fun consumePendingLoadUrl() {
        _uiState.update { it.copy(pendingLoadUrl = null) }
    }

    fun onPageStarted(url: String) {
        _uiState.update {
            it.copy(
                currentUrl = url.ifBlank { it.currentUrl },
                isLoading = true,
                hasError = false,
                errorMessage = null
            )
        }
    }

    fun onPageFinished(url: String, title: String?, canBack: Boolean, canForward: Boolean) {
        _uiState.update {
            it.copy(
                currentUrl = url.ifBlank { it.currentUrl },
                pageTitle = title?.takeIf { t -> t.isNotBlank() && !t.startsWith("http") } ?: "Vellune",
                isLoading = false,
                loadingProgress = 100,
                canGoBack = canBack,
                canGoForward = canForward
            )
        }
    }

    fun onProgressChanged(progress: Int, canBack: Boolean, canForward: Boolean) {
        _uiState.update {
            it.copy(
                loadingProgress = progress.coerceIn(0, 100),
                isLoading = progress < 100,
                canGoBack = canBack,
                canGoForward = canForward
            )
        }
    }

    fun onWebError(description: String?) {
        _uiState.update {
            it.copy(
                isLoading = false,
                hasError = true,
                errorMessage = description ?: "Connection interrupted while loading vellune7.ai.studio."
            )
        }
    }

    fun clearErrorAndRetry() {
        _uiState.update {
            it.copy(
                hasError = false,
                errorMessage = null,
                isLoading = true,
                pendingLoadUrl = it.currentUrl
            )
        }
    }

    fun toggleImmersiveMode() {
        val next = !_uiState.value.isImmersiveMode
        prefs.edit().putBoolean("is_immersive_mode", next).apply()
        _uiState.update {
            it.copy(
                isImmersiveMode = next,
                isFloatingPillExpanded = false,
                activeTab = if (next) VelluneTab.WEB_APP else it.activeTab
            )
        }
    }

    fun toggleFloatingPill() {
        _uiState.update { it.copy(isFloatingPillExpanded = !it.isFloatingPillExpanded) }
    }

    fun toggleDesktopMode() {
        val next = !_uiState.value.isDesktopMode
        prefs.edit().putBoolean("is_desktop_mode", next).apply()
        _uiState.update {
            it.copy(
                isDesktopMode = next,
                statusMessage = if (next) "Desktop viewport enabled" else "Mobile viewport enabled"
            )
        }
    }

    fun toggleDarkTheme() {
        val next = !_uiState.value.isDarkTheme
        prefs.edit().putBoolean("is_dark_theme", next).apply()
        _uiState.update { it.copy(isDarkTheme = next) }
    }

    fun updateZoomPercent(percent: Int) {
        val clamped = percent.coerceIn(75, 150)
        prefs.edit().putInt("zoom_percent", clamped).apply()
        _uiState.update { it.copy(zoomPercent = clamped) }
    }

    fun bookmarkCurrentPage(customTitle: String? = null) {
        val state = _uiState.value
        val urlToSave = state.currentUrl
        if (state.savedLinks.any { it.url.equals(urlToSave, ignoreCase = true) }) {
            _uiState.update { it.copy(statusMessage = "Page is already in Quick Links") }
            return
        }
        val newLink = SavedLink(
            id = UUID.randomUUID().toString(),
            title = customTitle?.takeIf { it.isNotBlank() }
                ?: state.pageTitle.takeIf { it.isNotBlank() }
                ?: "Vellune Page",
            url = urlToSave,
            tag = "Pinned",
            isBuiltIn = false
        )
        val updated = state.savedLinks + newLink
        persistCustomLinks(updated)
        _uiState.update {
            it.copy(
                savedLinks = updated,
                statusMessage = "Pinned to Quick Links"
            )
        }
    }

    fun addCustomQuickLink(title: String, urlInput: String, tag: String) {
        val trimmedUrl = urlInput.trim()
        if (trimmedUrl.isEmpty()) return
        val normalizedUrl = when {
            trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://") -> trimmedUrl
            trimmedUrl.startsWith("#") || trimmedUrl.startsWith("/") -> {
                "$VELLUNE_HOME_URL${trimmedUrl.removePrefix("/")}"
            }
            else -> "https://$trimmedUrl"
        }
        val newLink = SavedLink(
            id = UUID.randomUUID().toString(),
            title = title.trim().ifEmpty { "Vellune Shortcut" },
            url = normalizedUrl,
            tag = tag.trim().ifEmpty { "Custom" },
            isBuiltIn = false
        )
        val updated = _uiState.value.savedLinks + newLink
        persistCustomLinks(updated)
        _uiState.update {
            it.copy(
                savedLinks = updated,
                statusMessage = "Shortcut added"
            )
        }
    }

    fun removeQuickLink(id: String) {
        val updated = _uiState.value.savedLinks.filterNot { it.id == id && !it.isBuiltIn }
        persistCustomLinks(updated)
        _uiState.update { it.copy(savedLinks = updated) }
    }

    fun addSessionNote(title: String, content: String) {
        if (content.isBlank() && title.isBlank()) return
        val note = SessionNote(
            id = UUID.randomUUID().toString(),
            title = title.trim().ifEmpty { _uiState.value.pageTitle },
            content = content.trim(),
            pageUrl = _uiState.value.currentUrl,
            timestamp = formatNow()
        )
        val updated = listOf(note) + _uiState.value.sessionNotes
        persistNotes(updated)
        _uiState.update {
            it.copy(
                sessionNotes = updated,
                statusMessage = "Note saved"
            )
        }
    }

    fun deleteSessionNote(id: String) {
        val updated = _uiState.value.sessionNotes.filterNot { it.id == id }
        persistNotes(updated)
        _uiState.update { it.copy(sessionNotes = updated) }
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun persistCustomLinks(links: List<SavedLink>) {
        val arr = JSONArray()
        links.filter { !it.isBuiltIn }.forEach { link ->
            val obj = JSONObject()
            obj.put("id", link.id)
            obj.put("title", link.title)
            obj.put("url", link.url)
            obj.put("tag", link.tag)
            arr.put(obj)
        }
        prefs.edit().putString("saved_links_json", arr.toString()).apply()
    }

    private fun persistNotes(notes: List<SessionNote>) {
        val arr = JSONArray()
        notes.forEach { note ->
            val obj = JSONObject()
            obj.put("id", note.id)
            obj.put("title", note.title)
            obj.put("content", note.content)
            obj.put("pageUrl", note.pageUrl)
            obj.put("timestamp", note.timestamp)
            arr.put(obj)
        }
        prefs.edit().putString("session_notes_json", arr.toString()).apply()
    }

    private fun formatNow(): String {
        val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.US)
        return sdf.format(Date())
    }
}
