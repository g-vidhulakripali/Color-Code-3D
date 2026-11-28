package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.SharedPreferencesGameProgressStorage
import com.example.ui.screens.GameScreen
import com.example.ui.theme.ColorCodeTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val progressStorage = SharedPreferencesGameProgressStorage(applicationContext)
        setContent {
            ColorCodeTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModel.provideFactory(progressStorage)
                )
                GameScreen(viewModel = gameViewModel)
            }
        }
    }
}
