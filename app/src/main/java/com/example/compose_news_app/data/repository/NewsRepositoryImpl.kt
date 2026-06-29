package com.example.compose_news_app.data.repository

import com.example.compose_news_app.data.local.ArticleDao
import com.example.compose_news_app.data.mapper.toDomain
import com.example.compose_news_app.data.mapper.toEntity
import com.example.compose_news_app.data.remote.NewsApi
import com.example.compose_news_app.data.remote.dto.NewsResponseDto
import com.example.compose_news_app.domain.model.Article
import com.example.compose_news_app.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of NewsRepository, backed by NewsAPI.org + Room.
 *
 * Strategy:
 *  - Room is the SINGLE SOURCE OF TRUTH for the UI (UI observes the DB).
 *  - The network is used only to refresh the cache.
 *  - Bookmark state is preserved across refreshes by the DAO's refresh() transaction.
 *
 * The interface lives in :domain, the impl here in :data.
 * Hilt binds them together (RepositoryModule).
 */
@Singleton
class NewsRepositoryImpl @Inject constructor(
    private val api: NewsApi,
    private val dao: ArticleDao
) : NewsRepository {

    override fun observeArticles(): Flow<List<Article>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeBookmarks(): Flow<List<Article>> =
        dao.observeBookmarks().map { list -> list.map { it.toDomain() } }

    override fun observeArticleById(id: String): Flow<Article?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun refreshArticles(
        country: String,
        category: String
    ): Result<Unit> = runCatching {
        val response = api.getTopHeadlines(country = country, category = category)
        ensureOk(response)
        val entities = response.articles.mapNotNull { it.toEntity() }
        dao.refresh(entities)
    }

    override suspend fun searchArticles(query: String): Result<Unit> = runCatching {
        val response = api.searchEverything(query = query)
        ensureOk(response)
        val entities = response.articles.mapNotNull { it.toEntity() }
        dao.refresh(entities)
    }

    private fun ensureOk(response: NewsResponseDto) {
        if (response.status != "ok") {
            val detail = listOfNotNull(response.code, response.message).joinToString(" - ")
            error(
                if (detail.isNotBlank()) "NewsAPI error: $detail"
                else "NewsAPI returned status='${response.status}'"
            )
        }
    }

    override suspend fun toggleBookmark(id: String) {
        val current = dao.getById(id) ?: return
        dao.setBookmark(id, !current.isBookmarked)
    }
}
