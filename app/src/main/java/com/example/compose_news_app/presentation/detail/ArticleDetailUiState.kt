package com.example.compose_news_app.presentation.detail

import com.example.compose_news_app.domain.model.Article

data class ArticleDetailUiState(
    val article: Article? = null,
    val isLoading: Boolean = true,
    val notFound: Boolean = false
)
