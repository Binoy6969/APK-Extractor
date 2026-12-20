package com.apkextractor.app.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apkextractor.app.R
import com.apkextractor.app.data.InstalledApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(
    apps: List<InstalledApp>?,
    visibleApps: List<InstalledApp>,
    filter: String,
    query: String,
    searchOpen: Boolean,
    selected: Set<String>,
    brandColor: Color,
    onBrandColor: Color,
    snackbarHostState: SnackbarHostState,
    onQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    onToggleSearch: () -> Unit,
    onFilterChange: (String) -> Unit,
    onToggleSelect: (InstalledApp) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onExtractSelected: () -> Unit,
    onRowClick: (InstalledApp) -> Unit,
    onExtract: (InstalledApp) -> Unit,
    onAppInfo: (InstalledApp) -> Unit,
    onSaveIcon: (InstalledApp) -> Unit,
    onViewOnPlay: (InstalledApp) -> Unit,
    onShareApp: (InstalledApp) -> Unit,
    onOpenSettings: () -> Unit,
    onShareThisApp: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val selectionMode = selected.isNotEmpty()

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (selectionMode) {
                val allSelected = visibleApps.isNotEmpty() && visibleApps.all { it.packageName in selected }
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = brandColor,
                        titleContentColor = onBrandColor,
                        navigationIconContentColor = onBrandColor,
                        actionIconContentColor = onBrandColor
                    ),
                    navigationIcon = {
                        IconButton(onClick = onClearSelection) {
                            Icon(painterResource(R.drawable.ic_close), contentDescription = "Clear selection")
                        }
                    },
                    title = {
                        Text(
                            text = "${selected.size}/${visibleApps.size}",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    actions = {
                        IconButton(onClick = onSelectAll) {
                            Icon(
                                painter = painterResource(R.drawable.ic_select_all),
                                contentDescription = if (allSelected) "Deselect all" else "Select all"
                            )
                        }
                        IconButton(onClick = onExtractSelected) {
                            Icon(
                                painter = painterResource(R.drawable.ic_extract),
                                contentDescription = "Extract selected apps"
                            )
                        }
                    }
                )
            } else {
                MainTopBar(
                    filter = filter,
                    searchOpen = searchOpen,
                    brandColor = brandColor,
                    onBrandColor = onBrandColor,
                    onToggleSearch = onToggleSearch,
                    onFilterChange = onFilterChange,
                    onOpenSettings = onOpenSettings,
                    onShareThisApp = onShareThisApp
                )
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
            if (searchOpen && !selectionMode) {
                SearchField(query = query, onQueryChange = onQueryChange, onClose = onCloseSearch)
            }
            when {
                apps == null -> LoadingState()
                visibleApps.isEmpty() -> EmptyState(query)
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(visibleApps, key = { it.packageName }) { app ->
                        val isSelected = app.packageName in selected
                        AppRow(
                            app = app,
                            selected = isSelected,
                            selectionMode = selectionMode,
                            onRowClick = { if (selectionMode) onToggleSelect(app) else onRowClick(app) },
                            onLongClick = { if (!selectionMode) onToggleSelect(app) },
                            onCheck = { onToggleSelect(app) },
                            onExtract = { onExtract(app) },
                            onAppInfo = { onAppInfo(app) },
                            onSaveIcon = { onSaveIcon(app) },
                            onViewOnPlay = { onViewOnPlay(app) },
                            onShare = { onShareApp(app) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainTopBar(
    filter: String,
    searchOpen: Boolean,
    brandColor: Color,
    onBrandColor: Color,
    onToggleSearch: () -> Unit,
    onFilterChange: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onShareThisApp: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = brandColor,
            titleContentColor = onBrandColor,
            actionIconContentColor = onBrandColor
        ),
        title = {
            Text(
                text = "Chettriz APK Extractor",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        actions = {
            IconButton(onClick = onToggleSearch) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = if (searchOpen) "Close search" else "Search"
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(painterResource(R.drawable.ic_more), contentDescription = "More options")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Settings") },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_settings), null) },
                        onClick = {
                            menuOpen = false
                            onOpenSettings()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Share app") },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_share), null) },
                        onClick = {
                            menuOpen = false
                            onShareThisApp()
                        }
                    )
                    HorizontalDivider()
                    FilterMenuItem("All apps", "all", filter, onFilterChange) { menuOpen = false }
                    FilterMenuItem("User apps", "user", filter, onFilterChange) { menuOpen = false }
                    FilterMenuItem("System apps", "system", filter, onFilterChange) { menuOpen = false }
                }
            }
        }
    )
}

@Composable
private fun FilterMenuItem(
    label: String,
    key: String,
    current: String,
    onFilterChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(label, fontWeight = if (current == key) FontWeight.SemiBold else FontWeight.Normal) },
        leadingIcon = if (current == key) {
            { Icon(painterResource(R.drawable.ic_check), null) }
        } else null,
        onClick = {
            onDismiss()
            onFilterChange(key)
        }
    )
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, onClose: () -> Unit) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }
    Surface(color = MaterialTheme.colorScheme.background) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .focusRequester(focusRequester),
            placeholder = { Text("Search apps or packages") },
            leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = onClose) {
                    Icon(painterResource(R.drawable.ic_close), contentDescription = "Close search")
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
        )
    }
}

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Loading apps…",
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyState(query: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_search),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (query.isBlank()) "No apps found" else "No apps match \"${query.trim()}\"",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRow(
    app: InstalledApp,
    selected: Boolean,
    selectionMode: Boolean,
    onRowClick: () -> Unit,
    onLongClick: () -> Unit,
    onCheck: () -> Unit,
    onExtract: () -> Unit,
    onAppInfo: () -> Unit,
    onSaveIcon: () -> Unit,
    onViewOnPlay: () -> Unit,
    onShare: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var menuOpen by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onRowClick, onLongClick = onLongClick)
                .padding(start = if (selectionMode) 4.dp else 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Checkbox(checked = selected, onCheckedChange = { onCheck() })
            }
            AppIcon(app, 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    fontSize = 12.sp,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = app.sizeLabel,
                fontSize = 12.sp,
                color = colors.onSurfaceVariant,
                maxLines = 1
            )
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(40.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more),
                        contentDescription = "Options for ${app.label}",
                        tint = colors.onSurfaceVariant
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    RowMenuItem("Extract", R.drawable.ic_extract) {
                        menuOpen = false
                        onExtract()
                    }
                    RowMenuItem("App Info", R.drawable.ic_info) {
                        menuOpen = false
                        onAppInfo()
                    }
                    RowMenuItem("Save Icon", R.drawable.ic_image) {
                        menuOpen = false
                        onSaveIcon()
                    }
                    RowMenuItem("View on Play Store", R.drawable.ic_store) {
                        menuOpen = false
                        onViewOnPlay()
                    }
                    RowMenuItem("Share", R.drawable.ic_share) {
                        menuOpen = false
                        onShare()
                    }
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = 70.dp),
            color = colors.outlineVariant.copy(alpha = 0.55f)
        )
    }
}

@Composable
private fun RowMenuItem(label: String, iconRes: Int, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label) },
        leadingIcon = { Icon(painterResource(iconRes), null) },
        onClick = onClick
    )
}
