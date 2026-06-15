package com.example.data

import kotlinx.coroutines.flow.Flow

class FeedbackRepository(private val feedbackDao: FeedbackDao) {

    fun getPostsByUniversity(university: String): Flow<List<FeedbackPost>> =
        feedbackDao.getPostsByUniversity(university)

    fun getAllPosts(): Flow<List<FeedbackPost>> =
        feedbackDao.getAllPosts()

    fun getCommentsForPost(postId: Int): Flow<List<FeedbackComment>> =
        feedbackDao.getCommentsForPost(postId)

    suspend fun insertPost(post: FeedbackPost): Long =
        feedbackDao.insertPost(post)

    suspend fun insertComment(comment: FeedbackComment): Long =
        feedbackDao.insertComment(comment)

    suspend fun updatePost(post: FeedbackPost) =
        feedbackDao.updatePost(post)

    suspend fun deletePost(postId: Int) =
        feedbackDao.deletePost(postId)

    suspend fun getPostById(postId: Int): FeedbackPost? =
        feedbackDao.getPostById(postId)

    suspend fun deleteAllPosts() {
        feedbackDao.deleteAllPosts()
    }

    suspend fun deleteAllComments() {
        feedbackDao.deleteAllComments()
    }

    // Help function to seed initial data if empty
    suspend fun seedInitialDataIfEmpty() {
        // Since Flow returns items, we can read the DAO directly in room suspend transaction or a quick check
        // Let's check via a query or directly check the main posts
    }
}
