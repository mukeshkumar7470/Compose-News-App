package com.example.compose_news_app.domain.usecase

import com.example.compose_news_app.domain.model.Article
import com.example.compose_news_app.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observe only bookmarked articles.
 * Used by the Bookmarks tab.
 */
class GetBookmarksUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    operator fun invoke(): Flow<List<Article>> = repository.observeBookmarks()
}
