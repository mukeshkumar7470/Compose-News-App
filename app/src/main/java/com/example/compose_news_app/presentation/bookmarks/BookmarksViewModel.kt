package com.example.compose_news_app.presentation.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.compose_news_app.domain.usecase.GetBookmarksUseCase
import com.example.compose_news_app.domain.usecase.ToggleBookmarkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    getBookmarks: GetBookmarksUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase
) : ViewModel() {

    val uiState: StateFlow<BookmarksUiState> = getBookmarks()
        .map { BookmarksUiState(articles = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BookmarksUiState(isLoading = true)
        )

    fun onBookmarkClick(articleId: String) {
        viewModelScope.launch { toggleBookmark(articleId) }
    }
}
