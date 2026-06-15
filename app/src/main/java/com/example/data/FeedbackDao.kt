package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedbackDao {
    @Query("SELECT * FROM feedback_posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<FeedbackPost>>

    @Query("SELECT * FROM feedback_posts WHERE university = :university ORDER BY timestamp DESC")
    fun getPostsByUniversity(university: String): Flow<List<FeedbackPost>>

    @Query("SELECT * FROM feedback_comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPost(postId: Int): Flow<List<FeedbackComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: FeedbackPost): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: FeedbackComment): Long

    @Update
    suspend fun updatePost(post: FeedbackPost)

    @Query("SELECT * FROM feedback_posts WHERE id = :postId")
    suspend fun getPostById(postId: Int): FeedbackPost?

    @Query("DELETE FROM feedback_posts WHERE id = :postId")
    suspend fun deletePost(postId: Int)

    @Query("DELETE FROM feedback_posts")
    suspend fun deleteAllPosts()

    @Query("DELETE FROM feedback_comments")
    suspend fun deleteAllComments()
}
