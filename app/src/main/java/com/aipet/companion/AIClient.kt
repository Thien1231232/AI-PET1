package com.aipet.companion

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class PetReply(val text: String, val emotion: String)

object AIClient {
    // Termux Flask server must be running on this same phone.
    private const val CHAT_URL = "http://127.0.0.1:8765/chat"
    private const val PROACTIVE_URL = "http://127.0.0.1:8765/proactive"

    fun chat(message: String): PetReply = post(CHAT_URL, JSONObject().put("message", message))
    fun proactive(): PetReply = get(PROACTIVE_URL)

    private fun post(url: String, body: JSONObject): PetReply {
        val connection = (URL(url).openConnection() as HttpURLConnection)
        return try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 10000
            connection.readTimeout = 90000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val raw = stream.bufferedReader().use { it.readText() }
            val json = JSONObject(raw)
            PetReply(json.optString("reply", "Mình chưa nhận được câu trả lời."), json.optString("emotion", "happy"))
        } finally {
            connection.disconnect()
        }
    }

    private fun get(url: String): PetReply {
        val connection = (URL(url).openConnection() as HttpURLConnection)
        return try {
            connection.connectTimeout = 10000
            connection.readTimeout = 90000
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val json = JSONObject(stream.bufferedReader().use { it.readText() })
            PetReply(json.optString("reply", ""), json.optString("emotion", "happy"))
        } finally {
            connection.disconnect()
        }
    }
}
