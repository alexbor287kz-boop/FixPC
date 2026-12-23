package com.example.fixpc.repository

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class AIRepository {

    // Действующий API-ключ Gemini:
    var geminiApiKey: String = ""

    fun initApiKey(context: Context) {
        val prefs = context.getSharedPreferences("fixpc_prefs", Context.MODE_PRIVATE)
        prefs.edit().remove("gemini_api_key").apply()
    }

    fun saveApiKey(context: Context, key: String) {
        geminiApiKey = key
        val prefs = context.getSharedPreferences("fixpc_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("gemini_api_key", key).apply()
    }

    suspend fun analyzeProblem(
        userDescription: String,
        isQuickMode: Boolean = false,
        pcContext: String? = null
    ): String {
        val apiKey = geminiApiKey.trim()

        if (apiKey.isBlank()) {
            return "Ошибка: API ключ Google Gemini не указан."
        }

        val errorsList = mutableListOf<String>()
        val modelsToTry = listOf(
            "gemini-3.5-flash-lite",
            "gemini-3.5-flash",
            "gemini-flash-latest"
        )

        val contextPrefix = if (!pcContext.isNullOrBlank()) {
            "$pcContext\n\nУчитывай эти характеристики компьютера при анализе проблемы и формировании решения.\n\n"
        } else ""

        val prompt = if (isQuickMode) {
            """
                Ты — сервисный инженер FixPC.
                $contextPrefix
                Дай КРАТКИЙ, лаконичный и быстрый совет в 1-3 предложениях на русском языке без длинных вступлений.
                НЕ используй звездочки (* или **) или разметку Markdown.
                
                Проблема пользователя: "$userDescription"
            """.trimIndent()
        } else {
            """
                Ты — опытный и дружелюбный сервисный инженер по ремонту и настройке компьютеров (FixPC).
                $contextPrefix
                Дай ПОЛНЫЙ, понятный и пошаговый совет на русском языке по решению проблемы пользователя.
                
                СТРОГИЕ ПРАВИЛА ОФОРМЛЕНИЯ ОТВЕТА:
                1. Пиши понятным, живым и простым человеческим языком, как вежливый мастер в диалоге.
                2. КАТЕГОРИЧЕСКИ НЕ используй звездочки (* или **), решетки (#), обратные кавычки (`) или разметку Markdown.
                3. Если нужен список, используй обычные цифры (1., 2., 3.) или дефисы (-).
                4. Разделяй текст обычными читаемыми абзацами.
                
                Проблема пользователя: "$userDescription"
            """.trimIndent()
        }

        for (modelName in modelsToTry) {
            for (attempt in 1..2) {
                try {
                    val resultText = callGeminiRestApi(apiKey, modelName, prompt)
                    if (resultText.isNotBlank()) {
                        Log.d("AIRepository", "Успешный ответ от Gemini ($modelName)")
                        return cleanHumanText(resultText)
                    }
                } catch (e: Exception) {
                    val errMsg = e.localizedMessage ?: e.message ?: e.javaClass.simpleName
                    Log.e("AIRepository", "Ошибка Gemini ($modelName, попытка $attempt): $errMsg", e)

                    if (errMsg.contains("high demand", ignoreCase = true) || errMsg.contains("429") || errMsg.contains("503") || errMsg.contains("timeout", ignoreCase = true)) {
                        if (attempt < 2) {
                            delay(2000)
                            continue
                        }
                    }

                    if (errMsg.contains("API key not valid", ignoreCase = true) || errMsg.contains("INVALID_ARGUMENT", ignoreCase = true)) {
                        return """
                            Ошибка Google Gemini: Недействительный API-ключ (API key not valid).
                            
                            Сервер Google отклонил ключ: "$apiKey"
                            
                            Как получить настоящий бесплатный ключ Gemini:
                            1. Перейдите на сайт https://aistudio.google.com/app/apikey
                            2. Нажмите кнопку "Create API key"
                            3. Скопируйте новый ключ и вставьте его в AIRepository.kt
                        """.trimIndent()
                    }

                    errorsList.add("[$modelName]: $errMsg")
                    break
                }
            }
        }

        return "Ошибка обращения к Google Gemini API:\n\n• " + errorsList.joinToString("\n\n• ")
    }

    private fun cleanHumanText(text: String): String {
        return text
            .replace("**", "")
            .replace("###", "")
            .replace("##", "")
            .replace("#", "")
            .replace("`", "")
            .replace("* ", "• ")
            .replace("*", "")
            .replace("\n\n\n", "\n\n")
            .trim()
    }

    private suspend fun callGeminiRestApi(apiKey: String, modelName: String, promptText: String): String {
        return withContext(Dispatchers.IO) {
            val urlString = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
            val url = URL(urlString)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.setRequestProperty("X-goog-api-key", apiKey)
            conn.doOutput = true
            conn.connectTimeout = 60000
            conn.readTimeout = 60000

            val requestJson = JSONObject().apply {
                val partsArray = JSONArray().put(JSONObject().put("text", promptText))
                val contentsArray = JSONArray().put(JSONObject().put("parts", partsArray))
                put("contents", contentsArray)

                val genConfig = JSONObject().apply {
                    put("maxOutputTokens", 2048)
                    put("temperature", 0.7)
                }
                put("generationConfig", genConfig)
            }

            OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                writer.write(requestJson.toString())
                writer.flush()
            }

            val responseCode = conn.responseCode
            val stream = if (responseCode == HttpURLConnection.HTTP_OK) {
                conn.inputStream
            } else {
                conn.errorStream
            }

            val responseString = stream?.bufferedReader()?.use { it.readText() } ?: ""

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val jsonObj = JSONObject(responseString)
                val candidates = jsonObj.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val text = parts.getJSONObject(0).optString("text")
                        if (text.isNotBlank()) {
                            return@withContext text
                        }
                    }
                }
                throw Exception("Сервер вернул ответ без текста")
            } else {
                val errorMsg = try {
                    val jsonErr = JSONObject(responseString)
                    jsonErr.optJSONObject("error")?.optString("message") ?: responseString
                } catch (e: Exception) {
                    responseString
                }
                throw Exception(errorMsg)
            }
        }
    }
}
