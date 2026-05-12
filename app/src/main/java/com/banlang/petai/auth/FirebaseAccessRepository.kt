package com.banlang.petai.auth

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.UnknownHostException
import java.net.URL

data class AccessConfig(
    val enabled: Boolean,
    val password: String,
    val version: Int,
    val message: String
)

data class AccessResult(
    val success: Boolean,
    val message: String = ""
)

private class FirebaseAccessException(message: String) : Exception(message)

class FirebaseAccessRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("pet_ai_access", Context.MODE_PRIVATE)

    suspend fun login(password: String): AccessResult {
        if (password.isBlank()) {
            return AccessResult(false, "Nhập mật khẩu nhé!")
        }
        val config = fetchConfig().getOrElse { error ->
            return AccessResult(false, readableFirebaseError(error))
        }
        if (!config.enabled) {
            return AccessResult(false, config.message.ifBlank { "App đang tạm khóa." })
        }
        if (password != config.password) {
            return AccessResult(false, "Sai mật khẩu rồi.")
        }
        prefs.edit()
            .putString(KEY_PASSWORD, password)
            .putInt(KEY_VERSION, config.version)
            .apply()
        return AccessResult(true)
    }

    suspend fun savedSessionIsValid(): AccessResult {
        val savedPassword = prefs.getString(KEY_PASSWORD, null)
        val savedVersion = prefs.getInt(KEY_VERSION, -1)
        if (savedPassword.isNullOrBlank() || savedVersion < 0) {
            return AccessResult(false, "Vui lòng đăng nhập.")
        }

        val config = fetchConfig().getOrElse { error ->
            clearSession()
            return AccessResult(false, readableFirebaseError(error))
        }
        val stillValid = config.enabled &&
            savedPassword == config.password &&
            savedVersion == config.version

        if (!stillValid) {
            clearSession()
            return AccessResult(false, config.message.ifBlank { "Phiên dùng đã hết hạn." })
        }
        return AccessResult(true)
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    private suspend fun fetchConfig(): Result<AccessConfig> = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(CONFIG_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                useCaches = false
            }
            try {
                if (connection.responseCode !in 200..299) {
                    val errorText = connection.errorStream
                        ?.bufferedReader()
                        ?.use { it.readText() }
                        .orEmpty()
                    throw FirebaseAccessException(firebaseErrorMessage(connection.responseCode, errorText))
                }
                val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(jsonText)
                AccessConfig(
                    enabled = json.optBoolean("enabled", false),
                    password = json.optString("password", ""),
                    version = json.optInt("version", 1),
                    message = json.optString("message", "")
                )
            } finally {
                connection.disconnect()
            }
        }
    }

    companion object {
        private const val KEY_PASSWORD = "password"
        private const val KEY_VERSION = "version"

        const val CONFIG_URL = "https://xonvccna8-default-rtdb.asia-southeast1.firebasedatabase.app/pet_ai_access.json"

        private fun readableFirebaseError(error: Throwable): String {
            return when (error) {
                is UnknownHostException ->
                    "Thiết bị chưa có mạng hoặc DNS. Bật Wi-Fi/dữ liệu rồi thử lại."
                else ->
                    error.message ?: "Không đọc được Firebase. Kiểm tra mạng hoặc quyền đọc database."
            }
        }

        private fun firebaseErrorMessage(responseCode: Int, errorText: String): String {
            return when {
                responseCode == 401 || responseCode == 403 || errorText.contains("Permission denied", ignoreCase = true) ->
                    "Firebase đang chặn quyền đọc. Vào Realtime Database > Rules và bật .read cho pet_ai_access."
                responseCode == 404 ->
                    "Không tìm thấy node pet_ai_access trên Firebase."
                else ->
                    "Không đọc được Firebase. Mã lỗi: $responseCode."
            }
        }
    }
}
