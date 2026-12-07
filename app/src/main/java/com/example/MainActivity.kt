package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.CodeFile
import com.example.ui.screens.FilesScreen
import com.example.ui.screens.LivePreviewScreen
import com.example.ui.theme.FixjobStudioTheme
import com.example.viewmodel.FixjobStudioViewModel
import com.example.viewmodel.StudioDestination
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: FixjobStudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FixjobStudioTheme {
                FixjobStudioApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun FixjobStudioApp(viewModel: FixjobStudioViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val density = LocalDensity.current
    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0

    BackHandler(enabled = currentTab == StudioDestination.PREVIEW) {
        viewModel.selectTab(StudioDestination.FILES)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!(currentTab == StudioDestination.PREVIEW && isKeyboardOpen)) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentTab == StudioDestination.FILES,
                        onClick = { viewModel.selectTab(StudioDestination.FILES) },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == StudioDestination.FILES) Icons.Filled.Code else Icons.Outlined.Code,
                                contentDescription = stringResource(R.string.nav_files)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_files)) },
                        modifier = Modifier.testTag("nav_files_tab")
                    )
                    NavigationBarItem(
                        selected = currentTab == StudioDestination.PREVIEW,
                        onClick = { viewModel.selectTab(StudioDestination.PREVIEW) },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == StudioDestination.PREVIEW) Icons.Filled.PlayArrow else Icons.Outlined.PlayArrow,
                                contentDescription = stringResource(R.string.nav_preview)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_preview)) },
                        modifier = Modifier.testTag("nav_preview_tab")
                    )
                }
            }
        }
    ) { innerPadding ->
        when (currentTab) {
            StudioDestination.FILES -> {
                FilesScreen(
                    uiState = uiState,
                    onSelectFile = viewModel::selectFile,
                    onCopyFile = { file ->
                        copyTextToClipboard(context, file.fileName, file.content)
                        viewModel.markCopied(file.id)
                        scope.launch {
                            snackbarHostState.showSnackbar("Copied ${file.fileName} (${file.lineCount} lines) to clipboard")
                        }
                    },
                    onShareFile = { file ->
                        shareFileText(context, file)
                    },
                    onCopyAll = {
                        val bundle = viewModel.buildCombinedBundleText()
                        if (bundle.isNotEmpty()) {
                            copyTextToClipboard(context, "Fixjob All Files", bundle)
                            scope.launch {
                                snackbarHostState.showSnackbar("Copied all 5 separated files to clipboard")
                            }
                        }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            StudioDestination.PREVIEW -> {
                LivePreviewScreen(
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

private fun copyTextToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun shareFileText(context: Context, file: CodeFile) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, file.fileName)
        putExtra(Intent.EXTRA_TEXT, file.content)
    }
    context.startActivity(Intent.createChooser(intent, "Share ${file.fileName}"))
}
