package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookEntity
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentIce
import com.example.ui.theme.LuxuryBg
import com.example.ui.theme.LuxuryBorder
import com.example.ui.theme.LuxuryCard
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun PdfReaderScreen(
    book: BookEntity,
    initialPage: Int,
    onPageChanged: (page: Int, totalPages: Int) -> Unit,
    onAttachPdf: (Uri) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onAttachPdf(uri) }

    var isFullscreen by remember { mutableStateOf(false) }
    var currentPage by remember(book.id, initialPage) { mutableIntStateOf(initialPage.coerceAtLeast(1)) }
    var totalPages by remember(book.pdfPath) { mutableIntStateOf(0) }
    var renderedBitmap by remember(book.pdfPath) { mutableStateOf<ImageBitmap?>(null) }
    var isLoading by remember(book.pdfPath) { mutableStateOf(true) }
    var errorMessage by remember(book.pdfPath) { mutableStateOf<String?>(null) }
    var showJumpDialog by remember { mutableStateOf(false) }

    var zoomScale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val renderMutex = remember { Mutex() }

    // Manage PdfRenderer lifecycle cleanly
    var rendererHolder by remember(book.pdfPath) {
        mutableStateOf<Pair<ParcelFileDescriptor, PdfRenderer>?>(null)
    }

    DisposableEffect(book.pdfPath) {
        val path = book.pdfPath
        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        isLoading = true
        errorMessage = null
        renderedBitmap = null

        if (path.isNullOrBlank()) {
            errorMessage = "PDF fayl topilmadi"
            isLoading = false
        } else {
            val file = File(path)
            if (!file.exists() || !file.canRead()) {
                errorMessage = "PDF fayl topilmadi yoki o‘chirib yuborilgan"
                isLoading = false
            } else {
                try {
                    pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                    renderer = PdfRenderer(pfd)
                    val count = renderer.pageCount
                    if (count <= 0) {
                        errorMessage = "PDF hujjatda sahifalar mavjud emas"
                        renderer.close()
                        pfd.close()
                        renderer = null
                        pfd = null
                        isLoading = false
                    } else {
                        totalPages = count
                        if (currentPage > count) currentPage = count
                        rendererHolder = pfd to renderer
                    }
                } catch (e: Exception) {
                    errorMessage = "PDF faylni ochib bo‘lmadi: fayl shikastlangan bo‘lishi mumkin"
                    runCatching { renderer?.close() }
                    runCatching { pfd?.close() }
                    renderer = null
                    pfd = null
                    isLoading = false
                }
            }
        }

        onDispose {
            runCatching { renderer?.close() }
            runCatching { pfd?.close() }
            rendererHolder = null
        }
    }

    // Render active page off the main thread
    LaunchedEffect(rendererHolder, currentPage) {
        val pair = rendererHolder ?: return@LaunchedEffect
        val renderer = pair.second
        val pageIndex = (currentPage - 1).coerceIn(0, (renderer.pageCount - 1).coerceAtLeast(0))
        isLoading = true
        val bitmapResult = withContext(Dispatchers.IO) {
            renderMutex.withLock {
                runCatching {
                    renderer.openPage(pageIndex).use { page ->
                        val scale = 2.0f
                        val width = (page.width * scale).toInt().coerceIn(400, 2200)
                        val height = (page.height * scale).toInt().coerceIn(500, 3000)
                        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(AndroidColor.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp.asImageBitmap()
                    }
                }
            }
        }
        bitmapResult
            .onSuccess { bmp ->
                renderedBitmap = bmp
                errorMessage = null
                onPageChanged(pageIndex + 1, renderer.pageCount)
            }
            .onFailure {
                errorMessage = "Sahifani yuklashda xatolik yuz berdi"
            }
        isLoading = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Reader Canvas Area
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = if (isFullscreen) 0.dp else 64.dp,
                    bottom = if (isFullscreen) 0.dp else 78.dp
                )
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val next = (zoomScale * zoom).coerceIn(0.8f, 3.2f)
                        zoomScale = next
                        if (next > 1f) {
                            offsetX += pan.x
                            offsetY += pan.y
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            when {
                errorMessage != null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "«${book.title}» kitobi uchun qurilmangizdan PDF fayl tanlab biriktiring va shu yerda o‘qing.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = LuxuryBg),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("reader_attach_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PDF fayl tanlash")
                        }
                    }
                }

                isLoading && renderedBitmap == null -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AccentIce)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Sahifa yuklanmoqda...", color = TextSecondary)
                    }
                }

                renderedBitmap != null -> {
                    Image(
                        bitmap = renderedBitmap!!,
                        contentDescription = "${book.title}, $currentPage-sahifa",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .graphicsLayer {
                                scaleX = zoomScale
                                scaleY = zoomScale
                                translationX = offsetX
                                translationY = offsetY
                            }
                    )
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = AccentGold,
                            strokeWidth = 2.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .size(24.dp)
                        )
                    }
                }
            }
        }

        // Top Bar
        AnimatedVisibility(
            visible = !isFullscreen,
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = LuxuryCard.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, LuxuryBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("reader_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Yopish",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = book.author,
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { isFullscreen = true },
                        modifier = Modifier.testTag("reader_fullscreen_button")
                    ) {
                        Icon(Icons.Rounded.Fullscreen, contentDescription = "To‘liq ekran", tint = AccentIce)
                    }
                }
            }
        }

        // Exit fullscreen floating chip
        if (isFullscreen) {
            Surface(
                color = LuxuryCard.copy(alpha = 0.85f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, AccentIce.copy(alpha = 0.4f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                IconButton(onClick = { isFullscreen = false }) {
                    Icon(Icons.Rounded.FullscreenExit, contentDescription = "To‘liq ekrandan chiqish", tint = AccentIce)
                }
            }
        }

        // Bottom Controls Bar
        AnimatedVisibility(
            visible = !isFullscreen && totalPages > 0,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = LuxuryCard.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, LuxuryBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (currentPage > 1) {
                                    currentPage -= 1
                                    zoomScale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            },
                            enabled = currentPage > 1,
                            modifier = Modifier.testTag("reader_prev_page")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = "Oldingi sahifa")
                        }

                        TextButton(
                            onClick = { showJumpDialog = true },
                            modifier = Modifier.testTag("reader_page_jump_button")
                        ) {
                            Text(
                                text = "$currentPage / $totalPages",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = AccentGold
                            )
                        }

                        IconButton(
                            onClick = {
                                if (currentPage < totalPages) {
                                    currentPage += 1
                                    zoomScale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            },
                            enabled = currentPage < totalPages,
                            modifier = Modifier.testTag("reader_next_page")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = "Keyingi sahifa")
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { zoomScale = (zoomScale - 0.25f).coerceAtLeast(0.8f) }
                        ) {
                            Icon(Icons.Rounded.ZoomOut, contentDescription = "Kichraytirish", tint = AccentIce)
                        }
                        IconButton(
                            onClick = {
                                zoomScale = 1f
                                offsetX = 0f
                                offsetY = 0f
                            }
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Asl o‘lcham", tint = TextSecondary)
                        }
                        IconButton(
                            onClick = { zoomScale = (zoomScale + 0.25f).coerceAtMost(3.2f) }
                        ) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "Kattalashtirish", tint = AccentIce)
                        }
                    }
                }
            }
        }
    }

    if (showJumpDialog) {
        var pageInput by remember { mutableStateOf(currentPage.toString()) }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            containerColor = LuxuryCard,
            title = { Text("Sahifaga o‘tish") },
            text = {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { pageInput = it.filter(Char::isDigit) },
                    label = { Text("Sahifa raqami (1 – $totalPages)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = pageInput.toIntOrNull()?.coerceIn(1, totalPages) ?: currentPage
                        currentPage = target
                        zoomScale = 1f
                        offsetX = 0f
                        offsetY = 0f
                        showJumpDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentIce, contentColor = LuxuryBg)
                ) {
                    Text("O‘tish")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text("Bekor qilish", color = TextSecondary)
                }
            }
        )
    }
}
