package com.example.compose_news_app.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.compose_news_app.domain.usecase.GetArticleByIdUseCase
import com.example.compose_news_app.domain.usecase.ToggleBookmarkUseCase
import com.example.compose_news_app.presentation.navigation.NewsDestinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel that loads a single article by id from the cache (via UseCase).
 * `id` is provided by the navigation argument and read from SavedStateHandle.
 */
@HiltViewModel
class ArticleDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getArticleById: GetArticleByIdUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase
) : ViewModel() {

    private val articleId: String =
        checkNotNull(savedStateHandle[NewsDestinations.ARG_ARTICLE_ID])

    private val _uiState = MutableStateFlow(ArticleDetailUiState())
    val uiState: StateFlow<ArticleDetailUiState> = _uiState.asStateFlow()

    init {
        getArticleById(articleId)
            .onEach { article ->
                _uiState.update {
                    it.copy(
                        article = article,
                        isLoading = false,
                        notFound = article == null
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onBookmarkClick() {
        viewModelScope.launch { toggleBookmark(articleId) }
    }
}
