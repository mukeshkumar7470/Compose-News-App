package com.example.compose_news_app.domain.usecase

import com.example.compose_news_app.domain.model.Article
import com.example.compose_news_app.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observe the cached article feed.
 * One job: hand back a stream of articles.
 */
class GetArticlesUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    operator fun invoke(): Flow<List<Article>> = repository.observeArticles()
}
