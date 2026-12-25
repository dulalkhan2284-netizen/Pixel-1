package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.PixEasyViewModel

sealed interface PixScreen {
    object LoginSignup : PixScreen
    object Feed : PixScreen
    object Explore : PixScreen
    object CreatePost : PixScreen
    data class UserProfile(val userId: String) : PixScreen
    data class PostDetail(val postId: Int, val previousScreen: PixScreen) : PixScreen
}

@Composable
fun PixEasyAppMain(viewModel: PixEasyViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val activeSession by viewModel.activeSession.collectAsState()

    // Navigation Stack State
    val navigationStack = remember { mutableStateListOf<PixScreen>(PixScreen.LoginSignup) }
    val currentScreen = navigationStack.lastOrNull() ?: PixScreen.LoginSignup

    fun navigateTo(screen: PixScreen) {
        // Prevent duplicate consecutive entries
        if (navigationStack.lastOrNull() != screen) {
            navigationStack.add(screen)
        }
    }

    fun navigateBack() {
        if (navigationStack.size > 1) {
            navigationStack.removeLast()
        }
    }

    fun navigateRoot(screen: PixScreen) {
        navigationStack.clear()
        navigationStack.add(screen)
    }

    // Reactive Authentication guard
    LaunchedEffect(currentUser) {
        if (currentUser == null) {
            navigateRoot(PixScreen.LoginSignup)
        } else if (currentScreen == PixScreen.LoginSignup) {
            navigateRoot(PixScreen.Feed)
        }
    }

    // Handle system back gesture
    BackHandler(enabled = navigationStack.size > 1) {
        navigateBack()
    }

    Scaffold(
        bottomBar = {
            if (currentUser != null && currentScreen != PixScreen.LoginSignup) {
                NavigationBar(
                    modifier = Modifier
                        .background(BgDark)
                        .navigationBarsPadding(),
                    containerColor = CardBg,
                    tonalElevation = 8.dp
                ) {
                    // Home
                    val isHome = currentScreen is PixScreen.Feed
                    NavigationBarItem(
                        selected = isHome,
                        onClick = { navigateRoot(PixScreen.Feed) },
                        icon = {
                            Icon(
                                imageVector = if (isHome) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Home feed"
                            )
                        },
                        label = { Text("Feed", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = PinkNeon,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = PurpleNeon
                        )
                    )

                    // Explore
                    val isExplore = currentScreen is PixScreen.Explore
                    NavigationBarItem(
                        selected = isExplore,
                        onClick = { navigateRoot(PixScreen.Explore) },
                        icon = {
                            Icon(
                                imageVector = if (isExplore) Icons.Filled.Explore else Icons.Outlined.Explore,
                                contentDescription = "Explore feed"
                            )
                        },
                        label = { Text("Explore", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = PinkNeon,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = PurpleNeon
                        )
                    )

                    // Share Post
                    val isCreate = currentScreen is PixScreen.CreatePost
                    NavigationBarItem(
                        selected = isCreate,
                        onClick = { navigateRoot(PixScreen.CreatePost) },
                        icon = {
                            Icon(
                                imageVector = if (isCreate) Icons.Filled.AddCircle else Icons.Filled.AddCircleOutline,
                                contentDescription = "Share Moment"
                            )
                        },
                        label = { Text("Share", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = PinkNeon,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = PurpleNeon
                        )
                    )

                    // Profile
                    val isProfile = currentScreen is PixScreen.UserProfile && (currentScreen as PixScreen.UserProfile).userId == currentUser?.id
                    NavigationBarItem(
                        selected = isProfile,
                        onClick = { navigateRoot(PixScreen.UserProfile(currentUser!!.id)) },
                        icon = {
                            Icon(
                                imageVector = if (isProfile) Icons.Filled.Person else Icons.Outlined.Person,
                                contentDescription = "My profile"
                            )
                        },
                        label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = PinkNeon,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = PurpleNeon
                        )
                    )
                }
            }
        },
        containerColor = BgDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (currentUser != null && currentScreen != PixScreen.LoginSignup) 0.dp else 0.dp) // standard height offset handled inside screen Scaffold
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    slideInHorizontally(
                        animationSpec = tween(300),
                        initialOffsetX = { fullWidth -> if (targetState is PixScreen.LoginSignup) -fullWidth else fullWidth }
                    ) togetherWith slideOutHorizontally(
                        animationSpec = tween(300),
                        targetOffsetX = { fullWidth -> if (targetState is PixScreen.LoginSignup) fullWidth else -fullWidth }
                    )
                },
                label = "pixeasy_navigator"
            ) { screen ->
                when (screen) {
                    is PixScreen.LoginSignup -> {
                        LoginSignupScreens(
                            viewModel = viewModel,
                            onAuthSuccess = {
                                navigateRoot(PixScreen.Feed)
                            }
                        )
                    }
                    is PixScreen.Feed -> {
                        FeedScreen(
                            viewModel = viewModel,
                            onUserClick = { clickedId ->
                                navigateTo(PixScreen.UserProfile(clickedId))
                            },
                            onExploreClick = {
                                navigateRoot(PixScreen.Explore)
                            }
                        )
                    }
                    is PixScreen.Explore -> {
                        ExploreScreen(
                            viewModel = viewModel,
                            onUserClick = { clickedId ->
                                navigateTo(PixScreen.UserProfile(clickedId))
                            },
                            onPostClick = { clickedPostId ->
                                navigateTo(PixScreen.PostDetail(clickedPostId, PixScreen.Explore))
                            }
                        )
                    }
                    is PixScreen.CreatePost -> {
                        CreatePostScreen(
                            viewModel = viewModel,
                            onPostCreated = {
                                navigateRoot(PixScreen.Feed)
                            }
                        )
                    }
                    is PixScreen.UserProfile -> {
                        ProfileScreen(
                            userId = screen.userId,
                            viewModel = viewModel,
                            onBackClick = if (navigationStack.size > 1) { { navigateBack() } } else null,
                            onPostClick = { clickedPostId ->
                                navigateTo(PixScreen.PostDetail(clickedPostId, screen))
                            },
                            onUserClick = { clickedId ->
                                navigateTo(PixScreen.UserProfile(clickedId))
                            }
                        )
                    }
                    is PixScreen.PostDetail -> {
                        PostDetailScreen(
                            postId = screen.postId,
                            viewModel = viewModel,
                            onBackClick = { navigateBack() },
                            onUserClick = { clickedId ->
                                navigateTo(PixScreen.UserProfile(clickedId))
                            }
                        )
                    }
                }
            }
        }
    }
}
