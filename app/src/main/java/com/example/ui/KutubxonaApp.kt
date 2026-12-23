package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.BookEntity
import com.example.ui.components.AdminBookFormDialog
import com.example.ui.components.BookDetailBottomSheet
import com.example.ui.components.ConfirmDeleteBookDialog
import com.example.ui.components.SnowOverlay
import com.example.ui.navigation.AppDestination
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartAndOrdersScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.FamousLibrariesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PdfReaderScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.state.KutubxonaViewModel
import com.example.ui.state.LibraryEvent
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentIce
import com.example.ui.theme.LuxuryBg
import com.example.ui.theme.LuxuryBgSecondary
import com.example.ui.theme.LuxuryCard
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun KutubxonaApp(
    viewModel: KutubxonaViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentDestination by remember { mutableStateOf(AppDestination.HOME) }
    var showFamousLibraries by remember { mutableStateOf(false) }
    var activeBookDetail by remember { mutableStateOf<BookEntity?>(null) }
    var readerBookId by remember { mutableStateOf<Long?>(null) }
    var readerInitialPage by remember { mutableStateOf(1) }

    var showAdminBookForm by remember { mutableStateOf(false) }
    var editingBook by remember { mutableStateOf<BookEntity?>(null) }
    var deletingBook by remember { mutableStateOf<BookEntity?>(null) }
    var attachTargetBookId by remember { mutableStateOf<Long?>(null) }

    val attachPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val bookId = attachTargetBookId
        if (uri != null && bookId != null) {
            viewModel.attachPdf(bookId, uri) {
                activeBookDetail = uiState.allBooks.find { it.id == bookId }?.copy(pdfPath = it)
            }
        }
        attachTargetBookId = null
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LibraryEvent.Snackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is LibraryEvent.OpenReader -> {
                    readerInitialPage = viewModel.getSavedPage(event.bookId)
                    readerBookId = event.bookId
                }
            }
        }
    }

    val openReader: (BookEntity) -> Unit = { book ->
        activeBookDetail = null
        scope.launch {
            readerInitialPage = viewModel.getSavedPage(book.id)
            readerBookId = book.id
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LuxuryBg)
    ) {
        when {
            !uiState.isReady -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentIce)
                }
            }

            uiState.currentUser == null -> {
                AuthScreen(
                    error = uiState.authError,
                    isLoading = uiState.authLoading,
                    onClearError = viewModel::clearAuthError,
                    onLogin = viewModel::login,
                    onRegister = viewModel::register
                )
            }

            else -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Scaffold(
                        containerColor = LuxuryBg,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = LuxuryCard,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    actionColor = AccentGold
                                )
                            }
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = LuxuryBgSecondary,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    AppDestination.entries.forEach { dest ->
                                        val selected = currentDestination == dest
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentDestination = dest },
                                            icon = {
                                                NavIconWithBadge(
                                                    dest = dest,
                                                    selected = selected,
                                                    cartCount = uiState.cartTotalCount
                                                )
                                            },
                                            label = { Text(dest.label, maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = AccentIce,
                                                selectedTextColor = AccentIce,
                                                unselectedIconColor = TextSecondary,
                                                unselectedTextColor = TextSecondary,
                                                indicatorColor = AccentIce.copy(alpha = 0.16f)
                                            ),
                                            modifier = Modifier.testTag("nav_${dest.route}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = LuxuryBgSecondary,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    AppDestination.entries.forEach { dest ->
                                        val selected = currentDestination == dest
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { currentDestination = dest },
                                            icon = {
                                                NavIconWithBadge(
                                                    dest = dest,
                                                    selected = selected,
                                                    cartCount = uiState.cartTotalCount
                                                )
                                            },
                                            label = { Text(dest.label, maxLines = 1) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = AccentIce,
                                                selectedTextColor = AccentIce,
                                                unselectedIconColor = TextSecondary,
                                                unselectedTextColor = TextSecondary,
                                                indicatorColor = AccentIce.copy(alpha = 0.16f)
                                            ),
                                            modifier = Modifier.testTag("rail_${dest.route}")
                                        )
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = currentDestination,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "main_tab",
                                modifier = Modifier.weight(1f)
                            ) { dest ->
                                when (dest) {
                                    AppDestination.HOME -> HomeScreen(
                                        uiState = uiState,
                                        onExploreCatalog = { currentDestination = AppDestination.CATALOG },
                                        onBookClick = { activeBookDetail = it },
                                        onReadClick = openReader,
                                        onOpenFamousLibraries = { showFamousLibraries = true }
                                    )
                                    AppDestination.CATALOG -> CatalogScreen(
                                        uiState = uiState,
                                        onSearchChange = viewModel::onSearchQueryChange,
                                        onGenreSelect = viewModel::onGenreSelected,
                                        onBookClick = { activeBookDetail = it },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onReadClick = openReader,
                                        onAdminAddBook = {
                                            editingBook = null
                                            showAdminBookForm = true
                                        }
                                    )
                                    AppDestination.SAVED -> SavedScreen(
                                        uiState = uiState,
                                        onBookClick = { activeBookDetail = it },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onReadClick = openReader,
                                        onReturnReservation = viewModel::returnReservation,
                                        onExploreCatalog = { currentDestination = AppDestination.CATALOG }
                                    )
                                    AppDestination.CART -> CartAndOrdersScreen(
                                        uiState = uiState,
                                        onUpdateQty = viewModel::updateCartQty,
                                        onPlaceOrder = viewModel::placeOrder,
                                        onExploreCatalog = { currentDestination = AppDestination.CATALOG }
                                    )
                                    AppDestination.PROFILE -> ProfileScreen(
                                        uiState = uiState,
                                        onToggleSnow = viewModel::toggleSnow,
                                        onOpenFamousLibraries = { showFamousLibraries = true },
                                        onReadBook = openReader,
                                        onAdminAddBook = {
                                            editingBook = null
                                            showAdminBookForm = true
                                        },
                                        onAdminEditBook = {
                                            editingBook = it
                                            showAdminBookForm = true
                                        },
                                        onAdminDeleteBook = { deletingBook = it },
                                        onAdminUpdateOrderStatus = viewModel::updateOrderStatus,
                                        onLogout = {
                                            showFamousLibraries = false
                                            readerBookId = null
                                            currentDestination = AppDestination.HOME
                                            viewModel.logout()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Famous World Libraries Overlay
        if (showFamousLibraries && uiState.currentUser != null) {
            FamousLibrariesScreen(
                onBack = { showFamousLibraries = false }
            )
        }

        // Full-Screen Built-in PDF Reader Overlay
        val activeReaderBook = readerBookId?.let { id -> uiState.allBooks.find { it.id == id } }
        if (activeReaderBook != null && uiState.currentUser != null) {
            PdfReaderScreen(
                book = activeReaderBook,
                initialPage = readerInitialPage,
                onPageChanged = { page, total ->
                    viewModel.saveReadingProgressDebounced(activeReaderBook.id, page, total)
                },
                onAttachPdf = { uri ->
                    viewModel.attachPdf(activeReaderBook.id, uri)
                },
                onClose = { readerBookId = null }
            )
        }

        // Non-blocking falling snow overlay rendered cleanly above everything (no pointer interception)
        SnowOverlay(
            enabled = uiState.snowEnabled,
            modifier = Modifier.fillMaxSize()
        )
    }

    // Book Detail Bottom Sheet
    val detailBook = activeBookDetail?.let { selected ->
        uiState.allBooks.find { it.id == selected.id } ?: selected
    }
    if (detailBook != null) {
        val isReservedByMe = uiState.activeReservations.any { it.bookId == detailBook.id }
        BookDetailBottomSheet(
            book = detailBook,
            progress = uiState.progressMap[detailBook.id],
            isFavorite = detailBook.id in uiState.favoriteIds,
            isReservedByMe = isReservedByMe,
            isAdmin = uiState.isAdmin,
            onDismiss = { activeBookDetail = null },
            onRead = { openReader(detailBook) },
            onToggleFavorite = { viewModel.toggleFavorite(detailBook.id) },
            onReserve = { viewModel.reserveBook(detailBook.id) },
            onAddToCart = { viewModel.addToCart(detailBook) },
            onAttachPdf = {
                attachTargetBookId = detailBook.id
                attachPdfLauncher.launch(arrayOf("application/pdf"))
            },
            onAdminEdit = {
                activeBookDetail = null
                editingBook = detailBook
                showAdminBookForm = true
            },
            onAdminDelete = {
                activeBookDetail = null
                deletingBook = detailBook
            }
        )
    }

    // Admin Add / Edit Book Dialog
    if (showAdminBookForm) {
        AdminBookFormDialog(
            existingBook = editingBook,
            onDismiss = {
                showAdminBookForm = false
                editingBook = null
            },
            onSave = { existing, title, author, genre, desc, pages, price, copies, featured, coverUri, pdfUri ->
                viewModel.saveAdminBook(
                    existing = existing,
                    title = title,
                    author = author,
                    genre = genre,
                    description = desc,
                    pageCountText = pages,
                    priceText = price,
                    copiesText = copies,
                    isFeatured = featured,
                    newCoverUri = coverUri,
                    newPdfUri = pdfUri,
                    onSaved = {
                        showAdminBookForm = false
                        editingBook = null
                    }
                )
            }
        )
    }

    // Admin Delete Confirmation Dialog
    val toDelete = deletingBook
    if (toDelete != null) {
        ConfirmDeleteBookDialog(
            book = toDelete,
            onDismiss = { deletingBook = null },
            onConfirm = {
                viewModel.deleteBook(toDelete)
                deletingBook = null
            }
        )
    }
}

@Composable
private fun NavIconWithBadge(
    dest: AppDestination,
    selected: Boolean,
    cartCount: Int
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest == AppDestination.CART && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = AccentGold, contentColor = LuxuryBg) {
                    Text(cartCount.toString())
                }
            }
        ) {
            Icon(icon, contentDescription = dest.label)
        }
    } else {
        Icon(icon, contentDescription = dest.label)
    }
}
