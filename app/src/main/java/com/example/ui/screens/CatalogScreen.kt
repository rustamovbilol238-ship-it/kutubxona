package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.BookEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LuxuryBookCard
import com.example.ui.state.LibraryUiState
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentIce
import com.example.ui.theme.LuxuryBg
import com.example.ui.theme.LuxuryBorder
import com.example.ui.theme.LuxuryCard
import com.example.ui.theme.TextSecondary
import com.example.util.LibraryConstants

@Composable
fun CatalogScreen(
    uiState: LibraryUiState,
    onSearchChange: (String) -> Unit,
    onGenreSelect: (String) -> Unit,
    onBookClick: (BookEntity) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onReadClick: (BookEntity) -> Unit,
    onAdminAddBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 14.dp, bottom = 8.dp)
            ) {
                Text(
                    text = "Kitoblar katalogi",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${uiState.filteredBooks.size} ta kitob topildi",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Nom yoki muallif bo‘yicha qidirish...") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = AccentIce)
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Qidiruvni tozalash")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentIce,
                        unfocusedBorderColor = LuxuryBorder,
                        focusedContainerColor = LuxuryCard,
                        unfocusedContainerColor = LuxuryCard
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_input")
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(LibraryConstants.ALL_GENRES) { genre ->
                    val selected = uiState.selectedGenre == genre
                    FilterChip(
                        selected = selected,
                        onClick = { onGenreSelect(genre) },
                        label = { Text(genre) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentGold.copy(alpha = 0.22f),
                            selectedLabelColor = AccentGold,
                            containerColor = LuxuryCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = LuxuryBorder,
                            selectedBorderColor = AccentGold.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("genre_chip_${genre.replace(" ", "_")}")
                    )
                }
            }

            if (uiState.filteredBooks.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.SearchOff,
                    title = "Kitob topilmadi",
                    subtitle = "Boshqa so‘z bilan qidirib ko‘ring yoki janr filtrini tozalang.",
                    actionLabel = "Filtrlarni tozalash",
                    onAction = {
                        onSearchChange("")
                        onGenreSelect(LibraryConstants.ALL_GENRES.first())
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 158.dp),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 10.dp,
                        bottom = if (uiState.isAdmin) 96.dp else 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.filteredBooks, key = { it.id }) { book ->
                        LuxuryBookCard(
                            book = book,
                            progress = uiState.progressMap[book.id],
                            isFavorite = book.id in uiState.favoriteIds,
                            onClick = { onBookClick(book) },
                            onToggleFavorite = { onToggleFavorite(book.id) },
                            onReadClick = { onReadClick(book) }
                        )
                    }
                }
            }
        }

        if (uiState.isAdmin) {
            ExtendedFloatingActionButton(
                onClick = onAdminAddBook,
                containerColor = AccentGold,
                contentColor = LuxuryBg,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Kitob qo‘shish") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("admin_add_book_fab")
            )
        }
    }
}
