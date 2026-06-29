package com.example.compose_news_app.domain.usecase

import com.example.compose_news_app.domain.repository.NewsRepository
import javax.inject.Inject

/**
 * Toggle the bookmark flag of an article.
 * Use Cases keep ViewModel intent-revealing: `toggleBookmark(id)` instead of `repo.toggleBookmark(id)`.
 */
class ToggleBookmarkUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(id: String) = repository.toggleBookmark(id)
}
