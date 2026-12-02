package com.xiaoyu.s35484632.medtrack.data.local.model



data class ClinicianInsightsState(

    val insights: List<String> = emptyList(),

    val isLoading: Boolean = false,

    val errorMessage: String = ""

)