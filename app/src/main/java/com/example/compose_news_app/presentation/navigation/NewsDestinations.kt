package com.example.compose_news_app.presentation.navigation

/**
 * Centralized route definitions for the app.
 * Kept as a plain object — type-safe nav with Kotlinx Serialization can be added later.
 */
object NewsDestinations {
    const val FEED = "feed"
    const val BOOKMARKS = "bookmarks"

    const val ARG_ARTICLE_ID = "articleId"
    const val DETAIL = "detail/{$ARG_ARTICLE_ID}"

    fun detail(articleId: String): String {
        val encoded = java.net.URLEncoder.encode(articleId, Charsets.UTF_8.name())
        return "detail/$encoded"
    }
}
