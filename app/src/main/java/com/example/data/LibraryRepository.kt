package com.example.data

import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.BookEntity
import com.example.data.local.CartItemEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.LocalFileStorage
import com.example.data.local.OrderEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.ReservationEntity
import com.example.data.local.SeedData
import com.example.data.local.SessionPreferences
import com.example.data.local.UserEntity
import com.example.util.Formatters
import com.example.util.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf

class LibraryRepository(
    private val db: AppDatabase,
    private val prefs: SessionPreferences,
    private val fileStorage: LocalFileStorage
) {
    private val userDao = db.userDao()
    private val bookDao = db.bookDao()
    private val progressDao = db.progressDao()
    private val favoriteDao = db.favoriteDao()
    private val reservationDao = db.reservationDao()
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()

    val currentUserId: Flow<Long?> = prefs.currentUserId
    val snowEnabled: Flow<Boolean> = prefs.snowEnabled
    val allBooks: Flow<List<BookEntity>> = bookDao.observeAllBooks()
    val userCount: Flow<Int> = userDao.observeCount()
    val allOrders: Flow<List<OrderEntity>> = orderDao.observeAll()

    suspend fun ensureSeeded() {
        db.withTransaction {
            val admin = userDao.getByEmail("admin@library.uz")
            val user = userDao.getByEmail("user@library.uz")
            if (admin == null && user == null) {
                SeedData.demoUsers().forEach { userDao.insert(it) }
            }
            if (bookDao.count() == 0) {
                bookDao.insertAll(SeedData.initialBooks())
            }
        }
    }

    fun observeUser(userId: Long?): Flow<UserEntity?> {
        return if (userId == null) flowOf(null) else userDao.observeById(userId)
    }

    fun observeProgress(userId: Long?): Flow<List<ReadingProgressEntity>> {
        return if (userId == null) flowOf(emptyList()) else progressDao.observeForUser(userId)
    }

    fun observeFavoriteIds(userId: Long?): Flow<List<Long>> {
        return if (userId == null) flowOf(emptyList()) else favoriteDao.observeBookIds(userId)
    }

    fun observeReservations(userId: Long?): Flow<List<ReservationEntity>> {
        return if (userId == null) flowOf(emptyList()) else reservationDao.observeForUser(userId)
    }

    fun observeCart(userId: Long?): Flow<List<CartItemEntity>> {
        return if (userId == null) flowOf(emptyList()) else cartDao.observeForUser(userId)
    }

    fun observeUserOrders(userId: Long?): Flow<List<OrderEntity>> {
        return if (userId == null) flowOf(emptyList()) else orderDao.observeForUser(userId)
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val cleanEmail = Formatters.normalizeEmail(email)
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("To‘g‘ri email manzilini kiriting"))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Parolni kiriting"))
        }
        val user = userDao.getByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("Bunday foydalanuvchi topilmadi"))
        if (user.passwordHash != PasswordHasher.hash(password)) {
            return Result.failure(IllegalArgumentException("Parol noto‘g‘ri"))
        }
        prefs.saveUserId(user.id)
        return Result.success(user)
    }

    suspend fun register(name: String, email: String, password: String): Result<UserEntity> {
        val cleanName = name.trim()
        val cleanEmail = Formatters.normalizeEmail(email)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Ism kamida 2 ta harfdan iborat bo‘lsin"))
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("To‘g‘ri email manzilini kiriting"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Parol kamida 6 ta belgidan iborat bo‘lsin"))
        }
        if (userDao.getByEmail(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("Bu email allaqachon ro‘yxatdan o‘tgan"))
        }
        val entity = UserEntity(
            name = cleanName,
            email = cleanEmail,
            passwordHash = PasswordHasher.hash(password),
            role = "user" // New registrations always get user role
        )
        val newId = userDao.insert(entity)
        prefs.saveUserId(newId)
        return Result.success(entity.copy(id = newId))
    }

    suspend fun logout() {
        prefs.clearSession()
    }

    suspend fun setSnowEnabled(enabled: Boolean) {
        prefs.setSnowEnabled(enabled)
    }

    suspend fun toggleFavorite(userId: Long, bookId: Long) {
        val ids = favoriteDao.observeBookIds(userId).first()
        if (bookId in ids) {
            favoriteDao.delete(userId, bookId)
        } else {
            favoriteDao.insert(FavoriteEntity(userId = userId, bookId = bookId))
        }
    }

    suspend fun reserveBook(userId: Long, bookId: Long): Result<String> {
        return db.withTransaction {
            val active = reservationDao.getActive(userId, bookId)
            if (active != null) {
                return@withTransaction Result.failure(IllegalStateException("Bu kitob sizda allaqachon band qilingan"))
            }
            val updated = bookDao.decrementAvailable(bookId)
            if (updated == 0) {
                return@withTransaction Result.failure(IllegalStateException("Hozircha bo‘sh nusxa mavjud emas"))
            }
            reservationDao.insert(
                ReservationEntity(
                    userId = userId,
                    bookId = bookId,
                    status = ReservationEntity.STATUS_ACTIVE
                )
            )
            Result.success("Kitob muvaffaqiyatli band qilindi")
        }
    }

    suspend fun returnReservation(reservation: ReservationEntity): Result<String> {
        return db.withTransaction {
            val rows = reservationDao.markReturned(reservation.id)
            if (rows > 0) {
                bookDao.incrementAvailable(reservation.bookId)
                Result.success("Kitob qaytarildi")
            } else {
                Result.failure(IllegalStateException("Bu band qilish allaqachon yopilgan"))
            }
        }
    }

    suspend fun addToCart(userId: Long, bookId: Long) {
        val existing = cartDao.getItem(userId, bookId)
        val nextQty = (existing?.quantity ?: 0) + 1
        cartDao.upsert(CartItemEntity(userId = userId, bookId = bookId, quantity = nextQty))
    }

    suspend fun updateCartQuantity(userId: Long, bookId: Long, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteItem(userId, bookId)
        } else {
            cartDao.upsert(CartItemEntity(userId = userId, bookId = bookId, quantity = quantity))
        }
    }

    suspend fun clearCart(userId: Long) {
        cartDao.clearForUser(userId)
    }

    suspend fun placeOrder(
        user: UserEntity,
        books: List<BookEntity>,
        cartItems: List<CartItemEntity>,
        paymentMethod: String,
        address: String
    ): Result<OrderEntity> {
        if (cartItems.isEmpty()) {
            return Result.failure(IllegalArgumentException("Savat bo‘sh"))
        }
        if (address.trim().length < 5) {
            return Result.failure(IllegalArgumentException("Yetkazib berish manzilini to‘liq kiriting"))
        }
        val bookMap = books.associateBy { it.id }
        val lines = mutableListOf<String>()
        var total = 0L
        cartItems.forEach { ci ->
            val b = bookMap[ci.bookId]
            if (b != null) {
                lines.add("${b.title} × ${ci.quantity}")
                total += b.priceUzs * ci.quantity
            }
        }
        if (lines.isEmpty()) {
            return Result.failure(IllegalStateException("Tanlangan kitoblar topilmadi"))
        }
        val order = OrderEntity(
            userId = user.id,
            userName = user.name,
            itemsSummary = lines.joinToString(", "),
            totalAmount = total,
            paymentMethod = paymentMethod,
            address = address.trim(),
            status = "Yangi"
        )
        return db.withTransaction {
            val id = orderDao.insert(order)
            cartDao.clearForUser(user.id)
            Result.success(order.copy(id = id))
        }
    }

    suspend fun updateOrderStatus(orderId: Long, newStatus: String) {
        orderDao.updateStatus(orderId, newStatus)
    }

    suspend fun saveReadingProgress(userId: Long, bookId: Long, lastPage: Int, totalPages: Int) {
        progressDao.upsert(
            ReadingProgressEntity(
                userId = userId,
                bookId = bookId,
                lastPage = lastPage.coerceAtLeast(1),
                totalPages = totalPages.coerceAtLeast(1),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun getBookById(bookId: Long): BookEntity? = bookDao.getById(bookId)

    suspend fun getSavedProgress(userId: Long, bookId: Long): ReadingProgressEntity? =
        progressDao.get(userId, bookId)

    suspend fun copyPdfFromUri(uri: Uri): Result<String> = fileStorage.copyPdfFromUri(uri)

    suspend fun copyCoverFromUri(uri: Uri): Result<String> = fileStorage.copyCoverFromUri(uri)

    suspend fun attachPdfToBook(bookId: Long, uri: Uri): Result<String> {
        val copyRes = fileStorage.copyPdfFromUri(uri)
        return copyRes.map { path ->
            bookDao.updatePdfPath(bookId, path)
            path
        }
    }

    suspend fun saveBook(book: BookEntity, isEdit: Boolean): Result<BookEntity> {
        if (book.title.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Kitob nomini kiriting"))
        }
        if (book.author.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Muallif ismini kiriting"))
        }
        if (book.pageCount <= 0) {
            return Result.failure(IllegalArgumentException("Sahifalar soni 0 dan katta bo‘lsin"))
        }
        if (book.priceUzs < 0L) {
            return Result.failure(IllegalArgumentException("Narx manfiy bo‘lmasin"))
        }
        if (book.totalCopies <= 0) {
            return Result.failure(IllegalArgumentException("Nusxalar soni kamida 1 ta bo‘lsin"))
        }
        val clean = book.copy(
            title = book.title.trim(),
            author = book.author.trim(),
            description = book.description.trim(),
            availableCopies = book.availableCopies.coerceIn(0, book.totalCopies)
        )
        return if (isEdit) {
            bookDao.update(clean)
            Result.success(clean)
        } else {
            val newId = bookDao.insert(clean)
            Result.success(clean.copy(id = newId))
        }
    }

    suspend fun deleteBook(book: BookEntity) {
        db.withTransaction {
            progressDao.deleteByBookId(book.id)
            favoriteDao.deleteByBookId(book.id)
            reservationDao.deleteByBookId(book.id)
            cartDao.deleteByBookId(book.id)
            bookDao.delete(book)
        }
        fileStorage.deleteIfLocal(book.pdfPath)
        fileStorage.deleteIfLocal(book.coverKey)
    }
}
