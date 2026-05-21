package com.mountotech.babynames.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BabyNamesApi {
    @GET("names")
    suspend fun getNames(
        @Query("letter") letter: String?,
        @Query("origin") origin: String?,
        @Query("gender") gender: String?
    ): BabyNamesResponse

    @GET("name/{name}")
    suspend fun getNameDetail(
        @Path("name") name: String
    ): BabyNameDetail
}

data class BabyNamesResponse(
    val count: Int,
    val results: List<BabyNameSummary>?,
    val source: String?
)

data class BabyNameSummary(
    val name: String,
    val gender: String,
    val origin: String
)

data class BabyNameDetail(
    val name: String,
    val meaning: String,
    val origin: String,
    val gender: String,
    val numerology: Int? = null,
    val source: String? = null
)
