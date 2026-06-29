package com.example.compose_news_app.presentation.feed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.compose_news_app.presentation.components.ArticleCard
import com.example.compose_news_app.presentation.components.EmptyView
import com.example.compose_news_app.presentation.components.ErrorView
import com.example.compose_news_app.presentation.components.LoadingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    onArticleClick: (String) -> Unit,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.onErrorShown()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Compose News",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        FeedContent(
            state = state,
            innerPadding = innerPadding,
            onCategorySelected = viewModel::onCategorySelected,
            onCountrySelected = viewModel::onCountrySelected,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onSearchSubmit = viewModel::onSearchSubmit,
            onClearSearch = viewModel::onClearSearch,
            onArticleClick = onArticleClick,
            onBookmarkClick = viewModel::onBookmarkClick,
            onRetry = { viewModel.refresh(initialLoad = true) }
        )
    }
}

@Composable
private fun FeedContent(
    state: FeedUiState,
    innerPadding: PaddingValues,
    onCategorySelected: (NewsCategory) -> Unit,
    onCountrySelected: (NewsCountry) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onClearSearch: () -> Unit,
    onArticleClick: (String) -> Unit,
    onBookmarkClick: (String) -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        // Always-visible header so the user can keep changing
        // country/category/search even when the current selection has no data.
        SearchBar(
            query = state.searchQuery,
            isSearchMode = state.isSearchMode,
            onQueryChange = onSearchQueryChange,
            onSubmit = onSearchSubmit,
            onClear = onClearSearch
        )

        if (!state.isSearchMode) {
            CountryChips(
                selected = state.selectedCountry,
                onCountrySelected = onCountrySelected
            )
            CategoryChips(
                selected = state.selectedCategory,
                onCategorySelected = onCategorySelected
            )
        }

        if (state.isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }

        // Swappable body — Loading / Error / Empty / List
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when {
                state.isLoading && state.articles.isEmpty() -> LoadingView()

                state.articles.isEmpty() && state.error != null -> ErrorView(
                    message = state.error,
                    onRetry = onRetry
                )

                state.isEmpty -> EmptyView(
                    message = if (state.isSearchMode)
                        "No results for \"${state.searchQuery}\""
                    else
                        "No articles for ${state.selectedCountry.displayName} · " +
                            state.selectedCategory.displayName
                )

                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(items = state.articles, key = { it.id }) { article ->
                        ArticleCard(
                            article = article,
                            onClick = { onArticleClick(article.id) },
                            onBookmarkClick = { onBookmarkClick(article.id) }
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    isSearchMode: Boolean,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (isSearchMode || query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                }
            }
        },
        placeholder = { Text("Search news…") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = { onSubmit() }
        ),
        shape = MaterialTheme.shapes.large
    )
}

@Composable
private fun CountryChips(
    selected: NewsCountry,
    onCountrySelected: (NewsCountry) -> Unit
) {
    Row(modifier = Modifier.padding(start = 8.dp, top = 4.dp, end = 8.dp)) {
        LazyRow {
            items(NewsCountry.entries.toList()) { country ->
                AssistChip(
                    onClick = { onCountrySelected(country) },
                    label = { Text(country.displayName) },
                    colors = if (country == selected)
                        AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            labelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    else AssistChipDefaults.assistChipColors(),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoryChips(
    selected: NewsCategory,
    onCategorySelected: (NewsCategory) -> Unit
) {
    LazyRow(modifier = Modifier.padding(vertical = 4.dp)) {
        items(NewsCategory.entries.toList()) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onCategorySelected(category) },
                label = { Text(category.displayName) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

