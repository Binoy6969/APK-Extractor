package com.apkextractor.app.ui

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apkextractor.app.R
import com.apkextractor.app.data.NamingRules
import com.apkextractor.app.parseAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    accent: String,
    themeMode: String,
    naming: NamingRules,
    bundleSplits: Boolean,
    showDetails: Boolean,
    storagePath: String?,
    brandColor: Color,
    onBrandColor: Color,
    onBack: () -> Unit,
    onThemeModeChange: (String) -> Unit,
    onAccentChange: (String) -> Unit,
    onNamingChange: (NamingRules) -> Unit,
    onBundleSplitsChange: (Boolean) -> Unit,
    onShowDetailsChange: (Boolean) -> Unit,
    onPickFolder: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var showThemeDialog by remember { mutableStateOf(false) }
    var showColorDialog by remember { mutableStateOf(false) }
    var showNamingDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val appVersion = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: "1.1"
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = brandColor,
                    titleContentColor = onBrandColor,
                    navigationIconContentColor = onBrandColor
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), contentDescription = "Back")
                    }
                },
                title = { Text("Settings", fontWeight = FontWeight.Bold, fontSize = 20.sp) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            SectionTitle("Appearance")
            ClickRow(
                iconRes = R.drawable.ic_theme,
                title = "Theme",
                subtitle = when (themeMode) {
                    "light" -> "Light"
                    "dark" -> "Dark"
                    else -> "System default"
                },
                onClick = { showThemeDialog = true }
            )
            ClickRow(
                iconRes = R.drawable.ic_palette,
                title = "Theme Color",
                subtitle = "Select a Theme Color",
                trailing = { ColorDot(parseAccent(accent)) },
                onClick = { showColorDialog = true }
            )

            SectionTitle("Extraction")
            ClickRow(
                iconRes = R.drawable.ic_folder,
                title = "Storage Folder",
                subtitle = storagePath ?: "Not selected — tap to choose a folder",
                onClick = onPickFolder
            )
            ClickRow(
                iconRes = R.drawable.ic_label,
                title = "Naming Convention",
                subtitle = naming.summary(),
                onClick = { showNamingDialog = true }
            )
            SwitchRow(
                title = "Show Details Before Extracting",
                subtitle = "Open the app info dialog with an Extract button",
                checked = showDetails,
                onChange = onShowDetailsChange
            )
            SwitchRow(
                title = "Extract as .apks Bundle",
                subtitle = "Include split APKs of bundled apps in one .apks file",
                checked = bundleSplits,
                onChange = onBundleSplitsChange
            )

            SectionTitle("About")
            PlainRow(title = "App Version", trailing = appVersion)
            PlainRow(title = "Android API Level", trailing = Build.VERSION.SDK_INT.toString())
            Text(
                text = "Extracts installed apps straight to the folder you pick. Works fully offline — no ads, " +
                    "no internet permission, nothing leaves your phone.",
                fontSize = 12.5.sp,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
            )
        }
    }

    if (showThemeDialog) {
        ThemeModeDialog(
            current = themeMode,
            onDismiss = { showThemeDialog = false },
            onSelect = onThemeModeChange
        )
    }
    if (showColorDialog) {
        ColorPickerDialog(
            currentHex = accent,
            onDismiss = { showColorDialog = false },
            onSelect = onAccentChange
        )
    }
    if (showNamingDialog) {
        NamingDialog(
            initial = naming,
            onDismiss = { showNamingDialog = false },
            onSave = onNamingChange
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 6.dp)
    )
}

@Composable
private fun ClickRow(
    iconRes: Int,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            trailing()
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            painter = painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun PlainRow(title: String, trailing: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(
            text = trailing,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
