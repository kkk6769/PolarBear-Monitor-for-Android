package PolarBear.Panel.Mobile.Workplace

import java.util.Locale

object Format {
    fun bytes(b: Long): String {
        if (b == 0L) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB", "PB")
        var value = b.toDouble()
        var i = 0
        while (value >= 1024.0 && i < units.size - 1) {
            value /= 1024.0
            i++
        }
        return String.format(Locale.US, if (i == 0) "%.0f %s" else "%.1f %s", value, units[i])
    }

    fun speed(bps: Long): String = bytes(bps) + "/s"

    /**
     * 对齐 web 前端 formatUptime：
     * <60s → "Xs"；<1h → "Xm"；有天数 → "Xd Yh"；否则 "Xh Ym"。
     */
    fun uptime(sec: Long, d: String, h: String, m: String, s: String): String {
        val seconds = if (sec < 0) 0 else sec
        return when {
            seconds < 60 -> "$seconds$s"
            seconds < 3600 -> "${seconds / 60}$m"
            else -> {
                val days = seconds / 86400
                val hours = (seconds % 86400) / 3600
                if (days > 0) "${days}$d ${hours}$h"
                else "${seconds / 3600}$h ${(seconds % 3600) / 60}$m"
            }
        }
    }

    /** 根据国家代码返回本地化国家名（zh → 简体中文，其余 → 英文）。 */
    fun country(code: String, lang: String): String {
        if (code.isBlank()) return ""
        return try {
            val locale = if (lang == "zh") Locale.SIMPLIFIED_CHINESE else Locale.US
            val name = Locale.Builder().setRegion(code).build().getDisplayCountry(locale)
            name.ifBlank { code }
        } catch (e: Exception) {
            code
        }
    }
}
