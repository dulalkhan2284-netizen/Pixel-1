package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ModeComment
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.database.Post
import com.example.database.User
import com.example.ui.components.CommentsDialog
import com.example.ui.components.PixelAvatarRenderer
import com.example.ui.components.PostImageRenderer
import com.example.ui.theme.*
import com.example.viewmodel.PixEasyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: PixEasyViewModel,
    onUserClick: (String) -> Unit,
    onExploreClick: () -> Unit
) {
    val posts by viewModel.followingFeed.collectAsState()
    val suggestedUsers by viewModel.suggestedUsers.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    
    var activeCommentingPostId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.linearGradient(listOf(PurpleNeon, PinkNeon)))
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BgDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = "Logo",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "PixEasy",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark)
            )
        },
        containerColor = BgDark
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 72.dp)
        ) {
            // Suggestion Header & Slider (Shows people to follow at the top)
            item {
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text(
                        text = "Suggested Creators",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                    Text(
                        text = "Follow creators to customize your personal moments feed",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                    )
                    
                    if (suggestedUsers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No creators found. You are connected! 💫", color = TextSecondary, fontSize = 13.sp)
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(suggestedUsers) { user ->
                                SuggestedUserCard(
                                    user = user,
                                    viewModel = viewModel,
                                    onUserClick = onUserClick
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = SurfaceLight, thickness = 1.dp)
                }
            }

            // Feed posts
            if (posts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp, start = 24.dp, end = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Your Moments Feed is Empty",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "You are not following any other creators yet, or they haven't posted. Tap on 'Suggested Creators' above to follow them, or explore the general feed!",
                            color = TextSecondary,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onExploreClick,
                            colors = ButtonDefaults.buttonColors(containerColor = PurpleNeon),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("EXPLORE MOMENTS", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            } else {
                items(posts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        viewModel = viewModel,
                        onUserClick = onUserClick,
                        onCommentClick = { activeCommentingPostId = post.id }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        // Active commenting drawer popup
        if (activeCommentingPostId != null) {
            CommentsDialog(
                postId = activeCommentingPostId!!,
                viewModel = viewModel,
                onDismissRequest = { activeCommentingPostId = null }
            )
        }
    }
}

@Composable
fun SuggestedUserCard(
    user: User,
    viewModel: PixEasyViewModel,
    onUserClick: (String) -> Unit
) {
    val isFollowing by viewModel.getFollowState(user.id).collectAsState(initial = false)

    Card(
        modifier = Modifier
            .width(135.dp)
            .border(1.dp, SurfaceLight, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .clickable { onUserClick(user.id) }
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(PurpleNeon, BlueNeon)))
                    .padding(2.dp)
            ) {
                PixelAvatarRenderer(
                    avatarUrl = user.avatarUrl,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = user.displayName,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = "@${user.id}",
                color = TextSecondary,
                fontSize = 11.sp,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Minimalist Folow Toggle Button inside card
            Button(
                onClick = { viewModel.toggleFollow(user.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFollowing) SurfaceLight else PurpleNeon
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isFollowing) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = "Follow status icon",
                        tint = if (isFollowing) TextSecondary else Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isFollowing) "Joined" else "Follow",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isFollowing) TextSecondary else Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun PostCard(
    post: Post,
    viewModel: PixEasyViewModel,
    onUserClick: (String) -> Unit,
    onCommentClick: () -> Unit
) {
    val hasLiked by viewModel.hasLikedPost(post.id).collectAsState(initial = false)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceLight, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            
            // Post Header (Author profile links)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onUserClick(post.authorId) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(PurpleNeon, PinkNeon)))
                        .padding(2.dp)
                ) {
                    PixelAvatarRenderer(
                        avatarUrl = post.authorAvatarUrl,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.authorUsername,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tokyo, Japan • 2h ago",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Post Visual Image Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                PostImageRenderer(
                    imageName = post.imageUrl,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Post action controls (likes, comments count indicators)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Like action
                IconButton(onClick = { viewModel.toggleLike(post.id) }) {
                    Icon(
                        imageVector = if (hasLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like icon",
                        tint = if (hasLiked) PinkNeon else Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Comment action
                IconButton(onClick = onCommentClick) {
                    Icon(
                        imageVector = Icons.Default.ModeComment,
                        contentDescription = "Comment button",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Post Stats
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            ) {
                // Likes statement
                Text(
                    text = "${post.likesCount} likes",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Caption statement
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = post.authorId + " ",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = post.caption,
                        color = Color.White,
                        fontSize = 13.sp,
                        maxLines = 3,
                        lineHeight = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // View comments launcher trigger link
                if (post.commentsCount > 0) {
                    Text(
                        text = "View all ${post.commentsCount} comments",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clickable { onCommentClick() }
                            .padding(vertical = 4.dp)
                    )
                } else {
                    Text(
                        text = "Add a comment...",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clickable { onCommentClick() }
                            .padding(vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
