package PolarBear.Panel.Mobile.Workplace

import android.os.Bundle
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import PolarBear.Panel.Mobile.Workplace.net.Repository

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        applySystemBarsPadding(findViewById(R.id.root))

        findViewById<android.view.View>(R.id.btn_back).setOnClickListener { finish() }

        val etUrl = findViewById<EditText>(R.id.et_url)
        etUrl.setText(Prefs.getDashboardUrl(this) ?: "")

        findViewById<android.view.View>(R.id.btn_save).setOnClickListener {
            val url = etUrl.text.toString().trim().trimEnd('/')
            if (url.isBlank() || !(url.startsWith("http://") || url.startsWith("https://"))) {
                Toast.makeText(this, R.string.msg_invalid_url, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Prefs.setDashboardUrl(this, url)
            Repository.setBaseUrl(url)
            PushRegistrar.reportIfNeeded(this)
            Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show()
            finish()
        }

        // 主题
        val themeGroup = findViewById<RadioGroup>(R.id.theme_group)
        when (Prefs.getTheme(this)) {
            "light" -> R.id.theme_light
            "dark" -> R.id.theme_dark
            else -> R.id.theme_system
        }.let { themeGroup.check(it) }
        themeGroup.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                R.id.theme_light -> "light"
                R.id.theme_dark -> "dark"
                else -> "system"
            }
            if (Prefs.getTheme(this) != mode) {
                Prefs.setTheme(this, mode)
                Appearance.applyTheme(this)
            }
        }

        // 语言
        val langGroup = findViewById<RadioGroup>(R.id.lang_group)
        (if (Prefs.getLang(this) == "en") R.id.lang_en else R.id.lang_zh).let { langGroup.check(it) }
        langGroup.setOnCheckedChangeListener { _, checkedId ->
            val lang = if (checkedId == R.id.lang_en) "en" else "zh"
            if (Prefs.getLang(this) != lang) {
                Prefs.setLang(this, lang)
                Appearance.applyLang(this)
            }
        }
    }
}
