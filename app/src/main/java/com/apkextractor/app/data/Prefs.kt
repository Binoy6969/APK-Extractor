package com.apkextractor.app.data

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("PREF", Context.MODE_PRIVATE)

    var accent: String
        get() = sp.getString("accent", DEFAULT_ACCENT) ?: DEFAULT_ACCENT
        set(value) = sp.edit().putString("accent", value).apply()

    /** "system", "light" or "dark". */
    var themeMode: String
        get() = sp.getString("theme_mode", "system") ?: "system"
        set(value) = sp.edit().putString("theme_mode", value).apply()

    var appName: Boolean
        get() = sp.getBoolean("appname", true)
        set(value) = sp.edit().putBoolean("appname", value).apply()

    var pkgName: Boolean
        get() = sp.getBoolean("pkgname", false)
        set(value) = sp.edit().putBoolean("pkgname", value).apply()

    var verName: Boolean
        get() = sp.getBoolean("vername", false)
        set(value) = sp.edit().putBoolean("vername", value).apply()

    var verCode: Boolean
        get() = sp.getBoolean("vercode", false)
        set(value) = sp.edit().putBoolean("vercode", value).apply()

    /** SAF tree URI of the folder where extracted files are written. */
    var storageUri: String?
        get() = sp.getString("storage_uri", null)
        set(value) = sp.edit().putString("storage_uri", value).apply()

    /** Show the app-info dialog with an Extract button before extracting. */
    var showDetails: Boolean
        get() = sp.getBoolean("show_details", true)
        set(value) = sp.edit().putBoolean("show_details", value).apply()

    /** Package base.apk + split APKs into a single .apks zip for bundled apps. */
    var bundleSplits: Boolean
        get() = sp.getBoolean("bundle_splits", false)
        set(value) = sp.edit().putBoolean("bundle_splits", value).apply()

    /** "all", "user" or "system". */
    var filter: String
        get() = sp.getString("filter", "all") ?: "all"
        set(value) = sp.edit().putString("filter", value).apply()

    fun namingRules() = NamingRules(appName, pkgName, verName, verCode)

    fun saveNamingRules(rules: NamingRules) {
        val fixed = if (!rules.appName && !rules.pkgName && !rules.verName && !rules.verCode) {
            rules.copy(appName = true)
        } else rules
        sp.edit()
            .putBoolean("appname", fixed.appName)
            .putBoolean("pkgname", fixed.pkgName)
            .putBoolean("vername", fixed.verName)
            .putBoolean("vercode", fixed.verCode)
            .apply()
    }

    companion object {
        const val DEFAULT_ACCENT = "#0063B3"

        /** The 15 accent colours of the original APK Extractor, in its order. */
        val ACCENT_PALETTE: List<String> = listOf(
            "#f44236", "#ea1e63", "#9d27b2", "#673bb7", "#1029AD",
            "#0063B3", "#04a8f5", "#00bed2", "#009788", "#00D308",
            "#ff9700", "#FFC000", "#D2E41D", "#fe5722", "#5E4034"
        )
    }
}
