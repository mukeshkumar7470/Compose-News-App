package com.example.compose_news_app.domain.model

/**
 * Pure domain entity. No Android, no Retrofit, no Room.
 * This is what flows through Use Cases and is consumed by the UI.
 */
data class Article(
    val id: String,
    val title: String,
    val description: String,
    val content: String,
    val url: String,
    val imageUrl: String?,
    val source: String,
    val author: String?,
    val publishedAt: Long,
    val isBookmarked: Boolean
)
