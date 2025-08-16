package com.example.weatherbasic.data.source.remote

import okhttp3.Interceptor
import okhttp3.Response

class ApiKeyInterceptor(private val apiKey: String): Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val originalUrl = original.url
        val url = originalUrl.newBuilder()
            .addQueryParameter("apikey", apiKey)
            .build()
        val req = original.newBuilder().url(url).build()
        return chain.proceed(req)
    }
}