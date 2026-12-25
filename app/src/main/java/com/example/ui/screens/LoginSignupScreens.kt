package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.PixEasyViewModel

@Composable
fun LoginSignupScreens(
    viewModel: PixEasyViewModel,
    onAuthSuccess: () -> Unit
) {
    var isLoginScreen by remember { mutableStateOf(true) }

    // Glow Animation State
    val infiniteTransition = rememberInfiniteTransition(label = "neon_glow")
    val glowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .drawBehind {
                // Soft neon ambient glow background at top-left and bottom-right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(PurpleNeon.copy(alpha = 0.15f), Color.Transparent),
                        radius = size.width * 1.5f + glowOffset
                    ),
                    center = Offset(0f, 0f)
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(PinkNeon.copy(alpha = 0.15f), Color.Transparent),
                        radius = size.width * 1.5f + glowOffset
                    ),
                    center = Offset(size.width, size.height)
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // PixEasy Premium Gradient Camera Logo
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PurpleNeon, PinkNeon, BlueNeon)
                        )
                    )
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(21.dp))
                        .background(BgDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "PixEasy Logo Camera Icon",
                        tint = Color.White,
                        modifier = Modifier.size(45.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "PixEasy",
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Share Your Moments",
                fontSize = 16.sp,
                fontWeight = FontWeight.Light,
                color = TextSecondary,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            AnimatedContent(
                targetState = isLoginScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith
                    fadeOut(animationSpec = tween(300))
                },
                label = "auth_screen_switch"
            ) { targetIsLogin ->
                if (targetIsLogin) {
                    LoginContent(
                        viewModel = viewModel,
                        onSignUpClick = { isLoginScreen = false },
                        onAuthSuccess = onAuthSuccess
                    )
                } else {
                    SignupContent(
                        viewModel = viewModel,
                        onLoginClick = { isLoginScreen = true },
                        onAuthSuccess = onAuthSuccess
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun LoginContent(
    viewModel: PixEasyViewModel,
    onSignUpClick: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Email Text Field
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email_input"),
            label = { Text("Email Address", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = PurpleNeon) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurpleNeon,
                unfocusedBorderColor = SurfaceLight,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = PinkNeon,
                focusedContainerColor = CardBg,
                unfocusedContainerColor = CardBg
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password Text Field
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password_input"),
            label = { Text("Password", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = PurpleNeon) },
            trailingIcon = {
                val icon = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(icon, contentDescription = "Toggle password visibility")
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PinkNeon,
                unfocusedBorderColor = SurfaceLight,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = PurpleNeon,
                focusedContainerColor = CardBg,
                unfocusedContainerColor = CardBg
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        // Forgot password
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = "Forgot Password?",
                color = BlueNeon,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { errorMessage = "Password reset link sent to $email (Mocked)" }
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = if (errorMessage!!.contains("sent")) BlueNeon else Color.Red,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Login Button
        Button(
            onClick = {
                isLoading = true
                viewModel.login(
                    email = email,
                    password = password,
                    onSuccess = {
                        isLoading = false
                        onAuthSuccess()
                    },
                    onError = {
                        isLoading = false
                        errorMessage = it
                    }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("submit_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(28.dp),
            enabled = !isLoading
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
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = "LOG IN",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = SurfaceLight)
            Text(
                text = "OR",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = SurfaceLight)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Third-party buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Google
            Button(
                onClick = {
                    isLoading = true
                    viewModel.login("google_user@gmail.com", "google", onAuthSuccess) {
                        isLoading = false
                        errorMessage = it
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Google",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Facebook
            Button(
                onClick = {
                    isLoading = true
                    viewModel.login("facebook_user@gmail.com", "facebook", onAuthSuccess) {
                        isLoading = false
                        errorMessage = it
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Facebook",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onSignUpClick() }
        ) {
            Text(text = "Don't have an account? ", color = TextSecondary, fontSize = 14.sp)
            Text(text = "Sign Up", color = PinkNeon, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun SignupContent(
    viewModel: PixEasyViewModel,
    onLoginClick: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Username TextBox
        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                errorMessage = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_username_input"),
            label = { Text("Username", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Username", tint = PurpleNeon) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurpleNeon,
                unfocusedBorderColor = SurfaceLight,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = PinkNeon,
                focusedContainerColor = CardBg,
                unfocusedContainerColor = CardBg
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Display Name TextBox
        OutlinedTextField(
            value = displayName,
            onValueChange = {
                displayName = it
                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Full Name", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Full Name", tint = PurpleNeon) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurpleNeon,
                unfocusedBorderColor = SurfaceLight,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = PinkNeon,
                focusedContainerColor = CardBg,
                unfocusedContainerColor = CardBg
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Email TextBox
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = PurpleNeon) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurpleNeon,
                unfocusedBorderColor = SurfaceLight,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = PinkNeon,
                focusedContainerColor = CardBg,
                unfocusedContainerColor = CardBg
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Password TextBox
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = PurpleNeon) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PinkNeon,
                unfocusedBorderColor = SurfaceLight,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = PurpleNeon,
                focusedContainerColor = CardBg,
                unfocusedContainerColor = CardBg
            ),
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Confirm Password TextBox
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Confirm Password", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Confirm Password", tint = PinkNeon) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PinkNeon,
                unfocusedBorderColor = SurfaceLight,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = PurpleNeon,
                focusedContainerColor = CardBg,
                unfocusedContainerColor = CardBg
            ),
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = Color.Red,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Create Account Button
        Button(
            onClick = {
                isLoading = true
                viewModel.signUp(
                    username = username,
                    displayName = displayName,
                    email = email,
                    password = password,
                    confirm = confirmPassword,
                    onSuccess = {
                        isLoading = false
                        onAuthSuccess()
                    },
                    onError = {
                        isLoading = false
                        errorMessage = it
                    }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(28.dp),
            enabled = !isLoading
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PinkNeon, PurpleNeon, BlueNeon)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = "CREATE ACCOUNT",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onLoginClick() }
        ) {
            Text(text = "Already have an account? ", color = TextSecondary, fontSize = 14.sp)
            Text(text = "Login", color = PurpleNeon, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
