package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feedback_comments")
data class FeedbackComment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val content: String,
    val authorBadge: String = "Anonymous Student",
    val timestamp: Long = System.currentTimeMillis()
)
