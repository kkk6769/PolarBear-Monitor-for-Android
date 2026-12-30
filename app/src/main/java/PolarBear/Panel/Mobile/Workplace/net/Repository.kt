package PolarBear.Panel.Mobile.Workplace.net

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import PolarBear.Panel.Mobile.Workplace.model.ServerDisplay
import PolarBear.Panel.Mobile.Workplace.model.WsMessage

/**
 * 全局单例数据仓库：REST 初始加载 + WebSocket 实时推送 + 历史记录（供图表使用）。
 * 回调统一派发到主线程。
 */
object Repository {
    interface Listener {
        fun onData()
        fun onConnection(connected: Boolean)
    }

    private val main = Handler(Looper.getMainLooper())
    private val gson = Gson()
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .pingInterval(15, TimeUnit.SECONDS)
        .build()

    @Volatile
    var servers: List<ServerDisplay> = emptyList()
        private set

    @Volatile
    var connected: Boolean = false
        private set

    @Volatile
    var baseUrl: String? = null
        private set

    private val historyDeque = ArrayDeque<WsMessage>()
    private val listeners = CopyOnWriteArrayList<Listener>()
    private var webSocket: WebSocket? = null
    private var reconnectPending = false
    private var started = false

    val history: List<WsMessage>
        get() = synchronized(historyDeque) { historyDeque.toList() }

    fun setBaseUrl(url: String?) {
        baseUrl = url?.trim()?.trimEnd('/')?.takeIf { it.isNotBlank() }
        restart()
    }

    fun start() {
        if (started) return
        started = true
        connect()
    }

    fun stop() {
        started = false
        main.removeCallbacksAndMessages(null)
        webSocket?.close(1000, null)
        webSocket = null
    }

    fun addListener(l: Listener) {
        listeners.add(l)
    }

    fun removeListener(l: Listener) {
        listeners.remove(l)
    }

    private fun restart() {
        webSocket?.close(1000, null)
        webSocket = null
        fetchServers()
        connect()
    }

    private fun connect() {
        if (!started) return
        val url = baseUrl ?: return
        val wsUrl = url.replaceFirst("http", "ws") + "/ws"
        val request = Request.Builder().url(wsUrl).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                setConnected(true)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val msg = gson.fromJson(text, WsMessage::class.java)
                    onMessage(msg)
                } catch (e: Exception) {
                    Log.w("Repository", "ws parse error", e)
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                setConnected(false)
                scheduleReconnect()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.w("Repository", "ws failure", t)
                setConnected(false)
                scheduleReconnect()
            }
        })
    }

    private fun onMessage(msg: WsMessage) {
        servers = msg.data ?: emptyList()
        synchronized(historyDeque) {
            historyDeque.addLast(msg)
            while (historyDeque.size > 300) historyDeque.removeFirst()
        }
        dispatchData()
    }

    private fun setConnected(c: Boolean) {
        if (connected != c) {
            connected = c
            main.post { for (l in listeners) l.onConnection(c) }
        }
    }

    private fun scheduleReconnect() {
        if (!started || reconnectPending) return
        reconnectPending = true
        main.postDelayed({
            reconnectPending = false
            connect()
        }, 2000)
    }

    fun fetchServers() {
        val url = baseUrl ?: return
        val req = Request.Builder().url("$url/api/v1/servers").build()
        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.w("Repository", "rest failure", e)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body?.string() ?: return
                        try {
                            val type = object : TypeToken<List<ServerDisplay>>() {}.type
                            val list: List<ServerDisplay> = gson.fromJson(body, type)
                            servers = list
                            dispatchData()
                        } catch (e: Exception) {
                            Log.w("Repository", "rest parse error", e)
                        }
                    }
                }
            }
        })
    }

    private fun dispatchData() {
        main.post { for (l in listeners) l.onData() }
    }
}
