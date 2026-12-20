package com.apkextractor.app.extract

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.Settings
import androidx.core.content.FileProvider
import com.apkextractor.app.data.InstalledApp
import com.apkextractor.app.data.NamingRules
import com.apkextractor.app.util.sanitizeFileName
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class SharePayload(val uri: Uri, val mime: String, val title: String)

/**
 * All file work: writing extracted APKs / .apks bundles / icons into the user-picked SAF folder,
 * plus the app-info, Play Store and share intents.
 */
object Extractor {
    private const val APK_MIME = "application/vnd.android.package-archive"
    private const val ZIP_MIME = "application/zip"
    private const val BUFFER = 64 * 1024

    /** True when the app still holds read+write permission for the persisted folder. */
    fun hasFolderAccess(context: Context, uri: Uri): Boolean = try {
        context.contentResolver.persistedUriPermissions.any { it.uri == uri && it.isWritePermission }
    } catch (_: Exception) {
        false
    }

    /** "/storage/emulated/0/Download/Apk Extractor" for a SAF tree URI. */
    fun treeDisplayPath(uri: Uri?): String? {
        if (uri == null) return null
        val docId = try {
            DocumentsContract.getTreeDocumentId(uri)
        } catch (_: Exception) {
            return uri.toString()
        }
        val idx = docId.indexOf(':')
        if (idx < 0) return docId
        val volume = docId.substring(0, idx)
        val path = docId.substring(idx + 1).trimStart('/')
        val root = if (volume == "primary") "/storage/emulated/0" else "/$volume"
        return if (path.isEmpty()) root else "$root/$path"
    }

    fun usesBundle(app: InstalledApp, bundleSplits: Boolean): Boolean = bundleSplits && app.splitApks.isNotEmpty()

    /**
     * File name (without extension) built from the chosen naming convention, e.g.
     * "Chrome_com.android.chrome_120.0_V120". Falls back to the app name if nothing is selected.
     */
    fun baseName(app: InstalledApp, rules: NamingRules): String {
        val parts = ArrayList<String>(4)
        if (rules.appName) parts.add(app.label)
        if (rules.pkgName) parts.add(app.packageName)
        if (rules.verName && app.versionName.isNotBlank()) parts.add(app.versionName)
        if (rules.verCode) parts.add("V${app.versionCode}")
        if (parts.isEmpty()) parts.add(app.label)
        return sanitizeFileName(parts.joinToString("_"))
    }

    /** Writes base.apk (or a zip with base + splits as .apks) into the chosen folder. */
    fun extractToTree(
        context: Context,
        treeUri: Uri,
        app: InstalledApp,
        rules: NamingRules,
        bundleSplits: Boolean
    ): Result<Uri> {
        return try {
            val resolver = context.contentResolver
            val bundle = usesBundle(app, bundleSplits)
            val displayName = baseName(app, rules) + if (bundle) ".apks" else ".apk"
            val parentDoc = DocumentsContract.buildDocumentUriUsingTree(
                treeUri, DocumentsContract.getTreeDocumentId(treeUri)
            )
            val docUri = DocumentsContract.createDocument(
                resolver, parentDoc, if (bundle) ZIP_MIME else APK_MIME, displayName
            ) ?: return Result.failure(IOException("Could not create $displayName in the selected folder"))
            val output = resolver.openOutputStream(docUri, "w")
                ?: return Result.failure(IOException("Could not open $displayName for writing"))
            output.use { raw ->
                if (bundle) {
                    ZipOutputStream(BufferedOutputStream(raw, BUFFER)).use { zip ->
                        writeZipEntry(zip, "base.apk", app.baseApk)
                        app.splitApks.forEach { split -> writeZipEntry(zip, split.name, split) }
                    }
                } else {
                    FileInputStream(app.baseApk).use { input -> input.copyTo(raw, BUFFER) }
                }
            }
            Result.success(docUri)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private fun writeZipEntry(zip: ZipOutputStream, name: String, file: File) {
        zip.putNextEntry(ZipEntry(name))
        FileInputStream(file).use { input -> input.copyTo(zip, BUFFER) }
        zip.closeEntry()
    }

    /** Saves the app icon as a PNG next to the extracted APKs. */
    fun saveIconToTree(context: Context, treeUri: Uri, app: InstalledApp): Result<Uri> {
        var bitmap: Bitmap? = null
        return try {
            val resolver = context.contentResolver
            val size = 192
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            bitmap = bmp
            val canvas = Canvas(bmp)
            synchronized(app.icon) {
                app.icon.setBounds(0, 0, size, size)
                app.icon.draw(canvas)
            }
            val parentDoc = DocumentsContract.buildDocumentUriUsingTree(
                treeUri, DocumentsContract.getTreeDocumentId(treeUri)
            )
            val docUri = DocumentsContract.createDocument(
                resolver, parentDoc, "image/png", sanitizeFileName(app.label) + ".png"
            ) ?: return Result.failure(IOException("Could not create the icon file"))
            val output = resolver.openOutputStream(docUri, "w")
                ?: return Result.failure(IOException("Could not open the icon file"))
            output.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            Result.success(docUri)
        } catch (t: Throwable) {
            Result.failure(t)
        } finally {
            bitmap?.recycle()
        }
    }

    /** Copies the APK (or .apks bundle) to cache/share so it can be handed to other apps. */
    fun prepareShare(
        context: Context,
        app: InstalledApp,
        rules: NamingRules,
        bundleSplits: Boolean
    ): SharePayload? {
        return try {
            val root = File(context.cacheDir, "share").apply { mkdirs() }
            // One folder per share so a target app still reading the previous file is not disturbed.
            val cutoff = System.currentTimeMillis() - 10 * 60 * 1000L
            root.listFiles()?.forEach { old ->
                if (old.lastModified() < cutoff) old.deleteRecursively()
            }
            val dir = File(root, System.currentTimeMillis().toString()).apply { mkdirs() }
            val bundle = usesBundle(app, bundleSplits)
            val file = File(dir, baseName(app, rules) + if (bundle) ".apks" else ".apk")
            if (bundle) {
                ZipOutputStream(BufferedOutputStream(FileOutputStream(file), BUFFER)).use { zip ->
                    writeZipEntry(zip, "base.apk", app.baseApk)
                    app.splitApks.forEach { split -> writeZipEntry(zip, split.name, split) }
                }
            } else {
                FileInputStream(app.baseApk).use { input ->
                    FileOutputStream(file).use { out -> input.copyTo(out, BUFFER) }
                }
            }
            val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
            SharePayload(uri, if (bundle) ZIP_MIME else APK_MIME, app.label)
        } catch (_: Throwable) {
            null
        }
    }

    fun openShareChooser(context: Context, payload: SharePayload) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = payload.mime
            putExtra(Intent.EXTRA_STREAM, payload.uri)
            putExtra(Intent.EXTRA_SUBJECT, payload.title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newUri(context.contentResolver, payload.title, payload.uri)
        }
        val chooser = Intent.createChooser(send, "Share APK")
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (context !is Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun openPlayStore(context: Context, packageName: String) {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
        try {
            context.startActivity(market)
        } catch (_: Exception) {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName"))
                )
            }
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
            )
        }
    }

    fun shareThisApp(context: Context) {
        runCatching {
            val text = "Chettriz APK Extractor — pull the APK of any installed app in seconds. (${context.packageName})"
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(send, "Share app"))
        }
    }
}
