package tm.vitosamin.router

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class UbusException(message: String) : Exception(message)

class UbusClient(host: String) {
    private val base = normalize(host)
    private val http = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .build()
    private var session: String? = null
    private var nextId = 1

    private fun normalize(value: String): String {
        var h = value.trim()
        if (h.isEmpty()) throw UbusException("Адрес роутера пуст")
        if (!h.startsWith("http://") && !h.startsWith("https://")) h = "http://$h"
        return h.trimEnd('/')
    }

    suspend fun login(username: String, password: String): String = withContext(Dispatchers.IO) {
        val args = JSONObject().put("username", username).put("password", password)
        val data = rpc("session", "login", args, "00000000000000000000000000000000")
        val token = data.optString("ubus_rpc_session")
        if (token.isBlank()) throw UbusException("Роутер не выдал сессию ubus")
        session = token
        token
    }

    suspend fun call(obj: String, method: String, args: JSONObject = JSONObject()): JSONObject = withContext(Dispatchers.IO) {
        val token = session ?: throw UbusException("Нет сессии")
        rpc(obj, method, args, token)
    }

    private fun rpc(obj: String, method: String, args: JSONObject, sessionId: String): JSONObject {
        val params = JSONArray().put(sessionId).put(obj).put(method).put(args)
        val body = JSONObject()
            .put("jsonrpc", "2.0")
            .put("id", nextId++)
            .put("method", "call")
            .put("params", params)
            .toString()
            .toRequestBody("application/json".toMediaType())
        val request = Request.Builder().url("$base/ubus").post(body).build()
        val response = try {
            http.newCall(request).execute()
        } catch (e: Exception) {
            throw UbusException("Нет связи с роутером: ${e.message ?: e.javaClass.simpleName}")
        }
        return response.use { r ->
            val text = r.body?.string().orEmpty()
            if (!r.isSuccessful) throw UbusException("ubus HTTP ${r.code}")
            val root = try { JSONObject(text) } catch (e: Exception) { throw UbusException("Некорректный ответ ubus") }
            val result = root.optJSONArray("result") ?: throw UbusException("В ответе ubus нет result")
            val code = result.optInt(0, -1)
            if (code != 0) {
                val err = result.optString(1, "ошибка $code")
                throw UbusException("ubus: $err ($code)")
            }
            result.optJSONObject(1) ?: throw UbusException("Пустой ответ ubus")
        }
    }
}
