package com.apkextractor.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apkextractor.app.R
import com.apkextractor.app.data.InstalledApp
import com.apkextractor.app.data.NamingRules
import com.apkextractor.app.data.Prefs
import com.apkextractor.app.contrastOnColor
import com.apkextractor.app.parseAccent

/** App info sheet shown before extracting when "Show details" is enabled. */
@Composable
fun AppDetailsDialog(app: InstalledApp, onDismiss: () -> Unit, onExtract: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(app, 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                InfoRow("Version name", app.versionName.ifBlank { "—" })
                InfoRow("Version code", app.versionCode.toString())
                InfoRow("Target SDK", app.targetSdk.toString())
                InfoRow("Min SDK", app.minSdk.toString())
                InfoRow("Size", app.sizeLabel)
                InfoRow("UID", app.uid.toString())
                if (app.splitApks.isNotEmpty()) {
                    InfoRow("Split APKs", app.splitApks.size.toString())
                }
                if (app.permissions.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Permissions (${app.permissions.size})",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    app.permissions.forEach { permission ->
                        Text(
                            text = permission,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 1.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onExtract()
            }) { Text("Extract", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

/** Shown when no storage folder has been chosen yet. */
@Composable
fun ImportantDialog(onDismiss: () -> Unit, onPickFolder: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = { Text("Important!", fontWeight = FontWeight.Bold) },
        text = { Text("In order to extract the APKs, you'll have to choose or create a folder.") },
        confirmButton = {
            TextButton(onClick = onPickFolder) { Text("OK, sure!", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ExtractProgressDialog(text: String) {
    AlertDialog(
        onDismissRequest = {},
        shape = RoundedCornerShape(24.dp),
        title = null,
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(34.dp), strokeWidth = 3.dp)
                Spacer(Modifier.width(18.dp))
                Text(text, fontWeight = FontWeight.Medium)
            }
        },
        confirmButton = {}
    )
}

@Composable
fun ThemeModeDialog(current: String, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    val options = listOf("system" to "System default", "light" to "Light", "dark" to "Dark")
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = { Text("Theme", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                options.forEach { (key, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onSelect(key)
                                onDismiss()
                            }
                            .padding(vertical = 7.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = current == key, onClick = null)
                        Spacer(Modifier.width(10.dp))
                        Text(label, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ColorPickerDialog(currentHex: String, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    var picked by remember { mutableStateOf(currentHex.lowercase()) }
    val palette = Prefs.ACCENT_PALETTE
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = { Text("Choose the color", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                palette.chunked(5).forEach { rowColors ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowColors.forEach { hex ->
                            val selected = picked.equals(hex, ignoreCase = true)
                            val base = parseAccent(hex)
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent
                                    )
                                    .padding(if (selected) 3.dp else 0.dp)
                                    .clip(CircleShape)
                                    .background(base)
                                    .clickable { picked = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_check),
                                        contentDescription = "Selected",
                                        tint = contrastOnColor(base),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSelect(picked)
                onDismiss()
            }) { Text("OK", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun NamingDialog(initial: NamingRules, onDismiss: () -> Unit, onSave: (NamingRules) -> Unit) {
    var appName by remember { mutableStateOf(initial.appName) }
    var pkgName by remember { mutableStateOf(initial.pkgName) }
    var verName by remember { mutableStateOf(initial.verName) }
    var verCode by remember { mutableStateOf(initial.verCode) }
    val previewParts = buildList {
        if (appName) add("Chrome")
        if (pkgName) add("com.android.chrome")
        if (verName) add("120.0.1")
        if (verCode) add("V120")
        if (isEmpty()) add("Chrome")
    }
    val preview = previewParts.joinToString("_") + ".apk"

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = { Text("Naming convention", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Extracted application naming convention.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                NamingToggle("App name", appName) { appName = it }
                NamingToggle("Package name", pkgName) { pkgName = it }
                NamingToggle("Version name", verName) { verName = it }
                NamingToggle("Version code", verCode) { verCode = it }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Preview",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = preview,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.5.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val fixed = if (!appName && !pkgName && !verName && !verCode) {
                    NamingRules(appName = true, pkgName = false, verName = false, verCode = false)
                } else NamingRules(appName, pkgName, verName, verCode)
                onSave(fixed)
                onDismiss()
            }) { Text("OK", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun NamingToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onChange(!checked) }
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 15.sp)
    }
}
