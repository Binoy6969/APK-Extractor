package com.apkextractor.app.data

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Immutable
import com.apkextractor.app.util.formatSize
import java.io.File

@Immutable
data class InstalledApp(
    val packageName: String,
    val label: String,
    val versionName: String,
    val versionCode: Long,
    val sizeBytes: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val uid: Int,
    val isSystem: Boolean,
    val permissions: List<String>,
    val baseApk: File,
    val splitApks: List<File>,
    val icon: Drawable
) {
    val sizeLabel: String get() = formatSize(sizeBytes)
}

data class NamingRules(
    val appName: Boolean = true,
    val pkgName: Boolean = false,
    val verName: Boolean = false,
    val verCode: Boolean = false
) {
    fun summary(): String = listOfNotNull(
        "App name".takeIf { appName },
        "Package".takeIf { pkgName },
        "Version".takeIf { verName },
        "Version code".takeIf { verCode }
    ).joinToString(" + ").ifBlank { "App name" }
}
