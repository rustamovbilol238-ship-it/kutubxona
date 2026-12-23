package com.example.ui.state

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.LibraryRepository
import com.example.data.local.BookEntity
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.ReservationEntity
import com.example.data.local.UserEntity
import com.example.util.LibraryConstants
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val isReady: Boolean = false,
    val currentUser: UserEntity? = null,
    val snowEnabled: Boolean = true,
    val allBooks: List<BookEntity> = emptyList(),
    val filteredBooks: List<BookEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedGenre: String = "Barcha janrlar",
    val userCount: Int = 0,
    val progressMap: Map<Long, ReadingProgressEntity> = emptyMap(),
    val progressList: List<ReadingProgressEntity> = emptyList(),
    val favoriteIds: Set<Long> = emptySet(),
    val reservations: List<ReservationEntity> = emptyList(),
    val cartItems: List<CartItemEntity> = emptyList(),
    val userOrders: List<OrderEntity> = emptyList(),
    val allOrders: List<OrderEntity> = emptyList(),
    val authError: String? = null,
    val authLoading: Boolean = false
) {
    val isAdmin: Boolean get() = currentUser?.role == "admin"
    val totalGenres: Int get() = allBooks.map { it.genre }.distinct().size
    val readBooksCount: Int get() = progressList.count { it.lastPage > 0 }
    val activeReservations: List<ReservationEntity>
        get() = reservations.filter { it.status == ReservationEntity.STATUS_ACTIVE }
    val cartTotalCount: Int get() = cartItems.sumOf { it.quantity }
    val cartTotalAmount: Long
        get() {
            val map = allBooks.associateBy { it.id }
            return cartItems.sumOf { (map[it.bookId]?.priceUzs ?: 0L) * it.quantity }
        }
}

sealed class LibraryEvent {
    data class Snackbar(val message: String, val isError: Boolean = false) : LibraryEvent()
    data class OpenReader(val bookId: Long) : LibraryEvent()
}

@OptIn(ExperimentalCoroutinesApi::class)
class KutubxonaViewModel(
    private val repository: LibraryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedGenre = MutableStateFlow("Barcha janrlar")
    private val _authError = MutableStateFlow<String?>(null)
    private val _authLoading = MutableStateFlow(false)
    private val _isReady = MutableStateFlow(false)

    private val _events = MutableSharedFlow<LibraryEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<LibraryEvent> = _events.asSharedFlow()

    private var saveProgressJob: Job? = null

    private val currentUserFlow = repository.currentUserId.flatMapLatest { id ->
        repository.observeUser(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val progressFlow = repository.currentUserId.flatMapLatest { id ->
        repository.observeProgress(id)
    }

    private val favoritesFlow = repository.currentUserId.flatMapLatest { id ->
        repository.observeFavoriteIds(id)
    }

    private val reservationsFlow = repository.currentUserId.flatMapLatest { id ->
        repository.observeReservations(id)
    }

    private val cartFlow = repository.currentUserId.flatMapLatest { id ->
        repository.observeCart(id)
    }

    private val userOrdersFlow = repository.currentUserId.flatMapLatest { id ->
        repository.observeUserOrders(id)
    }

    private data class CoreSnapshot(
        val ready: Boolean,
        val user: UserEntity?,
        val snow: Boolean,
        val books: List<BookEntity>,
        val userCount: Int
    )

    private data class UserCollections(
        val progress: List<ReadingProgressEntity>,
        val favorites: List<Long>,
        val reservations: List<ReservationEntity>,
        val cart: List<CartItemEntity>,
        val userOrders: List<OrderEntity>
    )

    private data class FilterSnapshot(
        val query: String,
        val genre: String,
        val authError: String?,
        val authLoading: Boolean
    )

    private val coreFlow = combine(
        _isReady,
        currentUserFlow,
        repository.snowEnabled,
        repository.allBooks,
        repository.userCount
    ) { ready, user, snow, books, userCount ->
        CoreSnapshot(ready, user, snow, books, userCount)
    }

    private val collectionsFlow = combine(
        progressFlow,
        favoritesFlow,
        reservationsFlow,
        cartFlow,
        userOrdersFlow
    ) { progress, favs, res, cart, orders ->
        UserCollections(progress, favs, res, cart, orders)
    }

    private val filtersFlow = combine(
        _searchQuery,
        _selectedGenre,
        _authError,
        _authLoading
    ) { q, g, err, loading ->
        FilterSnapshot(q, g, err, loading)
    }

    val uiState: StateFlow<LibraryUiState> = combine(
        coreFlow,
        collectionsFlow,
        repository.allOrders,
        filtersFlow
    ) { core, col, allOrders, filter ->
        val normalizedQuery = filter.query.trim().lowercase()
        val filtered = core.books.filter { book ->
            val genreMatch = filter.genre == LibraryConstants.ALL_GENRES.first() ||
                book.genre.equals(filter.genre, ignoreCase = true)
            val textMatch = normalizedQuery.isEmpty() ||
                book.title.lowercase().contains(normalizedQuery) ||
                book.author.lowercase().contains(normalizedQuery)
            genreMatch && textMatch
        }
        LibraryUiState(
            isReady = core.ready,
            currentUser = core.user,
            snowEnabled = core.snow,
            allBooks = core.books,
            filteredBooks = filtered,
            searchQuery = filter.query,
            selectedGenre = filter.genre,
            userCount = core.userCount,
            progressMap = col.progress.associateBy { it.bookId },
            progressList = col.progress,
            favoriteIds = col.favorites.toSet(),
            reservations = col.reservations,
            cartItems = col.cart,
            userOrders = col.userOrders,
            allOrders = allOrders,
            authError = filter.authError,
            authLoading = filter.authLoading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LibraryUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onGenreSelected(genre: String) {
        _selectedGenre.value = genre
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.login(email, password)
                .onSuccess { user ->
                    _events.tryEmit(LibraryEvent.Snackbar("Xush kelibsiz, ${user.name}!"))
                }
                .onFailure { err ->
                    _authError.value = err.message ?: "Kirishda xatolik yuz berdi"
                }
            _authLoading.value = false
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.register(name, email, password)
                .onSuccess { user ->
                    _events.tryEmit(LibraryEvent.Snackbar("Akkaunt yaratildi: ${user.name}"))
                }
                .onFailure { err ->
                    _authError.value = err.message ?: "Ro‘yxatdan o‘tishda xatolik"
                }
            _authLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _searchQuery.value = ""
            _selectedGenre.value = LibraryConstants.ALL_GENRES.first()
            _events.tryEmit(LibraryEvent.Snackbar("Tizimdan chiqdingiz"))
        }
    }

    fun toggleSnow(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSnowEnabled(enabled)
        }
    }

    fun toggleFavorite(bookId: Long) {
        val userId = uiState.value.currentUser?.id ?: return
        val wasFav = bookId in uiState.value.favoriteIds
        viewModelScope.launch {
            repository.toggleFavorite(userId, bookId)
            _events.tryEmit(
                LibraryEvent.Snackbar(
                    if (wasFav) "Sevimlilardan olib tashlandi" else "Sevimlilarga qo‘shildi"
                )
            )
        }
    }

    fun reserveBook(bookId: Long) {
        val userId = uiState.value.currentUser?.id ?: return
        viewModelScope.launch {
            repository.reserveBook(userId, bookId)
                .onSuccess { msg -> _events.tryEmit(LibraryEvent.Snackbar(msg)) }
                .onFailure { err ->
                    _events.tryEmit(
                        LibraryEvent.Snackbar(err.message ?: "Band qilishda xatolik", isError = true)
                    )
                }
        }
    }

    fun returnReservation(reservation: ReservationEntity) {
        viewModelScope.launch {
            repository.returnReservation(reservation)
                .onSuccess { msg -> _events.tryEmit(LibraryEvent.Snackbar(msg)) }
                .onFailure { err ->
                    _events.tryEmit(
                        LibraryEvent.Snackbar(err.message ?: "Qaytarishda xatolik", isError = true)
                    )
                }
        }
    }

    fun addToCart(book: BookEntity) {
        val userId = uiState.value.currentUser?.id ?: return
        viewModelScope.launch {
            repository.addToCart(userId, book.id)
            _events.tryEmit(LibraryEvent.Snackbar("«${book.title}» savatga qo‘shildi"))
        }
    }

    fun updateCartQty(bookId: Long, qty: Int) {
        val userId = uiState.value.currentUser?.id ?: return
        viewModelScope.launch {
            repository.updateCartQuantity(userId, bookId, qty)
        }
    }

    fun placeOrder(paymentMethod: String, address: String, onDone: () -> Unit) {
        val state = uiState.value
        val user = state.currentUser ?: return
        viewModelScope.launch {
            repository.placeOrder(user, state.allBooks, state.cartItems, paymentMethod, address)
                .onSuccess {
                    _events.tryEmit(LibraryEvent.Snackbar("Buyurtma qabul qilindi (#${it.id})!"))
                    onDone()
                }
                .onFailure { err ->
                    _events.tryEmit(
                        LibraryEvent.Snackbar(err.message ?: "Buyurtma xatoligi", isError = true)
                    )
                }
        }
    }

    fun updateOrderStatus(orderId: Long, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
            _events.tryEmit(LibraryEvent.Snackbar("Buyurtma holati yangilandi: $newStatus"))
        }
    }

    fun saveReadingProgressDebounced(bookId: Long, page: Int, totalPages: Int) {
        val userId = uiState.value.currentUser?.id ?: return
        saveProgressJob?.cancel()
        saveProgressJob = viewModelScope.launch {
            delay(500L)
            repository.saveReadingProgress(userId, bookId, page, totalPages)
        }
    }

    suspend fun getSavedPage(bookId: Long): Int {
        val userId = uiState.value.currentUser?.id ?: return 1
        return repository.getSavedProgress(userId, bookId)?.lastPage ?: 1
    }

    fun attachPdf(bookId: Long, uri: Uri, onAttached: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.attachPdfToBook(bookId, uri)
                .onSuccess { path ->
                    _events.tryEmit(LibraryEvent.Snackbar("PDF fayl kitobga biriktirildi"))
                    onAttached(path)
                }
                .onFailure { err ->
                    _events.tryEmit(
                        LibraryEvent.Snackbar(err.message ?: "PDF yuklashda xatolik", isError = true)
                    )
                }
        }
    }

    fun saveAdminBook(
        existing: BookEntity?,
        title: String,
        author: String,
        genre: String,
        description: String,
        pageCountText: String,
        priceText: String,
        copiesText: String,
        isFeatured: Boolean,
        newCoverUri: Uri?,
        newPdfUri: Uri?,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            val pages = pageCountText.toIntOrNull() ?: 0
            val price = priceText.replace(" ", "").toLongOrNull() ?: -1L
            val copies = copiesText.toIntOrNull() ?: 0

            var coverKey = existing?.coverKey
            if (newCoverUri != null) {
                repository.copyCoverFromUri(newCoverUri)
                    .onSuccess { coverKey = it }
                    .onFailure {
                        _events.tryEmit(LibraryEvent.Snackbar("Muqova rasmni saqlab bo‘lmadi", isError = true))
                        return@launch
                    }
            }

            var pdfPath = existing?.pdfPath
            if (newPdfUri != null) {
                repository.copyPdfFromUri(newPdfUri)
                    .onSuccess { pdfPath = it }
                    .onFailure {
                        _events.tryEmit(LibraryEvent.Snackbar("PDF faylni saqlab bo‘lmadi", isError = true))
                        return@launch
                    }
            }

            val delta = if (existing != null) copies - existing.totalCopies else 0
            val available = if (existing != null) {
                (existing.availableCopies + delta).coerceIn(0, copies)
            } else {
                copies
            }

            val entity = BookEntity(
                id = existing?.id ?: 0L,
                title = title,
                author = author,
                genre = genre,
                description = description,
                pageCount = pages,
                priceUzs = price,
                coverKey = coverKey,
                pdfPath = pdfPath,
                totalCopies = copies,
                availableCopies = available,
                isFeatured = isFeatured,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            repository.saveBook(entity, isEdit = existing != null)
                .onSuccess {
                    _events.tryEmit(
                        LibraryEvent.Snackbar(
                            if (existing != null) "Kitob yangilandi" else "Yangi kitob qo‘shildi"
                        )
                    )
                    onSaved()
                }
                .onFailure { err ->
                    _events.tryEmit(
                        LibraryEvent.Snackbar(err.message ?: "Kitobni saqlashda xatolik", isError = true)
                    )
                }
        }
    }

    fun deleteBook(book: BookEntity) {
        viewModelScope.launch {
            repository.deleteBook(book)
            _events.tryEmit(LibraryEvent.Snackbar("«${book.title}» o‘chirildi"))
        }
    }

    class Factory(private val repository: LibraryRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KutubxonaViewModel(repository) as T
        }
    }
}
