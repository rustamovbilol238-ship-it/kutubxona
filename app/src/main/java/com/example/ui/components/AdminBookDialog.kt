package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BookEntity
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentIce
import com.example.ui.theme.LuxuryBg
import com.example.ui.theme.LuxuryCard
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.TextSecondary
import com.example.util.LibraryConstants

@Composable
fun AdminBookFormDialog(
    existingBook: BookEntity?,
    onDismiss: () -> Unit,
    onSave: (
        existing: BookEntity?,
        title: String,
        author: String,
        genre: String,
        description: String,
        pages: String,
        price: String,
        copies: String,
        isFeatured: Boolean,
        newCoverUri: Uri?,
        newPdfUri: Uri?
    ) -> Unit
) {
    var title by remember(existingBook) { mutableStateOf(existingBook?.title.orEmpty()) }
    var author by remember(existingBook) { mutableStateOf(existingBook?.author.orEmpty()) }
    var genre by remember(existingBook) { mutableStateOf(existingBook?.genre ?: LibraryConstants.BOOK_GENRES.first()) }
    var description by remember(existingBook) { mutableStateOf(existingBook?.description.orEmpty()) }
    var pages by remember(existingBook) { mutableStateOf((existingBook?.pageCount ?: 250).toString()) }
    var price by remember(existingBook) { mutableStateOf((existingBook?.priceUzs ?: 35000L).toString()) }
    var copies by remember(existingBook) { mutableStateOf((existingBook?.totalCopies ?: 3).toString()) }
    var isFeatured by remember(existingBook) { mutableStateOf(existingBook?.isFeatured ?: false) }

    var pickedCoverUri by remember { mutableStateOf<Uri?>(null) }
    var pickedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) pickedCoverUri = uri }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) pickedPdfUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LuxuryCard,
        title = {
            Text(
                text = if (existingBook == null) "Yangi kitob qo‘shish" else "Kitobni tahrirlash",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text("Kitob nomi *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_book_title_input")
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = {
                        author = it
                        validationError = null
                    },
                    label = { Text("Muallif *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_book_author_input")
                )
                Text("Janr:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(LibraryConstants.BOOK_GENRES) { g ->
                        FilterChip(
                            selected = genre == g,
                            onClick = { genre = g },
                            label = { Text(g) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentGold.copy(alpha = 0.22f),
                                selectedLabelColor = AccentGold
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Qisqa tavsif") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pages,
                        onValueChange = { pages = it.filter(Char::isDigit) },
                        label = { Text("Betlar") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = copies,
                        onValueChange = { copies = it.filter(Char::isDigit) },
                        label = { Text("Nusxa") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter(Char::isDigit) },
                    label = { Text("Narxi (so‘m)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bosh sahifada ko‘rsatish (Sara)", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isFeatured,
                        onCheckedChange = { isFeatured = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = LuxuryBg,
                            checkedTrackColor = AccentGold
                        )
                    )
                }

                // Zero-permission PickVisualMedia & SAF PDF picker
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.dp, AccentIce.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = AccentIce)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (pickedCoverUri != null) "Rasm ✓" else "Muqova",
                            color = if (pickedCoverUri != null) StatusSuccess else AccentIce
                        )
                    }
                    OutlinedButton(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = AccentGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (pickedPdfUri != null || existingBook?.pdfPath != null) "PDF ✓" else "PDF",
                            color = if (pickedPdfUri != null) StatusSuccess else AccentGold
                        )
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusError,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        title.trim().length < 2 -> validationError = "Kitob nomini kiriting"
                        author.trim().length < 2 -> validationError = "Muallif ismini kiriting"
                        (pages.toIntOrNull() ?: 0) <= 0 -> validationError = "Sahifalar sonini kiriting"
                        (copies.toIntOrNull() ?: 0) <= 0 -> validationError = "Nusxa soni kamida 1 bo‘lsin"
                        else -> onSave(
                            existingBook, title, author, genre, description,
                            pages, price, copies, isFeatured, pickedCoverUri, pickedPdfUri
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = LuxuryBg),
                modifier = Modifier.testTag("admin_book_save_button")
            ) {
                Text("Saqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish", color = TextSecondary)
            }
        }
    )
}

@Composable
fun ConfirmDeleteBookDialog(
    book: BookEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LuxuryCard,
        title = { Text("Kitobni o‘chirish") },
        text = {
            Text(
                text = "«${book.title}» kitobini rostdan ham o‘chirmoqchimisiz? Bu amalni ortga qaytarib bo‘lmaydi.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = StatusError, contentColor = LuxuryBg),
                modifier = Modifier.testTag("confirm_delete_book_button")
            ) {
                Text("O‘chirish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish", color = TextSecondary)
            }
        }
    )
}
