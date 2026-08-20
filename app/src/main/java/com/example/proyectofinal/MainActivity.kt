package com.example.proyectofinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.proyectofinal.data.GameRepositoryImpl
import com.example.proyectofinal.data.local.AppDatabase
import com.example.proyectofinal.data.preferences.SettingsManager
import com.example.proyectofinal.data.remote.api.RetrofitClient
import com.example.proyectofinal.ui.navigation.NavGraph
import com.example.proyectofinal.ui.navigation.Screen
import com.example.proyectofinal.ui.theme.ProyectoFinalTheme
import com.example.proyectofinal.ui.viewmodel.GameViewModel
import com.example.proyectofinal.ui.viewmodel.GameViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = AppDatabase.getDatabase(this)
        val repository = GameRepositoryImpl(database.gameDao(), RetrofitClient.instance)
        val settingsManager = SettingsManager(this)
        val factory = GameViewModelFactory(repository, settingsManager)

        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel(factory = factory)
            val isDarkMode by viewModel.isDarkMode.collectAsState()

            ProyectoFinalTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()
                
                Scaffold(
                    bottomBar = {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentDestination = navBackStackEntry?.destination
                        
                        val showBottomBar = when(navBackStackEntry?.destination?.route) {
                            Screen.Home.route, Screen.Favorites.route, Screen.Settings.route -> true
                            else -> false
                        }

                        if (showBottomBar) {
                            NavigationBar {
                                val items = listOf(
                                    Triple(Screen.Home, "Inicio", Icons.Default.Home),
                                    Triple(Screen.Favorites, "Favoritos", Icons.Default.Favorite),
                                    Triple(Screen.Settings, "Ajustes", Icons.Default.Settings)
                                )
                                items.forEach { (screen, label, icon) ->
                                    NavigationBarItem(
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label) },
                                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    Surface(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        NavGraph(navController = navController, viewModel = viewModel)
                    }
                }
            }
        }
    }
}
