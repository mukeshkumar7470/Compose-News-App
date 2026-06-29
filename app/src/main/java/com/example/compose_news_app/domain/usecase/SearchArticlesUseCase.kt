package com.example.compose_news_app.domain.usecase

import com.example.compose_news_app.domain.repository.NewsRepository
import javax.inject.Inject

/**
 * Free-text search via NewsAPI /everything endpoint.
 * Writes results to the same cache that the feed observes.
 */
class SearchArticlesUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(query: String): Result<Unit> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty())
            Result.failure(IllegalArgumentException("Query cannot be empty"))
        else
            repository.searchArticles(trimmed)
    }
}
