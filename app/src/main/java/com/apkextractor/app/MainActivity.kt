package com.apkextractor.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.apkextractor.app.data.AppScanner
import com.apkextractor.app.data.InstalledApp
import com.apkextractor.app.data.Prefs
import com.apkextractor.app.extract.Extractor
import com.apkextractor.app.ui.AppDetailsDialog
import com.apkextractor.app.ui.AppListScreen
import com.apkextractor.app.ui.ExtractProgressDialog
import com.apkextractor.app.ui.ImportantDialog
import com.apkextractor.app.ui.SettingsScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ExtractorApp() }
    }
}

@Composable
fun ExtractorApp() {
    val context = LocalContext.current
    val appCtx = context.applicationContext
    val prefs = remember { Prefs(appCtx) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var accent by remember { mutableStateOf(prefs.accent) }
    var themeMode by remember { mutableStateOf(prefs.themeMode) }
    val dark = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }

    val brandColor = parseAccent(accent)
    val onBrandColor = contrastOnColor(brandColor)

    ExtractorTheme(accentHex = accent, darkTheme = dark) {
        // Keep system bar icons readable over the coloured app bar and the app background.
        val view = LocalView.current
        SideEffect {
            val window = (context as? ComponentActivity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = onBrandColor.luminance() < 0.5f
            controller.isAppearanceLightNavigationBars = !dark
        }

        var screen by rememberSaveable { mutableStateOf("list") }
        var apps by remember { mutableStateOf<List<InstalledApp>?>(null) }
        var query by rememberSaveable { mutableStateOf("") }
        var searchOpen by rememberSaveable { mutableStateOf(false) }
        var filter by remember { mutableStateOf(prefs.filter) }
        var selected by remember { mutableStateOf(setOf<String>()) }
        var showDetails by remember { mutableStateOf(prefs.showDetails) }
        var bundleSplits by remember { mutableStateOf(prefs.bundleSplits) }
        var naming by remember { mutableStateOf(prefs.namingRules()) }
        var storageUri by remember {
            // Ignore a saved folder whose grant was revoked or whose storage is gone.
            mutableStateOf(
                prefs.storageUri?.takeIf { runCatching { Extractor.hasFolderAccess(appCtx, Uri.parse(it)) }.getOrDefault(false) }
            )
        }
        var extracting by remember { mutableStateOf(false) }
        var detailsApp by remember { mutableStateOf<InstalledApp?>(null) }
        var importantVisible by remember { mutableStateOf(false) }
        var pendingAfterFolder by remember { mutableStateOf<(() -> Unit)?>(null) }

        val folderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri == null) {
                pendingAfterFolder = null
                return@rememberLauncherForActivityResult
            }
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some providers don't offer persistable grants; extraction will report the failure.
            }
            storageUri = uri.toString()
            prefs.storageUri = uri.toString()
            val action = pendingAfterFolder
            pendingAfterFolder = null
            action?.invoke()
        }

        fun hasWritableFolder(): Boolean {
            val uriStr = storageUri ?: return false
            return Extractor.hasFolderAccess(appCtx, Uri.parse(uriStr))
        }

        fun shares(app: InstalledApp) {
            scope.launch {
                val payload = withContext(Dispatchers.IO) {
                    Extractor.prepareShare(appCtx, app, naming, bundleSplits)
                }
                if (payload == null) {
                    snackbarHostState.showSnackbar("Unable to share ${app.label}")
                } else {
                    val error = runCatching { Extractor.openShareChooser(context, payload) }.exceptionOrNull()
                    if (error != null) snackbarHostState.showSnackbar("No app available to share with")
                }
            }
        }

        fun extractSingle(app: InstalledApp, shareAfter: Boolean = false) {
            if (!hasWritableFolder()) {
                pendingAfterFolder = { extractSingle(app, shareAfter) }
                importantVisible = true
                return
            }
            val uri = Uri.parse(storageUri!!)
            scope.launch {
                extracting = true
                val ok = withContext(Dispatchers.IO) {
                    Extractor.extractToTree(appCtx, uri, app, naming, bundleSplits).isSuccess
                }
                extracting = false
                when {
                    !ok -> snackbarHostState.showSnackbar("Unable to Extract this Apk. ✘")
                    shareAfter -> shares(app)
                    else -> {
                        val result = snackbarHostState.showSnackbar(
                            message = "Extracted Apk Saved. ✔",
                            actionLabel = "Share",
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) shares(app)
                    }
                }
            }
        }

        fun extractBatch(list: List<InstalledApp>) {
            if (list.isEmpty()) return
            if (!hasWritableFolder()) {
                pendingAfterFolder = { extractBatch(list) }
                importantVisible = true
                return
            }
            val uri = Uri.parse(storageUri!!)
            scope.launch {
                extracting = true
                val done = withContext(Dispatchers.IO) {
                    list.count { app -> Extractor.extractToTree(appCtx, uri, app, naming, bundleSplits).isSuccess }
                }
                extracting = false
                selected = emptySet()
                val message = if (done == list.size) {
                    "Extracted ${list.size} Apps"
                } else {
                    "Extracted $done of ${list.size} Apps"
                }
                snackbarHostState.showSnackbar(message)
            }
        }

        fun saveIcon(app: InstalledApp) {
            if (!hasWritableFolder()) {
                pendingAfterFolder = { saveIcon(app) }
                importantVisible = true
                return
            }
            val uri = Uri.parse(storageUri!!)
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    Extractor.saveIconToTree(appCtx, uri, app).isSuccess
                }
                snackbarHostState.showSnackbar(
                    if (ok) "Saved Icon of ${app.label} ✔" else "Unable to Save Icon of ${app.label} ✘"
                )
            }
        }

        fun requestExtract(app: InstalledApp) {
            if (showDetails) detailsApp = app else extractSingle(app)
        }

        LaunchedEffect(Unit) {
            apps = withContext(Dispatchers.IO) { AppScanner.scan(appCtx) }
        }

        LaunchedEffect(filter, query) {
            selected = emptySet()
        }

        val visibleApps = remember(apps, filter, query) {
            val trimmed = query.trim()
            apps.orEmpty().asSequence()
                .filter { app ->
                    when (filter) {
                        "user" -> !app.isSystem
                        "system" -> app.isSystem
                        else -> true
                    }
                }
                .filter { app ->
                    trimmed.isEmpty() || app.label.contains(trimmed, ignoreCase = true) ||
                        app.packageName.contains(trimmed, ignoreCase = true)
                }
                .toList()
        }

        BackHandler(enabled = screen == "settings" || selected.isNotEmpty() || searchOpen) {
            when {
                screen == "settings" -> screen = "list"
                selected.isNotEmpty() -> selected = emptySet()
                searchOpen -> {
                    searchOpen = false
                    query = ""
                }
            }
        }

        val storagePath = remember(storageUri) {
            Extractor.treeDisplayPath(storageUri?.let { Uri.parse(it) })
        }

        if (screen == "settings") {
            SettingsScreen(
                accent = accent,
                themeMode = themeMode,
                naming = naming,
                bundleSplits = bundleSplits,
                showDetails = showDetails,
                storagePath = storagePath,
                brandColor = brandColor,
                onBrandColor = onBrandColor,
                onBack = { screen = "list" },
                onThemeModeChange = {
                    themeMode = it
                    prefs.themeMode = it
                },
                onAccentChange = {
                    accent = it
                    prefs.accent = it
                },
                onNamingChange = {
                    naming = it
                    prefs.saveNamingRules(it)
                },
                onBundleSplitsChange = {
                    bundleSplits = it
                    prefs.bundleSplits = it
                },
                onShowDetailsChange = {
                    showDetails = it
                    prefs.showDetails = it
                },
                onPickFolder = {
                    pendingAfterFolder = null
                    folderLauncher.launch(null)
                }
            )
        } else {
            AppListScreen(
                apps = apps,
                visibleApps = visibleApps,
                filter = filter,
                query = query,
                searchOpen = searchOpen,
                selected = selected,
                brandColor = brandColor,
                onBrandColor = onBrandColor,
                snackbarHostState = snackbarHostState,
                onQueryChange = { query = it },
                onCloseSearch = {
                    query = ""
                    searchOpen = false
                },
                onToggleSearch = {
                    if (searchOpen) {
                        searchOpen = false
                        query = ""
                    } else {
                        searchOpen = true
                    }
                },
                onFilterChange = {
                    filter = it
                    prefs.filter = it
                },
                onToggleSelect = { app ->
                    selected = if (app.packageName in selected) {
                        selected - app.packageName
                    } else {
                        selected + app.packageName
                    }
                },
                onSelectAll = {
                    val visiblePkgs = visibleApps.map { it.packageName }.toSet()
                    val allSelected = visiblePkgs.isNotEmpty() && visiblePkgs.all { it in selected }
                    selected = if (allSelected) selected - visiblePkgs else selected + visiblePkgs
                },
                onClearSelection = { selected = emptySet() },
                onExtractSelected = {
                    extractBatch(visibleApps.filter { it.packageName in selected })
                },
                onRowClick = { app -> requestExtract(app) },
                onExtract = { app -> requestExtract(app) },
                onAppInfo = { app -> Extractor.openAppInfo(context, app.packageName) },
                onSaveIcon = { app -> saveIcon(app) },
                onViewOnPlay = { app -> Extractor.openPlayStore(context, app.packageName) },
                onShareApp = { app -> shares(app) },
                onOpenSettings = { screen = "settings" },
                onShareThisApp = { Extractor.shareThisApp(context) }
            )
        }

        detailsApp?.let { app ->
            AppDetailsDialog(
                app = app,
                onDismiss = { detailsApp = null },
                onExtract = { extractSingle(app) }
            )
        }

        if (importantVisible) {
            ImportantDialog(
                onDismiss = {
                    importantVisible = false
                    pendingAfterFolder = null
                },
                onPickFolder = {
                    importantVisible = false
                    folderLauncher.launch(null)
                }
            )
        }

        if (extracting) {
            ExtractProgressDialog("Extracting APK…")
        }
    }
}
