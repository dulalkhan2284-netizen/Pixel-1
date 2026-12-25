package com.example.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        User::class,
        Follow::class,
        Post::class,
        Like::class,
        Comment::class,
        Session::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PixEasyDatabase : RoomDatabase() {
    abstract fun pixEasyDao(): PixEasyDao
}
