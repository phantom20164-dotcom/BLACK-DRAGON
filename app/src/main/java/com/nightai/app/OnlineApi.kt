package com.nightai.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object OnlineApi {

    suspend fun chat(
        base: String,
        token: String,
        messages: JSONArray
    ): String = withContext(Dispatchers.IO) {

        require(base.startsWith("https://") && token.isNotBlank()) {
            "Settings में HTTPS server URL और token भरें।"
        }

        val c = URL(
            base.trimEnd('/') + "/api/chat"
        ).openConnection() as HttpURLConnection

        try {
            c.requestMethod = "POST"
            c.connectTimeout = 10000
            c.readTimeout = 60000
            c.doOutput = true

            c.setRequestProperty(
                "Content-Type", "application/json"
            )
            c.setRequestProperty(
                "Authorization", "Bearer $token"
            )

            val body = JSONObject()
                .put("messages", messages)
                .toString()

            c.outputStream.use {
                it.write(body.toByteArray(Charsets.UTF_8))
            }

            val status = c.responseCode

            val raw = (
                if (status in 200..299)
                    c.inputStream
                else c.errorStream
            )?.bufferedReader()?.use { it.readText() } ?: ""

            val json = try {
                JSONObject(raw)
            } catch (_: Exception) {
                JSONObject()
            }

            if (status !in 200..299) {
                error(json.optString("reply", "Server error ($status)"))
            }

            json.optString("reply").takeIf { it.isNotBlank() }
                ?: error("Server ने खाली जवाब दिया।")

        } finally {
            c.disconnect()
        }
    }
}
