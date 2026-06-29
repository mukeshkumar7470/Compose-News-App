package com.example.compose_news_app.data.mapper

import com.example.compose_news_app.data.local.ArticleEntity
import com.example.compose_news_app.data.remote.dto.ArticleDto
import com.example.compose_news_app.domain.model.Article
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Mappers stay in the data layer — they translate between DTO, Entity, and Domain.
 * The UI never sees DTOs or Entities; only the domain Article.
 */

fun ArticleDto.toEntity(): ArticleEntity? {
    val safeUrl = url ?: return null
    val safeTitle = title ?: return null
    return ArticleEntity(
        id = safeUrl,
        title = safeTitle,
        description = description.orEmpty(),
        content = content.orEmpty(),
        url = safeUrl,
        imageUrl = urlToImage,
        source = source?.name.orEmpty(),
        author = author,
        publishedAt = publishedAt.toEpochMillis(),
        isBookmarked = false
    )
}

fun ArticleEntity.toDomain(): Article = Article(
    id = id,
    title = title,
    description = description,
    content = content,
    url = url,
    imageUrl = imageUrl,
    source = source,
    author = author,
    publishedAt = publishedAt,
    isBookmarked = isBookmarked
)

private val IsoFormat by lazy {
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
}

private fun String?.toEpochMillis(): Long {
    if (this.isNullOrBlank()) return 0L
    return runCatching { IsoFormat.parse(this)?.time ?: 0L }.getOrDefault(0L)
}
