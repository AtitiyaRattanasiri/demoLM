package com.example.lmtask.coinapp.repo

import com.example.lmtask.coinapp.model.Coin
import com.example.lmtask.coinapp.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CoinRepository {
    private val api = RetrofitClient.api

    suspend fun fetchCoins(limit: Int = 20, offset: Int = 0): Result<List<Coin>> {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.getCoins(limit, offset)
                val coins = res.data?.coins ?: emptyList()
                Result.success(coins)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun searchCoins(keyword: String): Result<List<Coin>> {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.searchCoins(keyword)
                val coins = res.data?.coins ?: emptyList()
                Result.success(coins)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getCoinDetail(uuid: String): Result<Coin> {
        return withContext(Dispatchers.IO) {
            try {
                val res = api.getCoinDetail(uuid)
                val coin = res.data?.coin
                if (coin != null) Result.success(coin) else Result.failure(Exception("No coin detail"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
