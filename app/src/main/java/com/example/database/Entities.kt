package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String, // username as prime identifier
    val email: String,
    val displayName: String,
    val bio: String,
    val avatarUrl: String, // SVG path, gradient name, or local asset name
    val followersCount: Int = 0,
    val followingCount: Int = 0
)

@Entity(tableName = "follows", primaryKeys = ["followerId", "followedId"])
data class Follow(
    val followerId: String,
    val followedId: String
)

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorId: String,
    val authorUsername: String,
    val authorAvatarUrl: String,
    val imageUrl: String, // Image source (placeholder name or uri)
    val caption: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0
)

@Entity(tableName = "likes", primaryKeys = ["postId", "userId"])
data class Like(
    val postId: Int,
    val userId: String
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val userId: String,
    val userUsername: String,
    val userAvatarUrl: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "session")
data class Session(
    @PrimaryKey val id: String = "active_session",
    val activeUserId: String?
)
