package com.example.globetravel.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class City(val name: String, val lat: Double, val lon: Double, val country: String)

@Serializable
data class TravelRoute(
    val id: String,
    val from: City,
    val to: City,
    val transport: TransportType
)

@Serializable
enum class TransportType(val title: String, val emoji: String, val color: String, val aliases: List<String>) {
    PLANE("Самолёт", "✈️", "#45C9FF", listOf("самолет", "самолёт", "авиа", "plane")),
    CAR("Машина", "🚗", "#FF9D42", listOf("машина", "авто", "автомобиль", "car")),
    TRAIN("Поезд", "🚂", "#45D483", listOf("поезд", "электричка", "train")),
    SHIP("Корабль", "🚢", "#398BFF", listOf("корабль", "судно", "ship")),
    WALK("Пешком", "🚶", "#B8C0CC", listOf("пешком", "ходьба", "walk")),
    BIKE("Велосипед", "🚴", "#F5D547", listOf("велосипед", "вело", "bike")),
    BUS("Автобус", "🚌", "#B47BFF", listOf("автобус", "bus"));

    companion object {
        fun parse(value: String): TransportType? =
            entries.firstOrNull { t -> t.aliases.any { value.trim().equals(it, true) } ||
                value.trim().equals(t.title, true) }
    }
}
