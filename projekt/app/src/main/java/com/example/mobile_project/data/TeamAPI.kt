package com.example.mobile_project.data

import retrofit2.http.GET
import retrofit2.http.Query

interface TeamAPI {

    @GET("api/teams")
    suspend fun getTeams(
        @Query("populate") populate: String = "tags"
    ): StrapiTeamResponse
}
