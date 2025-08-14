package com.example.lmtask.coinapp.network

import com.example.lmtask.coinapp.model.CoinsResponse
import com.example.lmtask.coinapp.model.CoinDetailResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("v2/coins")
    suspend fun getCoins(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): CoinsResponse

    @GET("v2/coins")
    suspend fun searchCoins(
        @Query("search") keyword: String,
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0
    ): CoinsResponse

    @GET("v2/coin/{uuid}")
    suspend fun getCoinDetail(@Path("uuid") uuid: String): CoinDetailResponse
}
