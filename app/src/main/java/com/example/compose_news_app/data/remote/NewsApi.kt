package com.example.compose_news_app.data.remote

import com.example.compose_news_app.data.remote.dto.NewsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for NewsAPI.org (https://newsapi.org/docs).
 *
 * Auth: the API key is added by [ApiKeyInterceptor] as an `X-Api-Key` header.
 * No need to repeat it on every endpoint.
 *
 * Free Developer plan notes:
 *  - 100 requests / 24 hours
 *  - Articles up to 24 hours old via /everything
 *  - Localhost / development only (no production HTTPS)
 */
interface NewsApi {

    /**
     * Top headlines for a country / category / source / query.
     * Docs: https://newsapi.org/docs/endpoints/top-headlines
     */
    @GET("top-headlines")
    suspend fun getTopHeadlines(
        @Query("country") country: String? = null,
        @Query("category") category: String? = null,
        @Query("sources") sources: String? = null,
        @Query("q") query: String? = null,
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): NewsResponseDto

    /**
     * Search every article published in the last 24 hours (free tier).
     * Docs: https://newsapi.org/docs/endpoints/everything
     */
    @GET("everything")
    suspend fun searchEverything(
        @Query("q") query: String,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("language") language: String = "en",
        @Query("pageSize") pageSize: Int = 50,
        @Query("page") page: Int = 1
    ): NewsResponseDto
}
