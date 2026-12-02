package com.xiaoyu.s35484632.medtrack.data.remote



import com.xiaoyu.s35484632.medtrack.data.remote.api.OpenFdaApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitInstance {

    private const val BASE_URL = "https://api.fda.gov/"

    val openFdaApi: OpenFdaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFdaApiService::class.java)
    }
}