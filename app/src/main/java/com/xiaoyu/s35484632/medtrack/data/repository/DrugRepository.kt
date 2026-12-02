package com.xiaoyu.s35484632.medtrack.data.repository


import com.xiaoyu.s35484632.medtrack.data.remote.RetrofitInstance
import com.xiaoyu.s35484632.medtrack.data.remote.model.DrugResponse

class DrugRepository {

    suspend fun searchDrug(drugName: String): DrugResponse {

        val query = """openfda.brand_name:"$drugName""""

        return RetrofitInstance.openFdaApi.searchDrugByName(query)
    }
}