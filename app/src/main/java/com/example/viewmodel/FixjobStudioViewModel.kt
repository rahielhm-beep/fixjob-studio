package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.CodeFile
import com.example.model.FileLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface FilesUiState {
    data object Loading : FilesUiState
    data class Ready(
        val files: List<CodeFile>,
        val selectedFileId: String,
        val lastCopiedFileId: String? = null,
    ) : FilesUiState {
        val selectedFile: CodeFile
            get() = files.firstOrNull { it.id == selectedFileId } ?: files.first()
    }
    data class Error(val message: String) : FilesUiState
}

enum class StudioDestination {
    FILES,
    PREVIEW
}

class FixjobStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<FilesUiState>(FilesUiState.Loading)
    val uiState: StateFlow<FilesUiState> = _uiState.asStateFlow()

    private val _currentTab = MutableStateFlow(StudioDestination.FILES)
    val currentTab: StateFlow<StudioDestination> = _currentTab.asStateFlow()

    private data class FileSpec(
        val id: String,
        val fileName: String,
        val assetPath: String,
        val language: FileLanguage,
        val roleDescription: String,
    )

    private val specs = listOf(
        FileSpec(
            id = "index_html",
            fileName = "index.html",
            assetPath = "fixjob/index.html",
            language = FileLanguage.HTML,
            roleDescription = "Semantic HTML structure, 9 app screens, and modal sheets"
        ),
        FileSpec(
            id = "style_css",
            fileName = "style.css",
            assetPath = "fixjob/style.css",
            language = FileLanguage.CSS,
            roleDescription = "Mobile shell frame, responsive card shadow, and scrollbar rules"
        ),
        FileSpec(
            id = "tailwind_config_js",
            fileName = "tailwind-config.js",
            assetPath = "fixjob/tailwind-config.js",
            language = FileLanguage.JS,
            roleDescription = "Fixjob brand colors and Plus Jakarta Sans font theme"
        ),
        FileSpec(
            id = "data_js",
            fileName = "data.js",
            assetPath = "fixjob/data.js",
            language = FileLanguage.JS,
            roleDescription = "Lead pricing tiers, Kampala pros, jobs, quotes, and wallet ledger"
        ),
        FileSpec(
            id = "script_js",
            fileName = "script.js",
            assetPath = "fixjob/script.js",
            language = FileLanguage.JS,
            roleDescription = "Pay-per-lead unlocks, win-rank sorting, MoMo escrow, chat & Pro Mode"
        )
    )

    init {
        loadFiles()
    }

    fun selectTab(destination: StudioDestination) {
        _currentTab.value = destination
    }

    fun selectFile(fileId: String) {
        _uiState.update { state ->
            if (state is FilesUiState.Ready) {
                state.copy(selectedFileId = fileId)
            } else {
                state
            }
        }
    }

    fun markCopied(fileId: String) {
        _uiState.update { state ->
            if (state is FilesUiState.Ready) {
                state.copy(lastCopiedFileId = fileId)
            } else {
                state
            }
        }
    }

    fun buildCombinedBundleText(): String {
        val current = _uiState.value as? FilesUiState.Ready ?: return ""
        return current.files.joinToString(separator = "\n\n") { file ->
            "/* ==========================================\n" +
                " * FILE: ${file.fileName} (${file.lineCount} lines)\n" +
                " * ========================================== */\n" +
                file.content
        }
    }

    private fun loadFiles() {
        viewModelScope.launch {
            try {
                val assets = getApplication<Application>().assets
                val loaded = withContext(Dispatchers.IO) {
                    specs.map { spec ->
                        val text = assets.open(spec.assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
                        CodeFile(
                            id = spec.id,
                            fileName = spec.fileName,
                            assetPath = spec.assetPath,
                            language = spec.language,
                            roleDescription = spec.roleDescription,
                            content = text
                        )
                    }
                }
                _uiState.value = FilesUiState.Ready(
                    files = loaded,
                    selectedFileId = loaded.first().id
                )
            } catch (e: Exception) {
                _uiState.value = FilesUiState.Error(e.message ?: "Unable to read separated files.")
            }
        }
    }
}
