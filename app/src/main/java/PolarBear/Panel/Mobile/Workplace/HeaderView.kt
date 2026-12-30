package PolarBear.Panel.Mobile.Workplace

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import PolarBear.Panel.Mobile.Workplace.net.Repository

class HeaderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private val tvClock: TextView
    private val tvOnlineCount: TextView
    private val tvDot: TextView
    private val langZh: TextView
    private val langEn: TextView
    private val btnTheme: ImageButton

    private val mainHandler = Handler(Looper.getMainLooper())
    private val clockRunnable = object : Runnable {
        override fun run() {
            val lang = Appearance.currentLang(context)
            val pattern = if (lang == "zh") "HH:mm:ss" else "HH:mm:ss"
            tvClock.text = SimpleDateFormat(pattern, Locale.US).format(Date())
            mainHandler.postDelayed(this, 1000)
        }
    }

    private val repoListener = object : Repository.Listener {
        override fun onData() = updateStats()
        override fun onConnection(connected: Boolean) = updateStats()
    }

    init {
        LayoutInflater.from(context).inflate(R.layout.view_header, this, true)
        tvClock = findViewById(R.id.tv_clock)
        tvOnlineCount = findViewById(R.id.tv_online_count)
        tvDot = findViewById(R.id.tv_dot)
        langZh = findViewById(R.id.lang_zh)
        langEn = findViewById(R.id.lang_en)
        btnTheme = findViewById(R.id.btn_theme)

        findViewById<ImageButton>(R.id.btn_settings).setOnClickListener {
            context.startActivity(Intent(context, SettingsActivity::class.java))
        }
        btnTheme.setOnClickListener { Appearance.toggleTheme(context) }
        langZh.setOnClickListener { if (Appearance.currentLang(context) != "zh") Appearance.toggleLang(context) }
        langEn.setOnClickListener { if (Appearance.currentLang(context) != "en") Appearance.toggleLang(context) }

        refreshStatic()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        Repository.addListener(repoListener)
        updateStats()
        mainHandler.removeCallbacks(clockRunnable)
        mainHandler.post(clockRunnable)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        Repository.removeListener(repoListener)
        mainHandler.removeCallbacks(clockRunnable)
    }

    private fun refreshStatic() {
        val lang = Appearance.currentLang(context)
        val green = ContextCompat.getColor(context, R.color.green)
        val accent = ContextCompat.getColor(context, R.color.accent)
        val muted = ContextCompat.getColor(context, R.color.muted_fg)
        val fg = ContextCompat.getColor(context, R.color.fg)

        langZh.setTextColor(if (lang == "zh") accent else muted)
        langEn.setTextColor(if (lang == "en") accent else muted)
        langZh.setBackgroundResource(if (lang == "zh") R.drawable.bg_seg_active else 0)
        langEn.setBackgroundResource(if (lang == "en") R.drawable.bg_seg_active else 0)
        langZh.typeface = if (lang == "zh") Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        langEn.typeface = if (lang == "en") Typeface.DEFAULT_BOLD else Typeface.DEFAULT

        btnTheme.setImageResource(if (Appearance.isDark(context)) R.drawable.ic_sun else R.drawable.ic_moon)

        tvOnlineCount.setTextColor(fg)
        tvDot.setTextColor(green)
    }

    private fun updateStats() {
        val servers = Repository.servers
        val online = servers.count { it.online }
        val total = servers.size
        tvOnlineCount.text = context.getString(R.string.online_count, online, total)
        val dotColor = if (Repository.connected) R.color.green else R.color.red
        tvDot.setTextColor(ContextCompat.getColor(context, dotColor))
    }
}
