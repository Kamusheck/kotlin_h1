package com.example.kotlin_h1

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface GiphyApi {
    @GET("v1/gifs/trending")
    suspend fun getTrendingGifs(
        @Query("api_key") apiKey: String = "sbaWM9bUVtPGYQFb7mm5I9XAwfFJasRQ",
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): GiphyResponse

    companion object {
        private const val BASE_URL = "https://api.giphy.com/"

        fun create(): GiphyApi {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(GiphyApi::class.java)
        }
    }
}
