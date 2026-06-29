package com.example.compose_news_app.domain.usecase

import com.example.compose_news_app.domain.model.Article
import com.example.compose_news_app.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observe a single article by id. Returns null if not in cache.
 * Used by the detail screen.
 */
class GetArticleByIdUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    operator fun invoke(id: String): Flow<Article?> = repository.observeArticleById(id)
}
