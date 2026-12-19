package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MangaRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.MangaDatabase
import com.example.ui.MangaSenseiApp
import com.example.ui.theme.MangaSenseiTheme
import com.example.viewmodel.MangaViewModel
import com.example.viewmodel.MangaViewModelFactory
import com.example.voice.VoiceManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = MangaDatabase.getInstance(applicationContext)
        val aiRepository = PlaceholderAiRepository()
        val repository = MangaRepository(
            context = applicationContext,
            dao = database.mangaDao(),
            aiRepository = aiRepository,
        )
        val voiceManager = VoiceManager(applicationContext)
        val viewModel = ViewModelProvider(
            this,
            MangaViewModelFactory(repository, voiceManager),
        )[MangaViewModel::class.java]

        setContent {
            val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            MangaSenseiTheme(darkTheme = isDark) {
                MangaSenseiApp(viewModel = viewModel)
            }
        }
    }
}
