package com.example.aifaceswapapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.aifaceswapapp.presentation.screens.pages.EditorScreen
import com.example.aifaceswapapp.presentation.screens.pages.HomeScreen
import com.example.aifaceswapapp.presentation.screens.pages.SplashScreen
import android.net.Uri

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }


@Composable
private fun AppNavigation() {
    var showSplash by remember { mutableStateOf(true) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var editMode by remember { mutableStateOf<String?>(null) }

    when {
        showSplash -> {
            SplashScreen(
                onNavigateToHome = {
                    showSplash = false
                }
            )
        }
        selectedImageUri != null && editMode != null -> {
            EditorScreen(
                imageUri = selectedImageUri!!,
                mode = editMode!!,
                onBack = {
                    selectedImageUri = null
                    editMode = null
                }
            )
        }
        else -> {
            HomeScreen(
                onImageSelected = { uri, mode ->
                    selectedImageUri = uri
                    editMode = mode
                }
            )
        }
    }
}