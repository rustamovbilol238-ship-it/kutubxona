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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookEntity
import com.example.ui.state.LibraryUiState
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentIce
import com.example.ui.theme.LuxuryBg
import com.example.ui.theme.LuxuryBorder
import com.example.ui.theme.LuxuryCard
import com.example.ui.theme.LuxuryCardElevated
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextSecondary
import com.example.util.Formatters
import com.example.util.LibraryConstants

@Composable
fun ProfileScreen(
    uiState: LibraryUiState,
    onToggleSnow: (Boolean) -> Unit,
    onOpenFamousLibraries: () -> Unit,
    onReadBook: (BookEntity) -> Unit,
    onAdminAddBook: () -> Unit,
    onAdminEditBook: (BookEntity) -> Unit,
    onAdminDeleteBook: (BookEntity) -> Unit,
    onAdminUpdateOrderStatus: (Long, String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = uiState.currentUser
    val bookMap = uiState.allBooks.associateBy { it.id }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Profil va boshqaruv",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // User profile card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = LuxuryCard,
                    border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.isAdmin) AccentGold.copy(alpha = 0.2f) else AccentIce.copy(alpha = 0.2f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Person,
                                contentDescription = null,
                                tint = if (uiState.isAdmin) AccentGold else AccentIce,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.name ?: "Kitobxon",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = user?.email.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (uiState.isAdmin) "Rol: Administrator" else "Rol: Kitobxon",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (uiState.isAdmin) AccentGold else AccentIce
                            )
                        }
                    }
                }
            }

            // Preferences & Famous Libraries shortcut
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = LuxuryCard,
                    border = BorderStroke(1.dp, LuxuryBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AcUnit, contentDescription = null, tint = AccentIce)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Qor effekti", style = MaterialTheme.typography.titleMedium)
                                    Text("Ekran bo‘ylab mayin qor yog‘ishi", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            Switch(
                                checked = uiState.snowEnabled,
                                onCheckedChange = onToggleSnow,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = LuxuryBg,
                                    checkedTrackColor = AccentIce
                                ),
                                modifier = Modifier.testTag("snow_toggle_switch")
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(LuxuryBorder)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenFamousLibraries)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = AccentGold)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Mashhur kutubxonalar", style = MaterialTheme.typography.titleMedium)
                                    Text("Dunyoning 5 ta tarixiy kutubxonasi", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = AccentGold)
                        }
                    }
                }
            }

            // Reading history
            if (uiState.progressList.isNotEmpty()) {
                item {
                    Text(
                        text = "O‘qish tarixi (${uiState.progressList.size})",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(uiState.progressList.take(6), key = { "prog_${it.bookId}" }) { prog ->
                    val book = bookMap[prog.bookId]
                    if (book != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = LuxuryCard,
                            border = BorderStroke(1.dp, LuxuryBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onReadBook(book) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = AccentIce)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(book.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${prog.lastPage} / ${prog.totalPages} bet • ${Formatters.formatDate(prog.updatedAt)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                                Text("Ochish", style = MaterialTheme.typography.labelMedium, color = AccentIce)
                            }
                        }
                    }
                }
            }

            // Admin Section (only visible for admin role)
            if (uiState.isAdmin) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Administrator paneli",
                                style = MaterialTheme.typography.headlineMedium,
                                color = AccentGold
                            )
                            Text(
                                text = "Kitoblar va buyurtmalarni boshqarish",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Button(
                            onClick = onAdminAddBook,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = LuxuryBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("profile_admin_add_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Qo‘shish")
                        }
                    }
                }

                // Admin Book Management list
                items(uiState.allBooks, key = { "adm_${it.id}" }) { book ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LuxuryCardElevated.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, LuxuryBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = book.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${book.author} • ${book.genre} • ${book.availableCopies}/${book.totalCopies} dona",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onAdminEditBook(book) },
                                modifier = Modifier.testTag("adm_edit_${book.id}")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Tahrirlash", tint = AccentIce)
                            }
                            IconButton(
                                onClick = { onAdminDeleteBook(book) },
                                modifier = Modifier.testTag("adm_del_${book.id}")
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "O‘chirish", tint = StatusError)
                            }
                        }
                    }
                }

                // Admin Order Management
                if (uiState.allOrders.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Barcha buyurtmalar (${uiState.allOrders.size})",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AccentIce
                        )
                    }
                    items(uiState.allOrders, key = { "adm_ord_${it.id}" }) { order ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = LuxuryCard,
                            border = BorderStroke(1.dp, LuxuryBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "#${order.id} — ${order.userName} (${Formatters.formatUzs(order.totalAmount)})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = order.itemsSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(LibraryConstants.ORDER_STATUSES) { status ->
                                        val active = order.status == status
                                        FilterChip(
                                            selected = active,
                                            onClick = { onAdminUpdateOrderStatus(order.id, status) },
                                            label = { Text(status) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AccentGold.copy(alpha = 0.24f),
                                                selectedLabelColor = AccentGold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Logout Button
            item {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onLogout,
                    border = BorderStroke(1.dp, StatusError.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tizimdan chiqish", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
