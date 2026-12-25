package com.example.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PixEasyDao {

    // --- User Queries ---
    @Query("SELECT * FROM users WHERE id = :id")
    fun getUserById(id: String): Flow<User?>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserByIdSync(id: String): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmailSync(email: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM users WHERE id != :currentUserId LIMIT 10")
    fun getSuggestedUsers(currentUserId: String): Flow<List<User>>

    // --- Follow Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollow(follow: Follow)

    @Query("DELETE FROM follows WHERE followerId = :followerId AND followedId = :followedId")
    suspend fun deleteFollow(followerId: String, followedId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM follows WHERE followerId = :followerId AND followedId = :followedId)")
    fun isFollowing(followerId: String, followedId: String): Flow<Boolean>

    @Query("SELECT COUNT(*) FROM follows WHERE followedId = :userId")
    fun getFollowersCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM follows WHERE followerId = :userId")
    fun getFollowingCount(userId: String): Flow<Int>

    // --- Post Queries ---
    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<Post>>

    // Feed with primarily followed users (or current user's posts)
    @Query("""
        SELECT * FROM posts 
        WHERE authorId IN (SELECT followedId FROM follows WHERE followerId = :userId) 
           OR authorId = :userId 
        ORDER BY timestamp DESC
    """)
    fun getFollowingFeed(userId: String): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE authorId = :authorId ORDER BY timestamp DESC")
    fun getPostsByAuthor(authorId: String): Flow<List<Post>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: Post)

    @Query("UPDATE posts SET likesCount = (SELECT COUNT(*) FROM likes WHERE postId = :postId) WHERE id = :postId")
    suspend fun updatePostLikesCount(postId: Int)

    @Query("UPDATE posts SET commentsCount = (SELECT COUNT(*) FROM comments WHERE postId = :postId) WHERE id = :postId")
    suspend fun updatePostCommentsCount(postId: Int)

    // --- Like Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(like: Like)

    @Query("DELETE FROM likes WHERE postId = :postId AND userId = :userId")
    suspend fun deleteLike(postId: Int, userId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM likes WHERE postId = :postId AND userId = :userId)")
    fun hasLiked(postId: Int, userId: String): Flow<Boolean>

    // --- Comment Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPost(postId: Int): Flow<List<Comment>>

    // --- Session Queries ---
    @Query("SELECT * FROM session WHERE id = 'active_session'")
    fun getSession(): Flow<Session?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: Session)

    @Query("DELETE FROM session WHERE id = 'active_session'")
    suspend fun clearSession()
}
