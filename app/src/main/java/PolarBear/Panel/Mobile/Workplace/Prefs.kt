package PolarBear.Panel.Mobile.Workplace

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    const val DEFAULT_URL = "http://94.23.38.49:8000"

    private const val NAME = "polarbear_prefs"
    private const val KEY_DASHBOARD_URL = "dashboard_url"
    private const val KEY_THEME = "theme"
    private const val KEY_LANG = "lang"
    private const val KEY_FCM_TOKEN = "fcm_token"

    private fun sp(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    // Dashboard URL
    fun getDashboardUrl(context: Context): String? =
        sp(context).getString(KEY_DASHBOARD_URL, null)?.takeIf { it.isNotBlank() }

    fun setDashboardUrl(context: Context, url: String) {
        sp(context).edit().putString(KEY_DASHBOARD_URL, url.trim().trimEnd('/')).apply()
    }

    // Theme: system | light | dark
    fun getTheme(context: Context): String =
        sp(context).getString(KEY_THEME, "dark") ?: "dark"

    fun setTheme(context: Context, value: String) {
        sp(context).edit().putString(KEY_THEME, value).apply()
    }

    // Language: zh | en
    fun getLang(context: Context): String =
        sp(context).getString(KEY_LANG, "zh") ?: "zh"

    fun setLang(context: Context, value: String) {
        sp(context).edit().putString(KEY_LANG, value).apply()
    }

    // FCM token
    fun getFcmToken(context: Context): String? =
        sp(context).getString(KEY_FCM_TOKEN, null)

    fun setFcmToken(context: Context, token: String) {
        sp(context).edit().putString(KEY_FCM_TOKEN, token).apply()
    }
}
