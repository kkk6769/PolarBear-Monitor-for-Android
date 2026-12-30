package PolarBear.Panel.Mobile.Workplace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import coil.load
import PolarBear.Panel.Mobile.Workplace.model.ServerDisplay
import PolarBear.Panel.Mobile.Workplace.net.Repository

class ServerDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "server_id"
    }

    private data class Point(
        val cpu: Float, val mem: Float, val swap: Float, val disk: Float,
        val netIn: Float, val netOut: Float
    )

    private var serverId: Long = -1

    private lateinit var infoContainer: LinearLayout
    private lateinit var chartsContainer: LinearLayout
    private lateinit var tvCollecting: TextView
    private lateinit var tvName: TextView
    private lateinit var tvBadge: TextView
    private lateinit var ivFlag: ImageView

    private val infoValueViews = mutableMapOf<String, TextView>()

    private lateinit var chartCpu: AreaChartView
    private lateinit var chartMemSwap: AreaChartView
    private lateinit var chartDisk: AreaChartView
    private lateinit var chartNetOut: AreaChartView
    private lateinit var chartNetIn: AreaChartView

    private val green by lazy { ContextCompat.getColor(this, R.color.green) }
    private val red by lazy { ContextCompat.getColor(this, R.color.red) }
    private val yellow by lazy { ContextCompat.getColor(this, R.color.yellow) }
    private val blue by lazy { ContextCompat.getColor(this, R.color.blue) }
    private val purple by lazy { ContextCompat.getColor(this, R.color.purple) }
    private val lightblue by lazy { ContextCompat.getColor(this, R.color.lightblue) }

    private val repoListener = object : Repository.Listener {
        override fun onData() = refresh()
        override fun onConnection(connected: Boolean) = Unit
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_server_detail)
        applySystemBarsPadding(findViewById(R.id.root))

        serverId = intent.getLongExtra(EXTRA_ID, -1)

        infoContainer = findViewById(R.id.info_container)
        chartsContainer = findViewById(R.id.charts_container)
        tvCollecting = findViewById(R.id.tv_collecting)
        tvName = findViewById(R.id.tv_name)
        tvBadge = findViewById(R.id.tv_badge)
        ivFlag = findViewById(R.id.iv_flag)

        findViewById<View>(R.id.btn_back).setOnClickListener { finish() }

        buildInfoStructure()
        buildCharts()
    }

    override fun onResume() {
        super.onResume()
        Repository.addListener(repoListener)
        refresh()
    }

    override fun onPause() {
        super.onPause()
        Repository.removeListener(repoListener)
    }

    private fun refresh() {
        val server = Repository.servers.find { it.id == serverId }
        if (server == null) {
            tvCollecting.visibility = View.VISIBLE
            tvCollecting.text = getString(R.string.detail_not_found)
            infoContainer.visibility = View.GONE
            chartsContainer.visibility = View.GONE
            return
        }
        tvCollecting.visibility = View.GONE
        infoContainer.visibility = View.VISIBLE

        val lang = Appearance.currentLang(this)
        tvName.text = server.name.ifBlank { server.ip }
        if (server.ipCode.isNotBlank()) {
            ivFlag.visibility = View.VISIBLE
            ivFlag.load("https://flagcdn.com/24x18/${server.ipCode.lowercase()}.png")
        } else {
            ivFlag.visibility = View.GONE
        }
        val online = server.online
        tvBadge.text = getString(if (online) R.string.card_online else R.string.card_offline)
        tvBadge.setTextColor(if (online) green else red)
        tvBadge.setBackgroundResource(if (online) R.drawable.bg_badge_green else R.drawable.bg_badge_red)

        updateInfo(server, lang)

        val pts = buildPoints()
        if (pts.size < 2) {
            tvCollecting.visibility = View.VISIBLE
            tvCollecting.text = getString(R.string.detail_collecting)
            chartsContainer.visibility = View.GONE
        } else {
            tvCollecting.visibility = View.GONE
            chartsContainer.visibility = View.VISIBLE
            updateCharts(pts)
        }
    }

    // ---------- Info ----------
    private fun buildInfoStructure() {
        val spec = listOf(
            "uptime" to getString(R.string.detail_uptime),
            "arch" to getString(R.string.detail_arch),
            "mem" to getString(R.string.detail_mem_total),
            "disk" to getString(R.string.detail_disk_total),
            "region" to getString(R.string.detail_region),
            "os" to getString(R.string.detail_os),
            "cpu" to getString(R.string.detail_cpu),
            "load" to getString(R.string.detail_load),
            "upload" to getString(R.string.detail_upload),
            "download" to getString(R.string.detail_download)
        )
        infoContainer.removeAllViews()
        infoValueViews.clear()
        var i = 0
        while (i < spec.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(10) }
            }
            addInfoCell(row, spec[i].first, spec[i].second)
            if (i + 1 < spec.size) addInfoCell(row, spec[i + 1].first, spec[i + 1].second)
            else addEmptyCell(row)
            infoContainer.addView(row)
            i += 2
        }
    }

    private fun addInfoCell(row: LinearLayout, key: String, label: String) {
        val cell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setPadding(dp(2), 0, dp(2), 0)
        }
        val lbl = TextView(this).apply {
            text = label
            setTextColor(ContextCompat.getColor(this@ServerDetailActivity, R.color.muted_fg))
            textSize = 11f
        }
        val value = TextView(this).apply {
            text = "--"
            setTextColor(ContextCompat.getColor(this@ServerDetailActivity, R.color.fg))
            textSize = 13f
        }
        cell.addView(lbl)
        cell.addView(value)
        row.addView(cell)
        infoValueViews[key] = value
    }

    private fun addEmptyCell(row: LinearLayout) {
        val cell = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        row.addView(cell)
    }

    private fun updateInfo(s: ServerDisplay, lang: String) {
        val h = s.host
        val st = s.state
        infoValueViews["uptime"]?.text = st?.uptime?.let {
            Format.uptime(it, getString(R.string.time_day), getString(R.string.time_hour), getString(R.string.time_min), getString(R.string.time_sec))
        } ?: "--"
        infoValueViews["arch"]?.text = h?.arch?.ifBlank { "--" } ?: "--"
        infoValueViews["mem"]?.text = if (h != null && h.memTotal > 0) Format.bytes(h.memTotal) else "--"
        infoValueViews["disk"]?.text = if (h != null && h.diskTotal > 0) Format.bytes(h.diskTotal) else "--"
        infoValueViews["region"]?.text = Format.country(s.ipCode, lang).ifBlank { "--" }
        infoValueViews["os"]?.text = h?.let {
            listOf(it.platform, it.platformVersion).filter { p -> p.isNotBlank() }.joinToString(" ")
        }?.ifBlank { "--" } ?: "--"
        infoValueViews["cpu"]?.text = h?.cpu?.firstOrNull()?.ifBlank { "--" } ?: "--"
        infoValueViews["load"]?.text = if (st != null) "${s.load1} / ${s.load5} / ${s.load15}" else "--"
        infoValueViews["upload"]?.text = st?.let { Format.bytes(it.netOutTransfer) } ?: "--"
        infoValueViews["download"]?.text = st?.let { Format.bytes(it.netInTransfer) } ?: "--"
    }

    // ---------- Charts ----------
    private fun buildCharts() {
        chartCpu = addChart(getString(R.string.chart_cpu))
        chartMemSwap = addChart(getString(R.string.chart_mem_swap))
        chartDisk = addChart(getString(R.string.chart_disk))
        chartNetOut = addChart(getString(R.string.chart_net_out))
        chartNetIn = addChart(getString(R.string.chart_net_in))
    }

    private fun addChart(title: String): AreaChartView {
        val card = LayoutInflater.from(this).inflate(R.layout.item_chart, chartsContainer, false)
        card.findViewById<TextView>(R.id.tv_chart_title).text = title
        chartsContainer.addView(card)
        return card.findViewById(R.id.chart_view)
    }

    private fun buildPoints(): List<Point> {
        val cutoff = System.currentTimeMillis() / 1000 - 60
        val out = mutableListOf<Point>()
        for (msg in Repository.history) {
            if (msg.now < cutoff) continue
            val s = msg.data?.find { it.id == serverId } ?: continue
            val st = s.state ?: continue
            val swapTotal = s.host?.swapTotal ?: 0L
            out.add(
                Point(
                    cpu = s.cpuPercent.replace("%", "").toFloatOrNull() ?: 0f,
                    mem = s.memPercent.toFloat(),
                    swap = if (swapTotal > 0) st.swapUsed.toFloat() / swapTotal * 100f else 0f,
                    disk = s.diskPercent.toFloat(),
                    netIn = st.netInSpeed / 1024f,
                    netOut = st.netOutSpeed / 1024f
                )
            )
        }
        return out
    }

    private fun updateCharts(pts: List<Point>) {
        chartCpu.yMin = 0f; chartCpu.yMax = 100f; chartCpu.autoDomain = false
        chartCpu.series = listOf(AreaChartView.Series(green, pts.map { it.cpu }))

        chartMemSwap.yMin = 0f; chartMemSwap.yMax = 100f; chartMemSwap.autoDomain = false
        chartMemSwap.series = listOf(
            AreaChartView.Series(yellow, pts.map { it.mem }),
            AreaChartView.Series(red, pts.map { it.swap })
        )

        chartDisk.yMin = 0f; chartDisk.yMax = 100f; chartDisk.autoDomain = false
        chartDisk.series = listOf(AreaChartView.Series(blue, pts.map { it.disk }))

        chartNetOut.autoDomain = true
        chartNetOut.series = listOf(AreaChartView.Series(purple, pts.map { it.netOut }))

        chartNetIn.autoDomain = true
        chartNetIn.series = listOf(AreaChartView.Series(lightblue, pts.map { it.netIn }))
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
