package com.example.data

import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object WebhookClient {
    suspend fun sendPayload(
        webhookUrl: String,
        telegramChatId: String,
        summaryTitle: String,
        payloadJson: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = webhookUrl.trim()
            require(cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) {
                "Webhook URL must start with https:// or http://"
            }

            val isTelegram = cleanUrl.contains("api.telegram.org/bot") && cleanUrl.contains("sendMessage")
            val bodyToSend = if (isTelegram) {
                require(telegramChatId.isNotBlank()) {
                    "Add your Telegram Chat ID in Settings before sending to Telegram."
                }
                JSONObject().apply {
                    put("chat_id", telegramChatId.trim())
                    put("text", summaryTitle.take(3800))
                }.toString()
            } else {
                payloadJson
            }

            val connection = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 20_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            try {
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(bodyToSend)
                    writer.flush()
                }
                val code = connection.responseCode
                if (code !in 200..299) {
                    val errText = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    throw IllegalStateException("Webhook returned HTTP $code ${errText.take(120)}".trim())
                }
                if (isTelegram) "Sent to Telegram (HTTP $code)" else "Sent to Webhook (HTTP $code)"
            } finally {
                connection.disconnect()
            }
        }
    }
}
