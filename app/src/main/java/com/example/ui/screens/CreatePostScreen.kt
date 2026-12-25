package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.PostImageRenderer
import com.example.ui.theme.*
import com.example.viewmodel.PixEasyViewModel

data class VisualPreset(
    val id: String,
    val name: String,
    val primaryColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    viewModel: PixEasyViewModel,
    onPostCreated: () -> Unit
) {
    var caption by remember { mutableStateOf("") }
    var selectedPresetId by remember { mutableStateOf("mesh_pink_purple") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPosting by remember { mutableStateOf(false) }

    val presets = listOf(
        VisualPreset("mesh_pink_purple", "Neon Mesh", PurpleNeon),
        VisualPreset("nebula_dark", "Stellar Nebula", BlueNeon),
        VisualPreset("grid_synthwave", "Retro Grid", PinkNeon),
        VisualPreset("green_aurora", "Aura Lights", Color(0xFF00FF8C)),
        VisualPreset("preset_neon_fusion", "Neon Fusion", Color(0xFFFF85E2)),
        VisualPreset("preset_sunset_cyber", "Cyber Sunset", Color(0xFFFF4B2B)),
        VisualPreset("preset_glitch_matrix", "Glitch Matrix", Color(0xFF00FFCC))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Share Your Moment",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BgDark,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = BgDark
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live Preview Card
            Text(
                text = "POST PREVIEW",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.2f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardBg)
                    .border(2.dp, Brush.linearGradient(listOf(PurpleNeon, PinkNeon)), RoundedCornerShape(20.dp))
            ) {
                PostImageRenderer(
                    imageName = selectedPresetId,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Overlay text
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Preset: " + presets.find { it.id == selectedPresetId }?.name,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Preset Selector Row
            Text(
                text = "SELECT DIGITAL ARTWORK PRESET",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(presets) { preset ->
                    val isSelected = preset.id == selectedPresetId
                    Box(
                        modifier = Modifier
                            .width(86.dp)
                            .height(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardBg)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                brush = if (isSelected) {
                                    Brush.linearGradient(listOf(PurpleNeon, PinkNeon))
                                } else {
                                    SolidColor(SurfaceLight)
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedPresetId = preset.id }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.name,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Caption TextBox
            Text(
                text = "CAPTION",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = caption,
                onValueChange = {
                    caption = it
                    errorMessage = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                placeholder = { Text("What's on your mind? Write a beautiful caption... ✨", color = TextSecondary, fontSize = 14.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = PurpleNeon,
                    unfocusedBorderColor = SurfaceLight,
                    focusedContainerColor = CardBg,
                    unfocusedContainerColor = CardBg
                ),
                shape = RoundedCornerShape(16.dp),
                maxLines = 4
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = Color.Red,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Post Moment Button (With glowing gradient)
            Button(
                onClick = {
                    if (caption.trim().isEmpty()) {
                        errorMessage = "Please enter a caption to describe your moment"
                        return@Button
                    }
                    isPosting = true
                    viewModel.createNewPost(
                        imageUrl = selectedPresetId,
                        caption = caption.trim(),
                        onSuccess = {
                            isPosting = false
                            caption = ""
                            onPostCreated()
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(28.dp),
                enabled = !isPosting
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PurpleNeon, PinkNeon, BlueNeon)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPosting) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = "SHARE MOMENT",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
