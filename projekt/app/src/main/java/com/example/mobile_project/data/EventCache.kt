
package com.example.mobile_project.data

import android.content.Context
import com.example.mobile_project.Event
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object EventCache {

    private const val PREFS_NAME = "event_cache"
    private const val KEY_EVENTS = "saved_events"
    private val gson = Gson()

    fun saveEvents(context: Context, events: List<Event>) {
        val json = gson.toJson(events)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_EVENTS, json).apply()
    }

    fun getEvents(context: Context): List<Event> {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = preferences.getString(KEY_EVENTS, null) ?: return emptyList()

        return try {
            val type = object : TypeToken<List<Event>>() {}.type
            gson.fromJson<List<Event>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
