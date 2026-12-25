package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.database.Post
import com.example.ui.components.CommentsDialog
import com.example.ui.theme.BgDark
import com.example.viewmodel.PixEasyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    postId: Int,
    viewModel: PixEasyViewModel,
    onBackClick: () -> Unit,
    onUserClick: (String) -> Unit
) {
    val posts by viewModel.allPosts.collectAsState()
    val post = posts.find { it.id == postId }

    var isCommenting by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Details", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark, titleContentColor = Color.White)
            )
        },
        containerColor = BgDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            if (post == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Post not found", color = Color.White)
                }
            } else {
                PostCard(
                    post = post,
                    viewModel = viewModel,
                    onUserClick = onUserClick,
                    onCommentClick = { isCommenting = true }
                )
            }
        }

        if (isCommenting && post != null) {
            CommentsDialog(
                postId = post.id,
                viewModel = viewModel,
                onDismissRequest = { isCommenting = false }
            )
        }
    }
}
