package PolarBear.Panel.Mobile.Workplace

import android.content.Context
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * 拉取 FCM token 并上报到 Dashboard 的 /api/v1/push/register。
 *
 * 注意：不要用「token 已存在」做去重短路——否则首次上报失败后永远不再重试。
 * 这里改成「只要 token + 地址都就绪就上报」，由后端按 token 幂等去重。
 */
object PushRegistrar {
    private const val TAG = "PushRegistrar"

    private data class RegisterRequest(val token: String, val platform: String)

    private val JSON = "application/json; charset=utf-8".toMediaType()
    private val gson = Gson()
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun ensureTokenAndReport(context: Context) {
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    if (token.isNullOrBlank()) {
                        Log.w(TAG, "token empty")
                        return@addOnCompleteListener
                    }
                    Prefs.setFcmToken(context, token)
                    Log.i(TAG, "token ready: ${token.take(12)}...")
                    reportIfNeeded(context)
                } else {
                    Log.w(TAG, "getToken failed", task.exception)
                }
            }
    }

    /**
     * 在「token 就绪」或「设置里保存 dashboard 地址」后调用。
     * token / 地址任一未就绪则跳过（下次再调）。
     */
    fun reportIfNeeded(context: Context) {
        val base = Prefs.getDashboardUrl(context) ?: run {
            Log.w(TAG, "dashboard url not set, skip report")
            return
        }
        val token = Prefs.getFcmToken(context) ?: run {
            Log.w(TAG, "fcm token not ready, skip report")
            return
        }
        report(base, token)
    }

    private fun report(base: String, token: String) {
        val body = gson.toJson(RegisterRequest(token, "android"))
        val req = Request.Builder()
            .url("$base/api/v1/push/register")
            .post(body.toRequestBody(JSON))
            .build()
        client.newCall(req).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                Log.w(TAG, "report error: ${e.message}", e)
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                response.use { resp ->
                    val respBody = resp.body?.string() ?: ""
                    Log.i(TAG, "report http=${resp.code} resp=$respBody")
                }
            }
        })
    }
}
