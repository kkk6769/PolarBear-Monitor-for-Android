package PolarBear.Panel.Mobile.Workplace.model

import com.google.gson.annotations.SerializedName

data class Host(
    @SerializedName("platform") val platform: String = "",
    @SerializedName("platform_version") val platformVersion: String = "",
    @SerializedName("cpu") val cpu: List<String> = emptyList(),
    @SerializedName("mem_total") val memTotal: Long = 0,
    @SerializedName("disk_total") val diskTotal: Long = 0,
    @SerializedName("swap_total") val swapTotal: Long = 0,
    @SerializedName("arch") val arch: String = "",
    @SerializedName("boot_time") val bootTime: Long = 0,
    @SerializedName("version") val version: String = ""
)

data class HostState(
    @SerializedName("cpu") val cpu: Double = 0.0,
    @SerializedName("mem_used") val memUsed: Long = 0,
    @SerializedName("swap_used") val swapUsed: Long = 0,
    @SerializedName("disk_used") val diskUsed: Long = 0,
    @SerializedName("net_in_transfer") val netInTransfer: Long = 0,
    @SerializedName("net_out_transfer") val netOutTransfer: Long = 0,
    @SerializedName("net_in_speed") val netInSpeed: Long = 0,
    @SerializedName("net_out_speed") val netOutSpeed: Long = 0,
    @SerializedName("uptime") val uptime: Long = 0,
    @SerializedName("load1") val load1: Double = 0.0,
    @SerializedName("load5") val load5: Double = 0.0,
    @SerializedName("load15") val load15: Double = 0.0,
    @SerializedName("disk_read_speed") val diskReadSpeed: Long = 0,
    @SerializedName("disk_write_speed") val diskWriteSpeed: Long = 0
)

data class ServerDisplay(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("uuid") val uuid: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("display_index") val displayIndex: Int = 0,
    @SerializedName("note") val note: String = "",
    @SerializedName("online") val online: Boolean = false,
    @SerializedName("last_active") val lastActive: String = "",
    @SerializedName("ip") val ip: String = "",
    @SerializedName("ip_country") val ipCountry: String = "",
    @SerializedName("ip_code") val ipCode: String = "",
    @SerializedName("host") val host: Host? = null,
    @SerializedName("state") val state: HostState? = null,
    @SerializedName("cpu_percent") val cpuPercent: String = "",
    @SerializedName("mem_used_fmt") val memUsedFmt: String = "",
    @SerializedName("mem_total_fmt") val memTotalFmt: String = "",
    @SerializedName("mem_percent") val memPercent: Int = 0,
    @SerializedName("disk_used_fmt") val diskUsedFmt: String = "",
    @SerializedName("disk_total_fmt") val diskTotalFmt: String = "",
    @SerializedName("disk_percent") val diskPercent: Int = 0,
    @SerializedName("net_in_speed_fmt") val netInSpeedFmt: String = "",
    @SerializedName("net_out_speed_fmt") val netOutSpeedFmt: String = "",
    @SerializedName("net_in_transfer_fmt") val netInTransferFmt: String = "",
    @SerializedName("net_out_transfer_fmt") val netOutTransferFmt: String = "",
    @SerializedName("disk_read_speed_fmt") val diskReadSpeedFmt: String = "",
    @SerializedName("disk_write_speed_fmt") val diskWriteSpeedFmt: String = "",
    @SerializedName("uptime_fmt") val uptimeFmt: String = "",
    @SerializedName("load1") val load1: String = "",
    @SerializedName("load5") val load5: String = "",
    @SerializedName("load15") val load15: String = ""
)

data class WsMessage(
    @SerializedName("data") val data: List<ServerDisplay> = emptyList(),
    @SerializedName("now") val now: Long = 0
)
