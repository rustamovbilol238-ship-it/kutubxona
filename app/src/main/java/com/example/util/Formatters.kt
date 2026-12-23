package com.example.util

import java.security.MessageDigest
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PasswordHasher {
    private const val SALT = "kutubxona_dark_luxury_v1_"

    fun hash(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((SALT + raw).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

object LibraryConstants {
    val ALL_GENRES = listOf(
        "Barcha janrlar",
        "Badiiy adabiyot",
        "Fantastika",
        "Tarix",
        "Ilmiy",
        "Psixologiya",
        "Biznes",
        "Ta'lim",
        "Boshqa"
    )

    val BOOK_GENRES = ALL_GENRES.drop(1)

    val ORDER_STATUSES = listOf(
        "Yangi",
        "Yo‘lda",
        "Yetkazildi",
        "Bekor qilindi"
    )

    const val TEST_CARD_NUMBER = "8600 0000 0000 0000"
}

object Formatters {
    fun formatUzs(amount: Long): String {
        val nf = NumberFormat.getIntegerInstance(Locale.US)
        return nf.format(amount).replace(',', ' ') + " so‘m"
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun normalizeEmail(email: String): String = email.trim().lowercase(Locale.ROOT)
}
