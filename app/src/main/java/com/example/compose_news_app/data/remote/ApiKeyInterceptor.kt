package com.example.compose_news_app.data.remote

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Adds the NewsAPI key as an `X-Api-Key` header on every request.
 *
 * Using a header (instead of the `?apiKey=` query parameter) keeps the key
 * out of URLs in OkHttp logs, server access logs, and crash traces.
 *
 * Inject via @Named("newsApiKey") so the key isn't accidentally reused
 * by some other String dependency.
 */
@Singleton
class ApiKeyInterceptor @Inject constructor(
    @Named("newsApiKey") private val apiKey: String
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (apiKey.isBlank() || apiKey == "YOUR_NEWS_API_KEY_HERE") {
            throw IllegalStateException(
                "Missing NewsAPI key. Set NEWS_API_KEY=xxx in local.properties " +
                    "(get one at https://newsapi.org/register) and rebuild."
            )
        }
        val original = chain.request()
        val authorized = original.newBuilder()
            .addHeader("X-Api-Key", apiKey)
            .addHeader("User-Agent", "ComposeNewsApp/1.0")
            .build()
        return chain.proceed(authorized)
    }
}
