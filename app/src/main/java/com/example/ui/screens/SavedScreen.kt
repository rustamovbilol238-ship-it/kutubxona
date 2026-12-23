package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookEntity
import com.example.data.local.ReservationEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LuxuryBookCard
import com.example.ui.components.LuxuryBookCover
import com.example.ui.state.LibraryUiState
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentIce
import com.example.ui.theme.LuxuryBorder
import com.example.ui.theme.LuxuryCard
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.util.Formatters

@Composable
fun SavedScreen(
    uiState: LibraryUiState,
    onBookClick: (BookEntity) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onReadClick: (BookEntity) -> Unit,
    onReturnReservation: (ReservationEntity) -> Unit,
    onExploreCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Sevimlilar, 1 = Band qilinganlar
    val favoriteBooks = uiState.allBooks.filter { it.id in uiState.favoriteIds }
    val bookMap = uiState.allBooks.associateBy { it.id }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 14.dp)
        ) {
            Text(
                text = "Saqlangan kitoblar",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = AccentIce,
                indicator = { positions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                        color = AccentGold
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Sevimlilar (${favoriteBooks.size})") },
                    modifier = Modifier.testTag("saved_tab_favorites")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Band (${uiState.activeReservations.size})") },
                    modifier = Modifier.testTag("saved_tab_reservations")
                )
            }
        }

        if (selectedTab == 0) {
            if (favoriteBooks.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.FavoriteBorder,
                    title = "Sevimlilar ro‘yxati bo‘sh",
                    subtitle = "Yoqqan kitoblaringizdagi yurakcha belgisini bosib shu yerga saqlang.",
                    actionLabel = "Kitoblarni ko‘rish",
                    onAction = onExploreCatalog,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 158.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(favoriteBooks, key = { it.id }) { book ->
                        LuxuryBookCard(
                            book = book,
                            progress = uiState.progressMap[book.id],
                            isFavorite = true,
                            onClick = { onBookClick(book) },
                            onToggleFavorite = { onToggleFavorite(book.id) },
                            onReadClick = { onReadClick(book) }
                        )
                    }
                }
            }
        } else {
            if (uiState.reservations.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.MenuBook,
                    title = "Band qilingan kitoblar yo‘q",
                    subtitle = "Katalogdan istalgan kitobni tanlab «Band qilish» tugmasini bosing.",
                    actionLabel = "Katalogga o‘tish",
                    onAction = onExploreCatalog,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.reservations, key = { it.id }) { res ->
                        val book = bookMap[res.bookId]
                        val isActive = res.status == ReservationEntity.STATUS_ACTIVE
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = LuxuryCard,
                            border = BorderStroke(1.dp, if (isActive) AccentGold.copy(alpha = 0.35f) else LuxuryBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = book != null) { book?.let(onBookClick) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (book != null) {
                                    LuxuryBookCover(
                                        title = book.title,
                                        author = book.author,
                                        genre = book.genre,
                                        coverKey = book.coverKey,
                                        cornerRadius = 10.dp,
                                        showDetails = false,
                                        modifier = Modifier.width(56.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = book?.title ?: "O‘chirilgan kitob",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = Formatters.formatDate(res.reservedAt),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isActive) "Faol band qilingan" else "Qaytarilgan",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isActive) AccentGold else StatusSuccess
                                    )
                                }
                                if (isActive) {
                                    OutlinedButton(
                                        onClick = { onReturnReservation(res) },
                                        border = BorderStroke(1.dp, AccentIce.copy(alpha = 0.6f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentIce),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("return_res_${res.id}")
                                    ) {
                                        Icon(Icons.Rounded.BookmarkRemove, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Qaytarish", style = MaterialTheme.typography.labelMedium)
                                    }
                                } else {
                                    Text(
                                        text = "Yopilgan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
