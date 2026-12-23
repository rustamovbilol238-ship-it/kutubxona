package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.LibraryRepository
import com.example.data.local.AppDatabase
import com.example.data.local.LocalFileStorage
import com.example.data.local.SessionPreferences
import com.example.ui.KutubxonaApp
import com.example.ui.state.KutubxonaViewModel
import com.example.ui.theme.KutubxonaTheme

class MainActivity : ComponentActivity() {

    private val viewModel: KutubxonaViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        val prefs = SessionPreferences(applicationContext)
        val fileStorage = LocalFileStorage(applicationContext)
        val repository = LibraryRepository(db, prefs, fileStorage)
        KutubxonaViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            KutubxonaTheme {
                KutubxonaApp(viewModel = viewModel)
            }
        }
    }
}
