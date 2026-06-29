package com.example.compose_news_app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity — the storage representation of an article.
 * Stays in the data layer; never crosses into Domain or UI.
 */
@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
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
