package com.example.aifaceswapapp.presentation.screens.pages

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    onImageSelected: (android.net.Uri, String) -> Unit
) {
    var editMode by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null && editMode != null) {
            onImageSelected(uri, editMode!!)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8F4F8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { /* Open drawer */ }) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = Color.Black
                    )
                }

                // PRO Button
                Button(
                    onClick = { /* Navigate to PRO */ },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .width(130.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFFF6B9D),
                                        Color(0xFF9B6BFF)
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = android.R.drawable.ic_menu_view),
                                contentDescription = "Crown",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "PRO",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(
                        color = Color.Black,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )) {
                        append("Upload an image\nto ")
                    }
                    withStyle(style = SpanStyle(
                        color = Color(0xFF4A90E2),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )) {
                        append("remove")
                    }
                },
                lineHeight = 48.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Image Options
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Remove Object Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.85f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            editMode = "remove_object"
                            imagePickerLauncher.launch("image/*")
                        }
                ) {
                    // Background Image (use your drawable resource)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFB8D4A8))
                    ) {
                        // TODO: Add your actual image resource here
                        // Image(
                        //     painter = painterResource(id = R.drawable.picnic_image),
                        //     contentDescription = null,
                        //     contentScale = ContentScale.Crop,
                        //     modifier = Modifier.fillMaxSize()
                        // )
                    }

                    // Overlay with text
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.6f)
                                    ),
                                    startY = 200f
                                )
                            )
                    )

                    Text(
                        text = "Remove Object",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }

                // Remove Background Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.85f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            editMode = "remove_background"
                            imagePickerLauncher.launch("image/*")
                        }
                ) {
                    // Background Image (use your drawable resource)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFFFE5B4))
                    ) {
                        // TODO: Add your actual image resource here
                        // Image(
                        //     painter = painterResource(id = R.drawable.city_image),
                        //     contentDescription = null,
                        //     contentScale = ContentScale.Crop,
                        //     modifier = Modifier.fillMaxSize()
                        // )
                    }

                    // Overlay with text
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.6f)
                                    ),
                                    startY = 200f
                                )
                            )
                    )

                    Text(
                        text = "Remove Background",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}