package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val role: String, // "admin" or "user"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String,
    val genre: String,
    val description: String,
    val pageCount: Int,
    val priceUzs: Long,
    val coverKey: String? = null,
    val pdfPath: String? = null,
    val totalCopies: Int = 3,
    val availableCopies: Int = 3,
    val isFeatured: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reading_progress",
    primaryKeys = ["userId", "bookId"]
)
data class ReadingProgressEntity(
    val userId: Long,
    val bookId: Long,
    val lastPage: Int,
    val totalPages: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "favorites",
    primaryKeys = ["userId", "bookId"]
)
data class FavoriteEntity(
    val userId: Long,
    val bookId: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val bookId: Long,
    val reservedAt: Long = System.currentTimeMillis(),
    val status: String = STATUS_ACTIVE
) {
    companion object {
        const val STATUS_ACTIVE = "ACTIVE"
        const val STATUS_RETURNED = "RETURNED"
    }
}

@Entity(
    tableName = "cart_items",
    primaryKeys = ["userId", "bookId"]
)
data class CartItemEntity(
    val userId: Long,
    val bookId: Long,
    val quantity: Int = 1
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userName: String,
    val itemsSummary: String,
    val totalAmount: Long,
    val paymentMethod: String,
    val address: String,
    val status: String = "Yangi",
    val createdAt: Long = System.currentTimeMillis()
)
