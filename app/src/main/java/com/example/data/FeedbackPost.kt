package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feedback_posts")
data class FeedbackPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val university: String,
    val workspace: String,      // e.g., "Library", "CS Labs", "Cafeteria", "Financial Aid", "Registration Office"
    val critiqueType: String,   // e.g., "Facilities", "Course Quality", "Services", "Academics"
    val rating: Int,            // 1 to 5 stars representing status / quality
    val title: String,
    val content: String,        // The pain point or critique
    val suggestions: String,    // Constructive solution or improvement
    val authorBadge: String = "Anonymous Student",
    val upvotes: Int = 0,
    val downvotes: Int = 0,
    val isUpvotedByUser: Boolean = false,
    val isDownvotedByUser: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val isSolved: Boolean = false
)
