package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val category: String, // e.g. "자유", "Q&A", "공지", "정보"
    val writer: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val views: Int = 0,
    val commentsCount: Int = 0
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val writer: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
