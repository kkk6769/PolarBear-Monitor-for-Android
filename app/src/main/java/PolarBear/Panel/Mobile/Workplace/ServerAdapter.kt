package PolarBear.Panel.Mobile.Workplace

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil.load
import PolarBear.Panel.Mobile.Workplace.model.ServerDisplay

class ServerAdapter(
    private val onClick: (ServerDisplay) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_OVERVIEW = 0
        private const val TYPE_SERVER = 1
        private const val TYPE_FOOTER = 2
    }

    private val items = mutableListOf<ServerDisplay>()

    fun submit(list: List<ServerDisplay>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = when {
        items.isEmpty() -> TYPE_SERVER
        position == 0 -> TYPE_OVERVIEW
        position == items.size + 1 -> TYPE_FOOTER
        else -> TYPE_SERVER
    }

    override fun getItemCount(): Int = if (items.isEmpty()) 0 else items.size + 2

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_OVERVIEW -> OverviewVH(inflater.inflate(R.layout.item_overview, parent, false))
            TYPE_FOOTER -> FooterVH(inflater.inflate(R.layout.item_footer, parent, false))
            else -> ServerVH(inflater.inflate(R.layout.item_server, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is OverviewVH -> holder.bind(items)
            is FooterVH -> holder.bind(items.size)
            is ServerVH -> holder.bind(items[position - 1])
        }
    }

    // ---------- Overview ----------
    inner class OverviewVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTotal: TextView = itemView.findViewById(R.id.tv_total)
        private val tvOnline: TextView = itemView.findViewById(R.id.tv_online)
        private val tvOffline: TextView = itemView.findViewById(R.id.tv_offline)
        private val tvNetUp: TextView = itemView.findViewById(R.id.tv_net_up)
        private val tvNetDown: TextView = itemView.findViewById(R.id.tv_net_down)

        fun bind(servers: List<ServerDisplay>) {
            val online = servers.count { it.online }
            val offline = servers.size - online
            var upSpeed = 0L
            var downSpeed = 0L
            var upTransfer = 0L
            var downTransfer = 0L
            servers.forEach { s ->
                s.state?.let {
                    upSpeed += it.netOutSpeed
                    downSpeed += it.netInSpeed
                    upTransfer += it.netOutTransfer
                    downTransfer += it.netInTransfer
                }
            }
            tvTotal.text = servers.size.toString()
            tvOnline.text = online.toString()
            tvOffline.text = offline.toString()
            tvNetUp.text = "↑ ${Format.speed(upSpeed)}  ·  ${Format.bytes(upTransfer)}"
            tvNetDown.text = "↓ ${Format.speed(downSpeed)}  ·  ${Format.bytes(downTransfer)}"
        }
    }

    // ---------- Footer ----------
    inner class FooterVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvFooter: TextView = itemView.findViewById(R.id.tv_footer)
        fun bind(count: Int) {
            tvFooter.text = itemView.context.getString(R.string.app_footer, count)
        }
    }

    // ---------- Server ----------
    inner class ServerVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val pulse: TextView = itemView.findViewById(R.id.tv_pulse)
        private val flag: ImageView = itemView.findViewById(R.id.iv_flag)
        private val name: TextView = itemView.findViewById(R.id.tv_name)
        private val badge: TextView = itemView.findViewById(R.id.tv_badge)
        private val cpuVal: TextView = itemView.findViewById(R.id.tv_cpu)
        private val cpuBar: ProgressBar = itemView.findViewById(R.id.bar_cpu)
        private val memVal: TextView = itemView.findViewById(R.id.tv_mem)
        private val memBar: ProgressBar = itemView.findViewById(R.id.bar_mem)
        private val diskVal: TextView = itemView.findViewById(R.id.tv_disk)
        private val diskBar: ProgressBar = itemView.findViewById(R.id.bar_disk)
        private val up: TextView = itemView.findViewById(R.id.tv_up)
        private val upTotal: TextView = itemView.findViewById(R.id.tv_up_total)
        private val down: TextView = itemView.findViewById(R.id.tv_down)
        private val downTotal: TextView = itemView.findViewById(R.id.tv_down_total)
        private val meta: TextView = itemView.findViewById(R.id.tv_meta)

        fun bind(s: ServerDisplay) {
            val ctx = itemView.context
            val online = s.online
            val green = ContextCompat.getColor(ctx, R.color.green)
            val red = ContextCompat.getColor(ctx, R.color.red)
            val lang = Appearance.currentLang(ctx)

            pulse.setTextColor(if (online) green else red)
            badge.text = ctx.getString(if (online) R.string.card_online else R.string.card_offline)
            badge.setTextColor(if (online) green else red)
            badge.setBackgroundResource(if (online) R.drawable.bg_badge_green else R.drawable.bg_badge_red)
            name.text = s.name.ifBlank { s.ip }

            if (s.ipCode.isNotBlank()) {
                flag.visibility = View.VISIBLE
                flag.load("https://flagcdn.com/24x18/${s.ipCode.lowercase()}.png")
            } else {
                flag.visibility = View.GONE
            }

            cpuVal.text = s.cpuPercent.ifBlank { "--" }
            cpuBar.progress = s.cpuPercent.replace("%", "").toFloatOrNull()?.toInt()?.coerceIn(0, 100) ?: 0
            memVal.text = s.memUsedFmt.ifBlank { "--" }
            memBar.progress = s.memPercent.coerceIn(0, 100)
            diskVal.text = s.diskUsedFmt.ifBlank { "--" }
            diskBar.progress = s.diskPercent.coerceIn(0, 100)

            up.text = "↑ ${s.netOutSpeedFmt.ifBlank { "--" }}"
            upTotal.text = s.netOutTransferFmt
            down.text = "↓ ${s.netInSpeedFmt.ifBlank { "--" }}"
            downTotal.text = s.netInTransferFmt

            val uptime = s.state?.uptime?.let {
                Format.uptime(
                    it,
                    ctx.getString(R.string.time_day),
                    ctx.getString(R.string.time_hour),
                    ctx.getString(R.string.time_min),
                    ctx.getString(R.string.time_sec)
                )
            } ?: ""
            val platform = s.host?.let {
                listOf(it.platform, it.platformVersion).filter { p -> p.isNotBlank() }.joinToString(" ")
            } ?: ""
            val country = Format.country(s.ipCode, lang)
            meta.text = listOf(uptime, platform, country)
                .filter { it.isNotBlank() }
                .joinToString(" · ")

            itemView.alpha = if (online) 1f else 0.6f
            itemView.setOnClickListener { onClick(s) }
        }
    }
}
