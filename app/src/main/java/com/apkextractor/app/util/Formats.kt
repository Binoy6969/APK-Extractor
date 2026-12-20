package com.apkextractor.app.util

import java.util.Locale

fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0
    return when {
        bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
        bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
        bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
        else -> "$bytes B"
    }
}

/** Makes a string safe to use as a file name inside a SAF folder (no path separators or reserved chars). */
fun sanitizeFileName(input: String): String {
    val cleaned = input.trim()
        .replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_")
        .trim('.', ' ')
    // SAF providers limit names to 255 *bytes*, and app labels can contain multi-byte characters.
    val out = StringBuilder()
    var bytes = 0
    for (ch in cleaned) {
        val add = ch.toString().toByteArray(Charsets.UTF_8).size
        if (bytes + add > 180) break
        out.append(ch)
        bytes += add
    }
    return out.toString().trim('.', ' ').ifBlank { "app" }
}
