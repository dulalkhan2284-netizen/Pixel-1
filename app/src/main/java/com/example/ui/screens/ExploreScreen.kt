package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.database.Post
import com.example.ui.components.PostImageRenderer
import com.example.ui.theme.*
import com.example.viewmodel.PixEasyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    viewModel: PixEasyViewModel,
    onUserClick: (String) -> Unit,
    onPostClick: (Int) -> Unit
) {
    val posts by viewModel.allPosts.collectAsState()
    var searchQueries by remember { mutableStateOf("") }
    var selectedPostDetails by remember { mutableStateOf<Post?>(null) }

    val filteredPosts = posts.filter { post ->
        post.caption.contains(searchQueries, ignoreCase = true) ||
        post.authorUsername.contains(searchQueries, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = searchQueries,
                        onValueChange = { searchQueries = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 12.dp)
                            .height(48.dp),
                        placeholder = { Text("Search creators, moments, taglines...", color = TextSecondary, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PurpleNeon) },
                        trailingIcon = {
                            if (searchQueries.isNotEmpty()) {
                                IconButton(onClick = { searchQueries = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PinkNeon,
                            unfocusedBorderColor = SurfaceLight,
                            focusedContainerColor = CardBg,
                            unfocusedContainerColor = CardBg
                        ),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark)
            )
        },
        containerColor = BgDark
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
        ) {
            // Trending Tags slider/chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tags = listOf("#cyberpunk", "#astrophotography", "#tokyo", "#synthwave")
                tags.forEach { tag ->
                    val isSelected = searchQueries.equals(tag, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) PurpleNeon else CardBg)
                            .border(1.dp, SurfaceLight, RoundedCornerShape(16.dp))
                            .clickable { searchQueries = if (isSelected) "" else tag }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tag,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Photo discovery Grid
            if (filteredPosts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No moments matches your search. 🔍\nTry searching something else!",
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 72.dp)
                ) {
                    items(filteredPosts, key = { it.id }) { post ->
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedPostDetails = post }
                        ) {
                            PostImageRenderer(
                                imageName = post.imageUrl,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // Expanded overlay details viewer popup on item tap
        if (selectedPostDetails != null) {
            ExploreDetailDialog(
                post = selectedPostDetails!!,
                onDismiss = { selectedPostDetails = null },
                onUserClick = {
                    selectedPostDetails = null
                    onUserClick(it)
                },
                onPostClick = {
                    selectedPostDetails = null
                    onPostClick(it)
                }
            )
        }
    }
}

@Composable
fun ExploreDetailDialog(
    post: Post,
    onDismiss: () -> Unit,
    onUserClick: (String) -> Unit,
    onPostClick: (Int) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.85f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .clickable(enabled = false) { }
                    .border(1.dp, SurfaceLight, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "@${post.authorUsername}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onUserClick(post.authorId) }
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close details", tint = Color.White)
                        }
                    }

                    // Photo moments renderer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clickable { onPostClick(post.id) }
                    ) {
                        PostImageRenderer(
                            imageName = post.imageUrl,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Content overlay
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = post.caption,
                            color = Color.White,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onPostClick(post.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = PurpleNeon),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Open Post Details", color = Color.White, fontSize = 12.sp)
                            }
                            
                            Text(
                                text = "View stats",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.clickable { onPostClick(post.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
