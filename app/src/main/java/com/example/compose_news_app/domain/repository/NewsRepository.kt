package com.example.compose_news_app.domain.repository

import com.example.compose_news_app.domain.model.Article
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface lives in Domain.
 * The implementation lives in Data — bound via Hilt's @Binds.
 *
 * Domain depends only on this abstraction. It has no idea
 * whether the data comes from Retrofit, Room, or a mock.
 */
interface NewsRepository {

    /** Continuously emits the cached list of articles from the local DB. */
    fun observeArticles(): Flow<List<Article>>

    /** Continuously emits the bookmarked articles only. */
    fun observeBookmarks(): Flow<List<Article>>

    /** Single article by id (Flow so UI auto-updates when bookmark toggles). */
    fun observeArticleById(id: String): Flow<Article?>

    /**
     * Refresh top headlines from the network.
     *
     * @param country ISO 3166-1 country code (e.g. "us", "in", "gb").
     * @param category one of: business, entertainment, general, health, science, sports, technology.
     */
    suspend fun refreshArticles(
        country: String = "us",
        category: String = "general"
    ): Result<Unit>

    /** Free-text search across all news (NewsAPI /everything endpoint). */
    suspend fun searchArticles(query: String): Result<Unit>

    /** Toggle bookmark state of an article. */
    suspend fun toggleBookmark(id: String)
}
