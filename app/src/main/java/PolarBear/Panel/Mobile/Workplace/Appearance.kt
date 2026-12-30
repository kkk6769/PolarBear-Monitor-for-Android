package PolarBear.Panel.Mobile.Workplace

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object Appearance {
    fun apply(context: Context) {
        applyTheme(context)
        applyLang(context)
    }

    fun applyTheme(context: Context) {
        val mode = when (Prefs.getTheme(context)) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark" -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        if (AppCompatDelegate.getDefaultNightMode() != mode) {
            AppCompatDelegate.setDefaultNightMode(mode)
        }
    }

    fun applyLang(context: Context) {
        val tags = Prefs.getLang(context)
        val locales = LocaleListCompat.forLanguageTags(tags)
        val current = AppCompatDelegate.getApplicationLocales()
        if (current.toLanguageTags() != tags) {
            AppCompatDelegate.setApplicationLocales(locales)
        }
    }

    fun isDark(context: Context): Boolean {
        val mask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return mask == Configuration.UI_MODE_NIGHT_YES
    }

    fun toggleTheme(context: Context) {
        Prefs.setTheme(context, if (isDark(context)) "light" else "dark")
        applyTheme(context)
    }

    fun currentLang(context: Context): String = Prefs.getLang(context)

    fun toggleLang(context: Context) {
        Prefs.setLang(context, if (Prefs.getLang(context) == "zh") "en" else "zh")
        applyLang(context)
    }
}
