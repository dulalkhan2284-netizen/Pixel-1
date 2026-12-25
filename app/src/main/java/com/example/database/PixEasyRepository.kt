package com.example.database

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class PixEasyRepository(private val db: PixEasyDatabase) {
    private val dao = db.pixEasyDao()

    // --- Database Singleton Instance Factory ---
    companion object {
        @Volatile
        private var INSTANCE: PixEasyDatabase? = null

        fun getDatabase(context: Context): PixEasyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PixEasyDatabase::class.java,
                    "pixeasy_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    // --- Active Session ---
    val activeSession: Flow<Session?> = dao.getSession()

    suspend fun setLoggedInUser(userId: String) = withContext(Dispatchers.IO) {
        dao.insertSession(Session(activeUserId = userId))
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        dao.clearSession()
    }

    // --- User profile ---
    fun getUserById(userId: String): Flow<User?> = dao.getUserById(userId)
    suspend fun getUserByIdSync(userId: String): User? = dao.getUserByIdSync(userId)
    suspend fun getUserByEmailSync(email: String): User? = dao.getUserByEmailSync(email)
    suspend fun insertUser(user: User) = withContext(Dispatchers.IO) { dao.insertUser(user) }

    fun getSuggestedUsers(currentUserId: String): Flow<List<User>> = dao.getSuggestedUsers(currentUserId)

    // --- Follow System ---
    fun getFollowersCount(userId: String): Flow<Int> = dao.getFollowersCount(userId)
    fun getFollowingCount(userId: String): Flow<Int> = dao.getFollowingCount(userId)
    fun isFollowing(followerId: String, followedId: String): Flow<Boolean> = dao.isFollowing(followerId, followedId)

    suspend fun followUser(followerId: String, followedId: String) = withContext(Dispatchers.IO) {
        dao.insertFollow(Follow(followerId, followedId))
    }

    suspend fun unfollowUser(followerId: String, followedId: String) = withContext(Dispatchers.IO) {
        dao.deleteFollow(followerId, followedId)
    }

    // --- Post Feed ---
    fun getAllPosts(): Flow<List<Post>> = dao.getAllPosts()
    fun getFollowingFeed(userId: String): Flow<List<Post>> = dao.getFollowingFeed(userId)
    fun getPostsByAuthor(authorId: String): Flow<List<Post>> = dao.getPostsByAuthor(authorId)

    suspend fun createPost(
        authorId: String,
        authorUsername: String,
        authorAvatarUrl: String,
        imageUrl: String,
        caption: String
    ) = withContext(Dispatchers.IO) {
        val newPost = Post(
            authorId = authorId,
            authorUsername = authorUsername,
            authorAvatarUrl = authorAvatarUrl,
            imageUrl = imageUrl,
            caption = caption,
            timestamp = System.currentTimeMillis()
        )
        dao.insertPost(newPost)
    }

    // --- Likes ---
    fun hasLiked(postId: Int, userId: String): Flow<Boolean> = dao.hasLiked(postId, userId)

    suspend fun toggleLike(postId: Int, userId: String) = withContext(Dispatchers.IO) {
        val liked = dao.hasLiked(postId, userId).firstOrNull() ?: false
        if (liked) {
            dao.deleteLike(postId, userId)
        } else {
            dao.insertLike(Like(postId, userId))
        }
        dao.updatePostLikesCount(postId)
    }

    // --- Comments ---
    fun getCommentsForPost(postId: Int): Flow<List<Comment>> = dao.getCommentsForPost(postId)

    suspend fun addComment(
        postId: Int,
        userId: String,
        username: String,
        avatarUrl: String,
        text: String
    ) = withContext(Dispatchers.IO) {
        val newComment = Comment(
            postId = postId,
            userId = userId,
            userUsername = username,
            userAvatarUrl = avatarUrl,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        dao.insertComment(newComment)
        dao.updatePostCommentsCount(postId)
    }

    // --- Seed Data Setup ---
    suspend fun prepopulateIfEmpty() = withContext(Dispatchers.IO) {
        // Find if we already have seed users
        val hasUsers = dao.getUserByIdSync("neon_dreamer") != null
        if (!hasUsers) {
            // 1. Insert seed users
            val defaultUser = User(
                id = "dk925273",
                email = "dk925273@gmail.com",
                displayName = "DK",
                bio = "Share Your Moments • PixEasy pioneer 📸✨",
                avatarUrl = "avatar_gradient_green"
            )
            val u1 = User(
                id = "neon_dreamer",
                email = "neon@pixeasy.app",
                displayName = "Neon Dreamer",
                bio = "Chasing cyberpunk lights & vibrant dreams. Purple and pink mood 🌌🛸",
                avatarUrl = "avatar_gradient_pink"
            )
            val u2 = User(
                id = "cyber_vibe",
                email = "cyber@pixeasy.app",
                displayName = "Cyber Vibe",
                bio = "Tokyo alleys & glitch art 🏮 Let's paint the digital rain.",
                avatarUrl = "avatar_gradient_purple"
            )
            val u3 = User(
                id = "cosmic_lens",
                email = "cosmic@pixeasy.app",
                displayName = "Cosmic Lens",
                bio = "Astrophotography & space traveler. Capturing stardust 🪐🚀",
                avatarUrl = "avatar_gradient_blue"
            )

            dao.insertUser(defaultUser)
            dao.insertUser(u1)
            dao.insertUser(u2)
            dao.insertUser(u3)

            // 2. Set default active session
            dao.insertSession(Session(activeUserId = "dk925273"))

            // 3. Make dk925273 follow some people
            dao.insertFollow(Follow("dk925273", "neon_dreamer"))
            dao.insertFollow(Follow("dk925273", "cosmic_lens"))
            dao.insertFollow(Follow("neon_dreamer", "dk925273"))
            dao.insertFollow(Follow("cosmic_lens", "dk925273"))
            dao.insertFollow(Follow("cyber_vibe", "neon_dreamer"))

            // 4. Create premium posts with beautiful gradient descriptions
            // Each gradient name maps to a cool synthetic draw block in our Compose UI
            dao.insertPost(Post(
                id = 1,
                authorId = "neon_dreamer",
                authorUsername = "neon_dreamer",
                authorAvatarUrl = "avatar_gradient_pink",
                imageUrl = "mesh_pink_purple",
                caption = "Lost in Tokyo's glowing streetlights. Exploring the cyberpunk aesthetic in modern Japan. ✨🎭 #tokyo #cyberpunk #moody",
                timestamp = System.currentTimeMillis() - 3600000 * 2, // 2 hours ago
            ))

            dao.insertPost(Post(
                id = 2,
                authorId = "cosmic_lens",
                authorUsername = "cosmic_lens",
                authorAvatarUrl = "avatar_gradient_blue",
                imageUrl = "nebula_dark",
                caption = "Interstellar passage captured with custom star tracker and stacked for maximum light absorption! What lies beyond the void? 🌌💜 #universe",
                timestamp = System.currentTimeMillis() - 3600000 * 8, // 8 hours ago
            ))

            dao.insertPost(Post(
                id = 3,
                authorId = "cyber_vibe",
                authorUsername = "cyber_vibe",
                authorAvatarUrl = "avatar_gradient_purple",
                imageUrl = "grid_synthwave",
                caption = "Cyber-grid sunset over synthetic mountains. Retrofuturism is back and glowing brighter than ever. 🕶️⚡ #synthwave #outrun",
                timestamp = System.currentTimeMillis() - 3600000 * 24, // 1 day ago
            ))

            dao.insertPost(Post(
                id = 4,
                authorId = "dk925273",
                authorUsername = "dk925273",
                authorAvatarUrl = "avatar_gradient_green",
                imageUrl = "green_aurora",
                caption = "First post from DK! PixEasy's dark premium neon theme is absolutely stunning. Share Your Moments! 📸✨ #pixeasy #darktheme",
                timestamp = System.currentTimeMillis() - 3600000 * 12, // 12 hours ago
            ))

            // 5. Setup likes
            dao.insertLike(Like(1, "cosmic_lens"))
            dao.insertLike(Like(1, "cyber_vibe"))
            dao.insertLike(Like(1, "dk925273"))
            dao.insertLike(Like(2, "neon_dreamer"))
            dao.insertLike(Like(2, "dk925273"))
            dao.insertLike(Like(3, "neon_dreamer"))

            dao.updatePostLikesCount(1)
            dao.updatePostLikesCount(2)
            dao.updatePostLikesCount(3)
            dao.updatePostLikesCount(4)

            // 6. Setup comments
            dao.insertComment(Comment(
                postId = 1,
                userId = "cyber_vibe",
                userUsername = "cyber_vibe",
                userAvatarUrl = "avatar_gradient_purple",
                text = "The contrast here is absolutely incredible! Perfect depth.",
                timestamp = System.currentTimeMillis() - (3600000L * 15 / 10)
            ))
            dao.insertComment(Comment(
                postId = 1,
                userId = "dk925273",
                userUsername = "dk925273",
                userAvatarUrl = "avatar_gradient_green",
                text = "Love the soft neon purples you captured! 💜🌌",
                timestamp = System.currentTimeMillis() - 3600000L
            ))
            dao.insertComment(Comment(
                postId = 2,
                userId = "neon_dreamer",
                userUsername = "neon_dreamer",
                userAvatarUrl = "avatar_gradient_pink",
                text = "Astounding! How long was the total integration exposure?",
                timestamp = System.currentTimeMillis() - (3600000L * 70 / 10)
            ))
            dao.insertComment(Comment(
                postId = 2,
                userId = "cosmic_lens",
                userUsername = "cosmic_lens",
                userAvatarUrl = "avatar_gradient_blue",
                text = "Around 2.5 hours total, split into 3-minute sub-exposures!",
                timestamp = System.currentTimeMillis() - (3600000L * 65 / 10)
            ))

            dao.updatePostCommentsCount(1)
            dao.updatePostCommentsCount(2)
        }
    }
}
