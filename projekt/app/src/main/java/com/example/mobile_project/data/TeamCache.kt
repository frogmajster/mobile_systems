
package com.example.mobile_project.data

import android.content.Context
import com.example.mobile_project.Team
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object TeamCache {

    private const val PREFS_NAME = "team_cache"
    private const val KEY_TEAMS = "saved_teams"

    private val gson = Gson()

    // Save teams together with their tags
    fun saveTeams(context: Context, teams: List<Team>) {
        val json = gson.toJson(teams)

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_TEAMS, json).apply()
    }

    // Load previously saved teams and tags
    fun getTeams(context: Context): List<Team> {
        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val json = preferences.getString(KEY_TEAMS, null)
            ?: return emptyList()

        return try { val type = object : TypeToken<List<Team>>() {}.type
            gson.fromJson<List<Team>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            android.util.Log.e("TEAM_CACHE", "Failed to read cache", e)
            emptyList()
        }
    }
}
