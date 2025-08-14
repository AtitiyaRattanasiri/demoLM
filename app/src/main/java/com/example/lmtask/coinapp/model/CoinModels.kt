package com.example.lmtask.coinapp.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CoinsResponse(
    @Json(name = "status") val status: String? = null,
    @Json(name = "data") val data: CoinsData? = null
)

@JsonClass(generateAdapter = true)
data class CoinsData(
    @Json(name = "coins") val coins: List<Coin>? = null
)

@JsonClass(generateAdapter = true)
data class CoinDetailResponse(
    @Json(name = "status") val status: String? = null,
    @Json(name = "data") val data: CoinDetailData? = null
)

@JsonClass(generateAdapter = true)
data class CoinDetailData(
    @Json(name = "coin") val coin: Coin? = null
)

@JsonClass(generateAdapter = true)
data class Coin(
    @Json(name = "uuid") val uuid: String? = null,
    @Json(name = "symbol") val symbol: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "iconUrl") val iconUrl: String? = null,
    @Json(name = "price") val price: String? = null,
    @Json(name = "marketCap") val marketCap: String? = null,
    @Json(name = "rank") val rank: Int? = null,
    @Json(name = "websiteUrl") val websiteUrl: String? = null,
    @Json(name = "description") val description: String? = null,
    val isInvitePlaceholder: Boolean = false
) {

    companion object {
        fun invitePlaceholder(): Coin {
            return Coin(
                uuid = "invite",
                name = "INVITE_CARD",
                symbol = "",
                rank = null,
                iconUrl = null,
                description = null,
                websiteUrl = null,
                price = null,
                marketCap = null,
                isInvitePlaceholder = true
            )
        }
    }
}