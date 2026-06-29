package com.example.compose_news_app.presentation.feed

import com.example.compose_news_app.domain.model.Article

/**
 * Immutable single source of truth for the Feed screen.
 * The ViewModel emits one of these via StateFlow on every change.
 */
data class FeedUiState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val selectedCategory: NewsCategory = NewsCategory.GENERAL,
    val selectedCountry: NewsCountry = NewsCountry.US,
    val searchQuery: String = "",
    val isSearchMode: Boolean = false
) {
    val isEmpty: Boolean get() = !isLoading && articles.isEmpty() && error == null
}

/** NewsAPI /top-headlines `category` parameter. */
enum class NewsCategory(val key: String, val displayName: String) {
    GENERAL("general", "General"),
    BUSINESS("business", "Business"),
    TECHNOLOGY("technology", "Tech"),
    SPORTS("sports", "Sports"),
    HEALTH("health", "Health"),
    SCIENCE("science", "Science"),
    ENTERTAINMENT("entertainment", "Entertainment")
}

/**
 * NewsAPI /top-headlines `country` parameter (ISO 3166-1 alpha-2).
 * Free Developer plan typically supports `us` reliably; others may 426 / 401.
 */
enum class NewsCountry(val key: String, val displayName: String) {
    US("us", "USA"),
    GB("gb", "UK"),
    IN("in", "India"),
    AU("au", "Australia"),
    CA("ca", "Canada")
}
