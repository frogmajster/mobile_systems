package com.example.mobile_project.data

import com.google.gson.annotations.SerializedName

data class StrapiTeamResponse(
    val data: List<StrapiTeam> = emptyList()
)

data class StrapiTeam(
    val id: Int,
    val documentId: String?,
    @SerializedName("Name")
    val name: String?,
    @SerializedName("Description")
    val description: String?,
    @SerializedName("cur_members")
    val membersCount: Int?,
    @SerializedName("max_members")
    val maxMembers: Int?,
    val tags: List<StrapiTag>? = emptyList()
)

data class StrapiTag(
    val id: Int,
    val documentId: String?,
    @SerializedName("Name")
    val name: String?,
    val slug: String?
)