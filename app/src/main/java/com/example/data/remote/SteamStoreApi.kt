package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class SteamFeaturedResponse(
    @Json(name = "featured_win") val featuredWin: List<SteamFeaturedItem> = emptyList(),
    @Json(name = "top_sellers") val topSellers: SteamFeaturedCategory? = null,
    @Json(name = "new_releases") val newReleases: SteamFeaturedCategory? = null,
)

@JsonClass(generateAdapter = true)
data class SteamFeaturedCategory(
    val items: List<SteamFeaturedItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class SteamFeaturedItem(
    val id: Int = 0,
    val name: String = "",
    @Json(name = "header_image") val headerImage: String? = null,
    @Json(name = "large_capsule_image") val largeCapsuleImage: String? = null,
    @Json(name = "final_price") val finalPrice: Int = 0,
    @Json(name = "discount_percent") val discountPercent: Int = 0,
    @Json(name = "controller_support") val controllerSupport: String? = null,
)

@JsonClass(generateAdapter = true)
data class SteamSearchResponse(
    val total: Int = 0,
    val items: List<SteamSearchItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class SteamSearchItem(
    val id: Int = 0,
    val name: String = "",
    @Json(name = "tiny_image") val tinyImage: String? = null,
    val price: SteamPriceOverview? = null,
    val metascore: String? = null,
)

@JsonClass(generateAdapter = true)
data class SteamPriceOverview(
    val final: Int = 0,
    val initial: Int = 0,
    val currency: String = "USD",
)

interface SteamStoreApi {
    @GET("featured/")
    suspend fun getFeatured(): SteamFeaturedResponse

    @GET("storesearch/")
    suspend fun searchStore(
        @Query("term") term: String,
        @Query("l") language: String = "english",
        @Query("cc") countryCode: String = "US",
    ): SteamSearchResponse
}
