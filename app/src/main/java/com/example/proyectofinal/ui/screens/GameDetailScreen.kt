package com.example.proyectofinal.ui.screens

import android.Manifest
import android.graphics.Bitmap
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.proyectofinal.ui.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    gameId: Int,
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val game = uiState.games.find { it.id == gameId }
    var capturedImage by remember { mutableStateOf<Bitmap?>(null) }
    var cameraMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    
    var userNote by remember(game?.userNote) { mutableStateOf(game?.userNote ?: "") }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        capturedImage = bitmap
        cameraMessage = if (bitmap == null) "No se capturó ninguna foto" else null
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch()
        } else {
            cameraMessage = "Permiso de cámara denegado. Puedes concederlo desde los ajustes del dispositivo."
        }
    }

    val openCamera = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            cameraLauncher.launch()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(game?.title ?: "Detalle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = openCamera, enabled = game != null) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Tomar foto")
                    }
                }
            )
        }
    ) { padding ->
        if (game == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                if (uiState.isLoading) {
                    CircularProgressIndicator()
                } else {
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                        Text("No se encontró este juego")
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = viewModel::refreshGames) { Text("Actualizar catálogo") }
                    }
                }
            }
        } else {
            game.let {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                AsyncImage(
                    model = it.thumbnailUrl,
                    contentDescription = "Portada de ${it.title}",
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Crop
                )
                
                capturedImage?.let { bitmap ->
                    Spacer(Modifier.height(16.dp))
                    Text("Tu foto de colección:", style = MaterialTheme.typography.titleSmall)
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Captured image",
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                cameraMessage?.let { message ->
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(message, modifier = Modifier.padding(12.dp))
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(it.title, style = MaterialTheme.typography.headlineMedium)
                Text(it.genre, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                
                Spacer(Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Mi Reseña Personal", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(
                            value = userNote,
                            onValueChange = { userNote = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Escribe algo sobre este juego...") },
                            trailingIcon = {
                                IconButton(onClick = { 
                                    viewModel.updateGameNote(it.id, userNote)
                                    Toast.makeText(context, "Reseña guardada", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.Save, contentDescription = "Guardar reseña")
                                }
                            }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text("Descripción", style = MaterialTheme.typography.titleMedium)
                Text(it.shortDescription, style = MaterialTheme.typography.bodyLarge)

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { viewModel.toggleFavorite(it) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (it.isFavorite) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (it.isFavorite) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(if (it.isFavorite) "Quitar de favoritos" else "Añadir a favoritos")
                }
            }
            }
        }
    }
}
