package com.xiaoyu.s35484632.medtrack.data.remote.api



import com.xiaoyu.s35484632.medtrack.data.remote.model.DrugResponse
import retrofit2.http.GET
import retrofit2.http.Query


interface OpenFdaApiService {

    @GET("drug/label.json")
    suspend fun searchDrugByName(
        @Query("search") searchQuery: String,
        @Query("limit") limit: Int = 1
    ): DrugResponse
}