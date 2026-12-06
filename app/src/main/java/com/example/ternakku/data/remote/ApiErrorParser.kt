package com.example.ternakku.data.remote

import org.json.JSONObject

/**
 * Mengurai pesan error JSON dari backend Express/Sequelize,
 * baik format tunggal `{ "message": "..." }` maupun array `{ "errors": [{ "msg": "..." }] }`.
 */
fun parseApiError(rawBody: String?, fallback: String): String {
    if (rawBody.isNullOrBlank()) return fallback
    return try {
        val json = JSONObject(rawBody)
        when {
            json.has("errors") -> {
                val arr = json.optJSONArray("errors")
                if (arr != null && arr.length() > 0) {
                    val first = arr.optJSONObject(0)
                    first?.optString("msg")?.takeIf { it.isNotBlank() } ?: fallback
                } else {
                    fallback
                }
            }
            json.has("message") -> json.optString("message").takeIf { it.isNotBlank() } ?: fallback
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
