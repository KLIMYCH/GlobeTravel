package com.example.globetravel.domain

import com.example.globetravel.domain.model.City
import com.example.globetravel.domain.model.TransportType
import com.example.globetravel.domain.model.TravelRoute
import java.util.UUID

data class ParseResult(val routes: List<TravelRoute>, val errors: List<String>)

class RouteTextParser(private val cities: List<City>) {
    private val normalized = cities.associateBy { it.name.lowercase().replace('ё','е') }

    fun parse(text: String): ParseResult {
        val routes = mutableListOf<TravelRoute>()
        val errors = mutableListOf<String>()
        text.lineSequence().map { it.trim() }.filter { it.isNotBlank() }.forEachIndexed { index, raw ->
            val line = raw.replace(Regex("^\\s*\\d+[.)]\\s*"), "")
            val parts = line.split(Regex("\\s*(?:→|>|—|–|-)\\s*|\\s*,\\s*"), limit = 3)
            if (parts.size != 3) {
                errors += "Строка ${index+1}: ожидается «Город - Город - транспорт»"
                return@forEachIndexed
            }
            val from = findCity(parts[0])
            val to = findCity(parts[1])
            val transport = TransportType.parse(parts[2])
            if (from == null) errors += "Город \"${parts[0]}\" не найден в справочнике"
            if (to == null) errors += "Город \"${parts[1]}\" не найден в справочнике"
            if (transport == null) errors += "Строка ${index+1}: неизвестный транспорт «${parts[2]}»"
            if (from != null && to != null && transport != null) {
                routes += TravelRoute(UUID.randomUUID().toString(), from, to, transport)
            }
        }
        return ParseResult(routes, errors)
    }

    private fun findCity(value: String): City? =
        normalized[value.trim().lowercase().replace('ё','е')]
}
