package com.example.ternakku.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Fungsi bantu validasi input form dan pemformatan harga Rupiah
 * agar sinkron dengan aturan validasi Sequelize & express-validator pada ternak-be.
 */
object ValidationUtils {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateUsername(username: String): String? {
        val trimmed = username.trim()
        return when {
            trimmed.isBlank() -> "Username wajib diisi"
            trimmed.length < 3 -> "Username minimal 3 karakter"
            trimmed.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isBlank() -> "Email wajib diisi"
            !EMAIL_REGEX.matches(trimmed) -> "Format email tidak valid"
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> "Kata sandi wajib diisi"
            password.length < 8 -> "Kata sandi minimal 8 karakter"
            else -> null
        }
    }

    fun validateHarga(hargaText: String): String? {
        val trimmed = hargaText.trim()
        if (trimmed.isBlank()) return "Harga wajib diisi"
        if (!trimmed.all { it.isDigit() }) return "Harga harus berupa angka bulat"
        val longVal = trimmed.toLongOrNull() ?: return "Nominal harga terlalu besar"
        if (longVal <= 0L) return "Harga harus lebih dari 0"
        if (longVal > Int.MAX_VALUE) return "Nominal harga terlalu besar"
        return null
    }

    fun isValidIsoDate(dateText: String): Boolean {
        val trimmed = dateText.trim()
        if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(trimmed)) return false
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(trimmed) != null
        } catch (_: Exception) {
            false
        }
    }

    fun formatRupiah(amount: Int): String {
        val fmt = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
        return "Rp ${fmt.format(amount)}"
    }
}
