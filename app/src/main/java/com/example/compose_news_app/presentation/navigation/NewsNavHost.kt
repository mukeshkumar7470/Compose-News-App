package com.example.compose_news_app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.compose_news_app.presentation.bookmarks.BookmarksScreen
import com.example.compose_news_app.presentation.detail.ArticleDetailScreen
import com.example.compose_news_app.presentation.feed.FeedScreen

@Composable
fun NewsNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NewsDestinations.FEED,
        modifier = modifier
    ) {
        composable(NewsDestinations.FEED) {
            FeedScreen(
                onArticleClick = { id ->
                    navController.navigate(NewsDestinations.detail(id))
                }
            )
        }

        composable(NewsDestinations.BOOKMARKS) {
            BookmarksScreen(
                onArticleClick = { id ->
                    navController.navigate(NewsDestinations.detail(id))
                }
            )
        }

        composable(
            route = NewsDestinations.DETAIL,
            arguments = listOf(
                navArgument(NewsDestinations.ARG_ARTICLE_ID) { type = NavType.StringType }
            )
        ) {
            ArticleDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
