package com.apkextractor.app.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.core.content.pm.PackageInfoCompat
import java.io.File

object AppScanner {

    /** Lists every installed app (user + system) with the info the UI shows. Call off the main thread. */
    fun scan(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val result = ArrayList<InstalledApp>(160)
        val apps = try {
            pm.getInstalledApplications(0)
        } catch (_: Exception) {
            emptyList()
        }
        for (info in apps) {
            try {
                val pkgInfo = pm.getPackageInfo(info.packageName, PackageManager.GET_PERMISSIONS)
                val base = File(info.sourceDir)
                val splits = info.splitSourceDirs?.map { File(it) }.orEmpty().filter { it.exists() }
                val size = base.length() + splits.sumOf { it.length() }
                val isSystem = (info.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0
                result.add(
                    InstalledApp(
                        packageName = info.packageName,
                        label = info.loadLabel(pm).toString().ifBlank { info.packageName },
                        versionName = pkgInfo.versionName ?: "",
                        versionCode = PackageInfoCompat.getLongVersionCode(pkgInfo),
                        sizeBytes = size,
                        minSdk = info.minSdkVersion,
                        targetSdk = info.targetSdkVersion,
                        uid = info.uid,
                        isSystem = isSystem,
                        permissions = pkgInfo.requestedPermissions?.toList().orEmpty(),
                        baseApk = base,
                        splitApks = splits,
                        icon = info.loadIcon(pm) ?: pm.defaultActivityIcon
                    )
                )
            } catch (_: Exception) {
                // App vanished or is not accessible — skip it.
            }
        }
        result.sortWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
        return result
    }
}
