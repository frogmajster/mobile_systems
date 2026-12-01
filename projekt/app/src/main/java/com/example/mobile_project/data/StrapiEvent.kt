package com.example.mobile_project.data

import com.google.gson.annotations.SerializedName

data class StrapiEventResponse(
    val data: List<StrapiEvent> = emptyList()
)

data class StrapiEvent(
    val id: Int,

    val documentId: String,

    @SerializedName("name")
    val title: String,

    @SerializedName("place")
    val location: String,

    @SerializedName("start_date")
    val startDateTime: String,

    @SerializedName("end_date")
    val endDateTime: String
)