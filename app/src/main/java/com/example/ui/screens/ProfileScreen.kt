package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.database.Post
import com.example.database.User
import com.example.ui.components.PixelAvatarRenderer
import com.example.ui.components.PostImageRenderer
import com.example.ui.theme.*
import com.example.viewmodel.PixEasyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userId: String,
    viewModel: PixEasyViewModel,
    onBackClick: (() -> Unit)? = null, // null for main navigation bar
    onPostClick: (Int) -> Unit,
    onUserClick: (String) -> Unit
) {
    val user by viewModel.getUserProfile(userId).collectAsState(initial = null)
    val posts by viewModel.getUserPosts(userId).collectAsState(initial = emptyList())
    val currentUser by viewModel.currentUser.collectAsState()
    
    val isMe = currentUser?.id == userId
    val isFollowing by viewModel.getFollowState(userId).collectAsState(initial = false)
    val followersCount by viewModel.getFollowersCountFlow(userId).collectAsState(initial = 0)
    val followingCount by viewModel.getFollowingCountFlow(userId).collectAsState(initial = 0)

    var isEditingBio by remember { mutableStateOf(false) }
    var editedBio by remember { mutableStateOf("") }

    LaunchedEffect(user) {
        user?.let { editedBio = it.bio }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (user != null) "@${user?.id}" else "Profile",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Go back",
                                tint = Color.White
                            )
                        }
                    }
                },
                actions = {
                    if (isMe) {
                        IconButton(onClick = { viewModel.logout() }) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "Log out",
                                tint = PinkNeon
                            )
                        }
                    }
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
                .padding(horizontal = 16.dp)
        ) {
            if (user == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PurpleNeon)
                }
            } else {
                val u = user!!

                // Profile Info Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Avatar Ring
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.sweepGradient(
                                    colors = listOf(PurpleNeon, PinkNeon, BlueNeon, PurpleNeon)
                                )
                            )
                            .padding(3.dp)
                    ) {
                        PixelAvatarRenderer(
                            avatarUrl = u.avatarUrl,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    // Metrics (Posts, Followers, Following)
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        ProfileMetric(count = posts.size, label = "Posts")
                        ProfileMetric(count = followersCount, label = "Followers")
                        ProfileMetric(count = followingCount, label = "Following")
                    }
                }

                // Name & Bio Section
                Text(
                    text = u.displayName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 2.dp)
                )

                if (isEditingBio) {
                    OutlinedTextField(
                        value = editedBio,
                        onValueChange = { editedBio = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PurpleNeon,
                            unfocusedBorderColor = SurfaceLight
                        ),
                        maxLines = 3
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                isEditingBio = false
                                viewModel.updateBio(editedBio)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PurpleNeon),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save", color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { isEditingBio = false },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = u.bio,
                            fontSize = 14.sp,
                            color = TextSecondary,
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (isMe) {
                            IconButton(onClick = { isEditingBio = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Bio", tint = PurpleNeon, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Action Buttons (Follow / Edit Bio / Share Profile)
                if (isMe) {
                    OutlinedButton(
                        onClick = { isEditingBio = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .border(1.dp, SurfaceLight, RoundedCornerShape(10.dp)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Edit Bio", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Follow Button with beautiful neon gradient state
                    Button(
                        onClick = { viewModel.toggleFollow(u.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    if (isFollowing) {
                                        Brush.linearGradient(colors = listOf(SurfaceLight, SurfaceLight))
                                    } else {
                                        Brush.linearGradient(colors = listOf(PurpleNeon, PinkNeon))
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isFollowing) "FOLLOWING" else "FOLLOW",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isFollowing) TextSecondary else Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Gallery Grid Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.GridOn,
                        contentDescription = "Grid posts View",
                        tint = PinkNeon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Moments",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Grid of users' posts
                if (posts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No moments shared yet. 👋",
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(posts) { p ->
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onPostClick(p.id) }
                            ) {
                                PostImageRenderer(
                                    imageName = p.imageUrl,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileMetric(count: Int, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = count.toString(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary
        )
    }
}
