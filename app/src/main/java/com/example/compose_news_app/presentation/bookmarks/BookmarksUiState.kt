package com.example.compose_news_app.presentation.bookmarks

import com.example.compose_news_app.domain.model.Article

data class BookmarksUiState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean get() = !isLoading && articles.isEmpty()
}
