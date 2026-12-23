package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LuxuryBookCover
import com.example.ui.state.LibraryUiState
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentIce
import com.example.ui.theme.LuxuryBg
import com.example.ui.theme.LuxuryBorder
import com.example.ui.theme.LuxuryCard
import com.example.ui.theme.LuxuryCardElevated
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextSecondary
import com.example.util.Formatters
import com.example.util.LibraryConstants

@Composable
fun CartAndOrdersScreen(
    uiState: LibraryUiState,
    onUpdateQty: (Long, Int) -> Unit,
    onPlaceOrder: (paymentMethod: String, address: String, onDone: () -> Unit) -> Unit,
    onExploreCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Savat, 1 = Buyurtmalar
    var showCheckout by remember { mutableStateOf(false) }
    val bookMap = uiState.allBooks.associateBy { it.id }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 14.dp)
        ) {
            Text(
                text = "Savat va buyurtmalar",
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
                    text = { Text("Savat (${uiState.cartTotalCount})") },
                    modifier = Modifier.testTag("cart_tab_cart")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Buyurtmalar (${uiState.userOrders.size})") },
                    modifier = Modifier.testTag("cart_tab_orders")
                )
            }
        }

        if (selectedTab == 0) {
            if (uiState.cartItems.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.ShoppingCart,
                    title = "Savatingiz bo‘sh",
                    subtitle = "Katalogdan kitob tanlab «Savatga» tugmasini bosing.",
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
                    items(uiState.cartItems, key = { it.bookId }) { item ->
                        val book = bookMap[item.bookId]
                        if (book != null) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = LuxuryCard,
                                border = BorderStroke(1.dp, LuxuryBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                                            text = Formatters.formatUzs(book.priceUzs),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AccentGold
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onUpdateQty(book.id, item.quantity - 1) },
                                            modifier = Modifier.testTag("cart_dec_${book.id}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(LuxuryCardElevated),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.Remove, contentDescription = "Kamaytirish", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Text(
                                            text = item.quantity.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        IconButton(
                                            onClick = { onUpdateQty(book.id, item.quantity + 1) },
                                            modifier = Modifier.testTag("cart_inc_${book.id}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(AccentIce.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = "Oshirish", tint = AccentIce, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Checkout summary footer
                Surface(
                    color = LuxuryCardElevated,
                    border = BorderStroke(1.dp, LuxuryBorder),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Jami summa:", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                            Text(
                                text = Formatters.formatUzs(uiState.cartTotalAmount),
                                style = MaterialTheme.typography.headlineMedium,
                                color = AccentIce
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showCheckout = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentGold,
                                contentColor = LuxuryBg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("checkout_open_button")
                        ) {
                            Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buyurtma berish (Test to‘lov)", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else {
            if (uiState.userOrders.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.ReceiptLong,
                    title = "Buyurtmalar hali yo‘q",
                    subtitle = "Savatdagi kitoblarni rasmiylashtirganingizdan so‘ng bu yerda ko‘rinadi.",
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.userOrders, key = { it.id }) { order ->
                        OrderCard(order = order)
                    }
                }
            }
        }
    }

    if (showCheckout) {
        CheckoutDialog(
            totalAmount = uiState.cartTotalAmount,
            onDismiss = { showCheckout = false },
            onConfirm = { method, address ->
                onPlaceOrder(method, address) {
                    showCheckout = false
                    selectedTab = 1
                }
            }
        )
    }
}

@Composable
fun OrderCard(
    order: OrderEntity,
    modifier: Modifier = Modifier
) {
    val statusColor = when (order.status) {
        "Yangi" -> StatusInfo
        "Yo‘lda" -> StatusWarning
        "Yetkazildi" -> StatusSuccess
        "Bekor qilindi" -> StatusError
        else -> AccentIce
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = LuxuryCard,
        border = BorderStroke(1.dp, LuxuryBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Buyurtma #${order.id}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    color = statusColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = order.status,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = order.itemsSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${order.paymentMethod} • ${Formatters.formatDate(order.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = Formatters.formatUzs(order.totalAmount),
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentGold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Manzil: ${order.address}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun CheckoutDialog(
    totalAmount: Long,
    onDismiss: () -> Unit,
    onConfirm: (paymentMethod: String, address: String) -> Unit
) {
    var paymentMethod by remember { mutableStateOf("Karta (Test)") }
    var address by remember { mutableStateOf("") }
    var cardInput by remember { mutableStateOf(LibraryConstants.TEST_CARD_NUMBER) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LuxuryCard,
        title = { Text("Test buyurtmani tasdiqlash") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Jami: ${Formatters.formatUzs(totalAmount)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentIce
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = paymentMethod == "Karta (Test)",
                        onClick = { paymentMethod = "Karta (Test)" },
                        label = { Text("Karta (Test)") },
                        leadingIcon = { Icon(Icons.Rounded.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentGold.copy(alpha = 0.22f),
                            selectedLabelColor = AccentGold
                        )
                    )
                    FilterChip(
                        selected = paymentMethod == "Naqd",
                        onClick = { paymentMethod = "Naqd" },
                        label = { Text("Naqd") },
                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentIce.copy(alpha = 0.22f),
                            selectedLabelColor = AccentIce
                        )
                    )
                }

                if (paymentMethod == "Karta (Test)") {
                    OutlinedTextField(
                        value = cardInput,
                        onValueChange = { cardInput = it },
                        label = { Text("Test karta raqami") },
                        supportingText = { Text("Haqiqiy pul yechilmaydi — faqat demo rejim") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentGold,
                            unfocusedBorderColor = LuxuryBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = {
                        address = it
                        errorText = null
                    },
                    label = { Text("Yetkazib berish manzili") },
                    placeholder = { Text("Masalan: Toshkent, Chilonzor 5") },
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = errorText?.let { err -> { Text(err, color = StatusError) } },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentIce,
                        unfocusedBorderColor = LuxuryBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_address_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (address.trim().length < 5) {
                        errorText = "Manzilni to‘liq kiriting"
                    } else {
                        onConfirm(paymentMethod, address)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = LuxuryBg),
                modifier = Modifier.testTag("checkout_confirm_button")
            ) {
                Text("Tasdiqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish", color = TextSecondary)
            }
        }
    )
}
