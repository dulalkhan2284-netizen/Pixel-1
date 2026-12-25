package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PixEasyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PixEasyRepository

    val activeSession: StateFlow<Session?>
    val currentUser: StateFlow<User?>
    val allPosts: StateFlow<List<Post>>
    val followingFeed: StateFlow<List<Post>>

    // Search and Suggestion lists
    val suggestedUsers: StateFlow<List<User>>

    init {
        val db = PixEasyRepository.getDatabase(application)
        repository = PixEasyRepository(db)

        // Seed data initialization asynchronously
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }

        activeSession = repository.activeSession.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        @OptIn(ExperimentalCoroutinesApi::class)
        currentUser = repository.activeSession
            .flatMapLatest { session ->
                if (session?.activeUserId != null) {
                    repository.getUserById(session.activeUserId)
                } else {
                    flowOf(null)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

        allPosts = repository.getAllPosts().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        @OptIn(ExperimentalCoroutinesApi::class)
        followingFeed = currentUser
            .flatMapLatest { user ->
                if (user != null) {
                    repository.getFollowingFeed(user.id)
                } else {
                    flowOf(emptyList())
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        @OptIn(ExperimentalCoroutinesApi::class)
        suggestedUsers = currentUser
            .flatMapLatest { user ->
                if (user != null) {
                    repository.getSuggestedUsers(user.id)
                } else {
                    flowOf(emptyList())
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    // --- Authentication Actions ---
    fun login(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (email.isEmpty() || password.isEmpty()) {
            onError("Please enter both email and password")
            return
        }

        viewModelScope.launch {
            // Check in local Room database if there is a user with this email
            val cleanEmail = email.trim().lowercase()
            val cleanUsername = cleanEmail.substringBefore("@")
            
            var existingUser = repository.getUserByEmailSync(cleanEmail)
            if (existingUser == null) {
                // For demo/prototype and beginner-friendliness, we automatically register a user upon logging in!
                // Or we can check if they typed correct mock, but registration auto-generation is extremely convenient.
                // Let's check: if username starts with admin/test, or any typical format, let's create a user profile!
                existingUser = User(
                    id = if (cleanUsername.isNotEmpty()) cleanUsername else "user_${System.currentTimeMillis() % 10000}",
                    email = cleanEmail,
                    displayName = cleanUsername.replaceFirstChar { it.uppercase() },
                    bio = "Newly joined PixEasy enthusiast! ✨ • Sharing moments.",
                    avatarUrl = "avatar_gradient_pink"
                )
                repository.insertUser(existingUser)
            }
            
            repository.setLoggedInUser(existingUser.id)
            onSuccess()
        }
    }

    fun signUp(
        username: String,
        displayName: String,
        email: String,
        password: String,
        confirm: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanUser = username.trim().lowercase().replace(" ", "_")
        val cleanEmail = email.trim().lowercase()

        if (cleanUser.isEmpty() || displayName.isEmpty() || cleanEmail.isEmpty() || password.isEmpty()) {
            onError("All fields are required")
            return
        }
        if (password != confirm) {
            onError("Passwords do not match")
            return
        }
        if (password.length < 4) {
            onError("Password must be at least 4 characters long")
            return
        }

        viewModelScope.launch {
            val userByUsername = repository.getUserByIdSync(cleanUser)
            if (userByUsername != null) {
                onError("Username @$cleanUser is already taken!")
                return@launch
            }

            val newUser = User(
                id = cleanUser,
                email = cleanEmail,
                displayName = displayName.trim(),
                bio = "Sharing beautiful moments on PixEasy! 📸🌈",
                avatarUrl = listOf(
                    "avatar_gradient_pink",
                    "avatar_gradient_purple",
                    "avatar_gradient_blue",
                    "avatar_gradient_green"
                ).random()
            )

            repository.insertUser(newUser)
            repository.setLoggedInUser(newUser.id)
            onSuccess()
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    // --- Social Interactions ---
    fun toggleLike(postId: Int) {
        val activeUser = currentUser.value ?: return
        viewModelScope.launch {
            repository.toggleLike(postId, activeUser.id)
        }
    }

    fun addComment(postId: Int, text: String) {
        val activeUser = currentUser.value ?: return
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            repository.addComment(
                postId = postId,
                userId = activeUser.id,
                username = activeUser.id,
                avatarUrl = activeUser.avatarUrl,
                text = text.trim()
            )
        }
    }

    fun toggleFollow(targetUserId: String) {
        val activeUser = currentUser.value ?: return
        if (activeUser.id == targetUserId) return // can't follow yourself!

        viewModelScope.launch {
            val following = repository.isFollowing(activeUser.id, targetUserId).first()
            if (following) {
                repository.unfollowUser(activeUser.id, targetUserId)
            } else {
                repository.followUser(activeUser.id, targetUserId)
            }
        }
    }

    fun createNewPost(imageUrl: String, caption: String, onSuccess: () -> Unit) {
        val activeUser = currentUser.value ?: return
        viewModelScope.launch {
            repository.createPost(
                authorId = activeUser.id,
                authorUsername = activeUser.id,
                authorAvatarUrl = activeUser.avatarUrl,
                imageUrl = imageUrl,
                caption = caption
            )
            onSuccess()
        }
    }

    fun updateBio(newBio: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(bio = newBio)
            repository.insertUser(updatedUser)
        }
    }

    // --- Dynamic flow fetches (For detail screens and sheets) ---
    fun getFollowState(userId: String): Flow<Boolean> {
        val activeUser = currentUser.value ?: return flowOf(false)
        return repository.isFollowing(activeUser.id, userId)
    }

    fun getUserProfile(userId: String): Flow<User?> = repository.getUserById(userId)

    fun getUserPosts(userId: String): Flow<List<Post>> = repository.getPostsByAuthor(userId)

    fun getCommentsForPost(postId: Int): Flow<List<Comment>> = repository.getCommentsForPost(postId)

    fun hasLikedPost(postId: Int): Flow<Boolean> {
        val activeUser = currentUser.value ?: return flowOf(false)
        return repository.hasLiked(postId, activeUser.id)
    }

    fun getFollowersCountFlow(userId: String): Flow<Int> = repository.getFollowersCount(userId)
    fun getFollowingCountFlow(userId: String): Flow<Int> = repository.getFollowingCount(userId)
}
