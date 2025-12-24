package com.example.aifaceswapapp.presentation.screens.pages

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    imageUri: Uri,
    mode: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var processedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // For Object Removal
    val paths = remember { mutableStateListOf<Pair<Path, Float>>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }
    var brushSize by remember { mutableFloatStateOf(40f) }
    val inpaintManager = remember { InpaintManager(context) }

    suspend fun processBackgroundRemoval(bitmap: Bitmap?, onResult: (Bitmap?) -> Unit) {
        if (bitmap == null) return
        isProcessing = true
        
        val options = SubjectSegmenterOptions.Builder()
            .enableForegroundBitmap()
            .build()
        val segmenter = SubjectSegmentation.getClient(options)
        val inputImage = InputImage.fromBitmap(bitmap, 0)

        segmenter.process(inputImage)
            .addOnSuccessListener { result ->
                onResult(result.foregroundBitmap)
                isProcessing = false
            }
            .addOnFailureListener { e ->
                errorMessage = "Processing failed: ${e.message}"
                isProcessing = false
            }
    }

    suspend fun processObjectRemoval() {
        val original = originalBitmap ?: return
        isProcessing = true
        
        withContext(Dispatchers.Default) {
            // Create mask bitmap from paths
            val maskBitmap = Bitmap.createBitmap(original.width, original.height, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(maskBitmap)
            val androidPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE
                style = android.graphics.Paint.Style.STROKE
                strokeCap = android.graphics.Paint.Cap.ROUND
                isAntiAlias = true
            }

            // Note: Scaling logic should be added here if Canvas size != Bitmap size
            // For now, drawing directly
            paths.forEach { (path, size) ->
                androidPaint.strokeWidth = size
                canvas.drawPath(path.asAndroidPath(), androidPaint)
            }
            
            val result = inpaintManager.inpaint(original, maskBitmap)
            processedBitmap = result
            isProcessing = false
            paths.clear()
        }
    }

    // Load initial image
    LaunchedEffect(imageUri) {
        withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                originalBitmap = bitmap
                if (mode == "remove_background") {
                    processBackgroundRemoval(bitmap) { result ->
                        processedBitmap = result
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load image: ${e.message}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (mode == "remove_background") "Remove Background" else "Remove Object") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Save functionality */ }) {
                        Icon(Icons.Default.Check, contentDescription = "Save")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF121212)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Image Display Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val displayBitmap = processedBitmap ?: originalBitmap
                    
                    if (displayBitmap != null) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Image(
                                bitmap = displayBitmap.asImageBitmap(),
                                contentDescription = "Edit Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                            
                            if (mode == "remove_object" && processedBitmap == null) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(Unit) {
                                            detectDragGestures(
                                                onDragStart = { offset ->
                                                    currentPath = Path().apply { moveTo(offset.x, offset.y) }
                                                },
                                                onDrag = { change, _ ->
                                                    currentPath?.lineTo(change.position.x, change.position.y)
                                                    // Force recompose
                                                    val path = currentPath
                                                    currentPath = null
                                                    currentPath = path
                                                },
                                                onDragEnd = {
                                                    currentPath?.let { paths.add(it to brushSize) }
                                                    currentPath = null
                                                }
                                            )
                                        }
                                ) {
                                    paths.forEach { (path, size) ->
                                        drawPath(path, Color.White.copy(alpha = 0.5f), style = Stroke(width = size, cap = StrokeCap.Round))
                                    }
                                    currentPath?.let { path ->
                                        drawPath(path, Color.White.copy(alpha = 0.5f), style = Stroke(width = brushSize, cap = StrokeCap.Round))
                                    }
                                }
                            }
                        }
                    }

                    if (isProcessing) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }

                // Controls Area
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (mode == "remove_background") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ControlButton(
                                    label = "Original",
                                    icon = Icons.Default.Refresh,
                                    onClick = { processedBitmap = null }
                                )
                                ControlButton(
                                    label = "Remove BG",
                                    icon = Icons.Default.Check,
                                    onClick = {
                                        scope.launch {
                                            processBackgroundRemoval(originalBitmap) { result ->
                                                processedBitmap = result
                                            }
                                        }
                                    }
                                )
                            }
                        } else {
                            if (processedBitmap == null) {
                                Text(
                                    "Brush over the object you want to remove",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                                Slider(
                                    value = brushSize,
                                    onValueChange = { brushSize = it },
                                    valueRange = 10f..100f,
                                    modifier = Modifier.padding(horizontal = 32.dp)
                                )
                                Button(
                                    onClick = { scope.launch { processObjectRemoval() } },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2)),
                                    enabled = paths.isNotEmpty() && !isProcessing
                                ) {
                                    Text("Erase Object")
                                }
                            } else {
                                ControlButton(
                                    label = "Reset",
                                    icon = Icons.Default.Refresh,
                                    onClick = { processedBitmap = null; paths.clear() }
                                )
                            }
                        }
                    }
                }
            }
            
            errorMessage?.let { msg ->
                Snackbar(
                    action = {
                        TextButton(onClick = { errorMessage = null }) {
                            Text("OK")
                        }
                    },
                    modifier = Modifier.padding(16.dp).align(Alignment.BottomCenter)
                ) {
                    Text(msg)
                }
            }
        }
    }
}

@Composable
fun ControlButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(Color(0xFF333333), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, color = Color.White, fontSize = 12.sp)
    }
}
