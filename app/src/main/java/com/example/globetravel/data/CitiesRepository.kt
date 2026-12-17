package com.example.globetravel.data

import android.content.Context
import com.example.globetravel.domain.model.City
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class CitiesRepository(private val context: Context) {
    fun load(): List<City> = context.assets.open("cities.json").bufferedReader().use {
        Json.decodeFromString<List<City>>(it.readText())
    }
}
