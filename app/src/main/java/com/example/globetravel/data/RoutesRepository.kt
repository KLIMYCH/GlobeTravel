package com.example.globetravel.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.globetravel.domain.model.TravelRoute
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.routeStore by preferencesDataStore("routes")
class RoutesRepository(private val context: Context) {
    private val key = stringPreferencesKey("saved_routes")
    private val json = Json { ignoreUnknownKeys = true }
    val routes = context.routeStore.data.map { prefs ->
        runCatching { json.decodeFromString<List<TravelRoute>>(prefs[key] ?: "[]") }.getOrDefault(emptyList())
    }
    suspend fun save(routes: List<TravelRoute>) {
        context.routeStore.edit { it[key] = json.encodeToString(routes) }
    }
}
