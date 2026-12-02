package com.xiaoyu.s35484632.medtrack.data.remote.model

data class DrugResponse(
    val results: List<DrugResult>?
)

data class DrugResult(
    val purpose: List<String>?,
    val warnings: List<String>?,
    val dosage_and_administration: List<String>?
)