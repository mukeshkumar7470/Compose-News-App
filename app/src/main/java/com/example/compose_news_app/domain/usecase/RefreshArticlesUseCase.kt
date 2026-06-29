package com.example.compose_news_app.domain.usecase

import com.example.compose_news_app.domain.repository.NewsRepository
import javax.inject.Inject

/**
 * Pull fresh data from the network into the local cache.
 * Errors bubble up as Result.failure(e) so the ViewModel can render them.
 */
class RefreshArticlesUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(
        country: String = "us",
        category: String = "general"
    ): Result<Unit> = repository.refreshArticles(country, category)
}
