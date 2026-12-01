package com.example.mobile_project.data

import retrofit2.http.GET

interface EventAPI {

    @GET("api/events")
    suspend fun getEvents(): StrapiEventResponse
}