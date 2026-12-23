package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("SELECT COUNT(*) FROM users")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long
}

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY isFeatured DESC, id DESC")
    fun observeAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    suspend fun getById(bookId: Long): BookEntity?

    @Query("SELECT COUNT(*) FROM books")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(books: List<BookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: BookEntity): Long

    @Update
    suspend fun update(book: BookEntity)

    @Delete
    suspend fun delete(book: BookEntity)

    @Query("UPDATE books SET pdfPath = :pdfPath WHERE id = :bookId")
    suspend fun updatePdfPath(bookId: Long, pdfPath: String)

    @Query("UPDATE books SET availableCopies = availableCopies - 1 WHERE id = :bookId AND availableCopies > 0")
    suspend fun decrementAvailable(bookId: Long): Int

    @Query("UPDATE books SET availableCopies = MIN(totalCopies, availableCopies + 1) WHERE id = :bookId")
    suspend fun incrementAvailable(bookId: Long)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM reading_progress WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeForUser(userId: Long): Flow<List<ReadingProgressEntity>>

    @Query("SELECT * FROM reading_progress WHERE userId = :userId AND bookId = :bookId LIMIT 1")
    suspend fun get(userId: Long, bookId: Long): ReadingProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: ReadingProgressEntity)

    @Query("DELETE FROM reading_progress WHERE bookId = :bookId")
    suspend fun deleteByBookId(bookId: Long)
}

@Dao
interface FavoriteDao {
    @Query("SELECT bookId FROM favorites WHERE userId = :userId")
    fun observeBookIds(userId: Long): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND bookId = :bookId")
    suspend fun delete(userId: Long, bookId: Long)

    @Query("DELETE FROM favorites WHERE bookId = :bookId")
    suspend fun deleteByBookId(bookId: Long)
}

@Dao
interface ReservationDao {
    @Query("SELECT * FROM reservations WHERE userId = :userId ORDER BY reservedAt DESC")
    fun observeForUser(userId: Long): Flow<List<ReservationEntity>>

    @Query("SELECT * FROM reservations WHERE userId = :userId AND bookId = :bookId AND status = 'ACTIVE' LIMIT 1")
    suspend fun getActive(userId: Long, bookId: Long): ReservationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reservation: ReservationEntity): Long

    @Query("UPDATE reservations SET status = 'RETURNED' WHERE id = :reservationId AND status = 'ACTIVE'")
    suspend fun markReturned(reservationId: Long): Int

    @Query("DELETE FROM reservations WHERE bookId = :bookId")
    suspend fun deleteByBookId(bookId: Long)
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    fun observeForUser(userId: Long): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND bookId = :bookId LIMIT 1")
    suspend fun getItem(userId: Long, bookId: Long): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE userId = :userId AND bookId = :bookId")
    suspend fun deleteItem(userId: Long, bookId: Long)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    suspend fun clearForUser(userId: Long)

    @Query("DELETE FROM cart_items WHERE bookId = :bookId")
    suspend fun deleteByBookId(bookId: Long)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeForUser(userId: Long): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: OrderEntity): Long

    @Query("UPDATE orders SET status = :status WHERE id = :orderId")
    suspend fun updateStatus(orderId: Long, status: String)
}
