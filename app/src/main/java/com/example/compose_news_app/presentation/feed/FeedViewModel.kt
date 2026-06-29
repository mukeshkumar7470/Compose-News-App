package com.example.compose_news_app.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.compose_news_app.domain.usecase.GetArticlesUseCase
import com.example.compose_news_app.domain.usecase.RefreshArticlesUseCase
import com.example.compose_news_app.domain.usecase.SearchArticlesUseCase
import com.example.compose_news_app.domain.usecase.ToggleBookmarkUseCase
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
 * ViewModel for the news feed.
 *
 *  - Observes the cached articles (offline-first).
 *  - Triggers a network refresh on init and on user pull-to-refresh.
 *  - Supports category + country filtering and free-text search.
 *  - Exposes a single immutable [FeedUiState] via StateFlow.
 *
 * The ViewModel never touches Retrofit, Room, or Android Context.
 * It only knows about Use Cases (Domain).
 */
@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getArticles: GetArticlesUseCase,
    private val refreshArticles: RefreshArticlesUseCase,
    private val searchArticles: SearchArticlesUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState(isLoading = true))
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        observeArticles()
        refresh(initialLoad = true)
    }

    private fun observeArticles() {
        getArticles()
            .onEach { list ->
                _uiState.update {
                    it.copy(
                        articles = list,
                        isLoading = if (list.isNotEmpty()) false else it.isLoading
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun refresh(initialLoad: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                if (initialLoad && it.articles.isEmpty())
                    it.copy(isLoading = true, error = null)
                else
                    it.copy(isRefreshing = true, error = null)
            }
            val state = _uiState.value
            val result = if (state.isSearchMode && state.searchQuery.isNotBlank()) {
                searchArticles(state.searchQuery)
            } else {
                refreshArticles(
                    country = state.selectedCountry.key,
                    category = state.selectedCategory.key
                )
            }
            result
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isRefreshing = false) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = e.message ?: "Something went wrong"
                        )
                    }
                }
        }
    }

    fun onCategorySelected(category: NewsCategory) {
        if (category == _uiState.value.selectedCategory) return
        _uiState.update {
            it.copy(
                selectedCategory = category,
                isSearchMode = false,
                searchQuery = ""
            )
        }
        refresh()
    }

    fun onCountrySelected(country: NewsCountry) {
        if (country == _uiState.value.selectedCountry) return
        _uiState.update { it.copy(selectedCountry = country) }
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onSearchSubmit() {
        val query = _uiState.value.searchQuery.trim()
        if (query.isEmpty()) return
        _uiState.update { it.copy(isSearchMode = true) }
        refresh()
    }

    fun onClearSearch() {
        _uiState.update {
            it.copy(isSearchMode = false, searchQuery = "")
        }
        refresh()
    }

    fun onBookmarkClick(articleId: String) {
        viewModelScope.launch { toggleBookmark(articleId) }
    }

    fun onErrorShown() {
        _uiState.update { it.copy(error = null) }
    }
}
