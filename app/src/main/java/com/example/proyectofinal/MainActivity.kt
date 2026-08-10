package com.example.proyectofinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.proyectofinal.data.GameRepositoryImpl
import com.example.proyectofinal.data.local.AppDatabase
import com.example.proyectofinal.data.preferences.SettingsManager
import com.example.proyectofinal.data.remote.api.RetrofitClient
import com.example.proyectofinal.ui.navigation.NavGraph
import com.example.proyectofinal.ui.theme.ProyectoFinalTheme
import com.example.proyectofinal.ui.viewmodel.GameViewModel
import com.example.proyectofinal.ui.viewmodel.GameViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Manual DI for simplicity in this stage
        val database = AppDatabase.getDatabase(this)
        val repository = GameRepositoryImpl(database.gameDao(), RetrofitClient.instance)
        val settingsManager = SettingsManager(this)
        val factory = GameViewModelFactory(repository, settingsManager)

        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel(factory = factory)
            val isDarkMode by viewModel.isDarkMode.collectAsState()

            ProyectoFinalTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(navController = navController, viewModel = viewModel)
                }
            }
        }
    }
}
