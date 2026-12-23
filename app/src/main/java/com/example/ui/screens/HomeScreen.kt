package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookEntity
import com.example.data.local.ReadingProgressEntity
import com.example.ui.components.HeroBooks3D
import com.example.ui.components.LuxuryBookCover
import com.example.ui.components.StatBadgeCard
import com.example.ui.state.LibraryUiState
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentIce
import com.example.ui.theme.LuxuryBg
import com.example.ui.theme.LuxuryBorder
import com.example.ui.theme.LuxuryCard
import com.example.ui.theme.LuxuryCardElevated
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    uiState: LibraryUiState,
    onExploreCatalog: () -> Unit,
    onBookClick: (BookEntity) -> Unit,
    onReadClick: (BookEntity) -> Unit,
    onOpenFamousLibraries: () -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredBooks = uiState.allBooks.filter { it.isFeatured }.ifEmpty { uiState.allBooks.take(3) }
    val bookMap = uiState.allBooks.associateBy { it.id }
    val continueReading = uiState.progressList.mapNotNull { prog ->
        bookMap[prog.bookId]?.let { it to prog }
    }.take(8)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Greeting header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Salom, ${uiState.currentUser?.name ?: "Kitobxon"}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (uiState.isAdmin) "Administrator paneli faol" else "Shaxsiy raqamli kutubxona",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentGold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (uiState.isAdmin) AccentGold.copy(alpha = 0.16f) else AccentIce.copy(alpha = 0.14f),
                        border = BorderStroke(
                            1.dp,
                            if (uiState.isAdmin) AccentGold.copy(alpha = 0.45f) else AccentIce.copy(alpha = 0.4f)
                        )
                    ) {
                        Text(
                            text = if (uiState.isAdmin) "ADMIN" else "KITOBXON",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (uiState.isAdmin) AccentGold else AccentIce,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Luxury 3D Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF0E1D34),
                                    Color(0xFF0B1628),
                                    Color(0xFF15253D)
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Text(
                            text = "PREMIUM DIGITAL LIBRARY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = AccentGold
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Bilimlar dunyosi sizni kutmoqda",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "O‘zbek mumtoz va zamonaviy adabiyotini bir joyda o‘qing, band qiling va PDF formatda saqlang.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        HeroBooks3D(
                            featuredBooks = featuredBooks,
                            onBookClick = onBookClick,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = onExploreCatalog,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentIce,
                                contentColor = LuxuryBg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("hero_explore_button")
                        ) {
                            Text("Katalogga o‘tish", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Live computed statistics
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBadgeCard(
                            label = "Jami kitoblar",
                            value = uiState.allBooks.size.toString(),
                            icon = Icons.Rounded.MenuBook,
                            accent = AccentIce,
                            modifier = Modifier.weight(1f)
                        )
                        StatBadgeCard(
                            label = "Janrlar",
                            value = uiState.totalGenres.toString(),
                            icon = Icons.Rounded.Category,
                            accent = AccentGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBadgeCard(
                            label = "Kitobxonlar",
                            value = uiState.userCount.toString(),
                            icon = Icons.Rounded.Group,
                            accent = AccentGold,
                            modifier = Modifier.weight(1f)
                        )
                        StatBadgeCard(
                            label = "O‘qilganlar",
                            value = uiState.readBooksCount.toString(),
                            icon = Icons.Rounded.AutoStories,
                            accent = AccentIce,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Continue reading carousel
            if (continueReading.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "O‘qishni davom ettirish",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(continueReading, key = { it.first.id }) { (book, prog) ->
                                ContinueReadingCard(
                                    book = book,
                                    progress = prog,
                                    onClick = { onReadClick(book) }
                                )
                            }
                        }
                    }
                }
            }

            // Featured Books
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sara asarlar",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(onClick = onExploreCatalog) {
                            Text("Barchasi", color = AccentIce)
                        }
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.allBooks.take(10), key = { it.id }) { book ->
                            Column(
                                modifier = Modifier
                                    .width(126.dp)
                                    .clickable { onBookClick(book) }
                            ) {
                                LuxuryBookCover(
                                    title = book.title,
                                    author = book.author,
                                    genre = book.genre,
                                    coverKey = book.coverKey,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = book.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = book.author,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Famous World Libraries showcase card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = LuxuryCard,
                    border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenFamousLibraries)
                        .testTag("open_famous_libraries_card")
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AccentGold.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalance,
                                contentDescription = null,
                                tint = AccentGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dunyo mashhur kutubxonalari",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Triniti kolleji, Kongress, Avliyo Gall va boshqa 5 ta nodir maskan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Ochish",
                            tint = AccentGold
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ContinueReadingCard(
    book: BookEntity,
    progress: ReadingProgressEntity,
    onClick: () -> Unit
) {
    val pct = (progress.lastPage.toFloat() / progress.totalPages.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = LuxuryCard,
        border = BorderStroke(1.dp, LuxuryBorder),
        modifier = Modifier
            .width(250.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LuxuryBookCover(
                title = book.title,
                author = book.author,
                genre = book.genre,
                coverKey = book.coverKey,
                cornerRadius = 10.dp,
                showDetails = false,
                modifier = Modifier.width(56.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${progress.lastPage} / ${progress.totalPages} bet",
                    style = MaterialTheme.typography.bodySmall,
                    color = AccentGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { pct },
                    color = AccentIce,
                    trackColor = LuxuryCardElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = AccentIce,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Davom etish",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentIce
                    )
                }
            }
        }
    }
}
