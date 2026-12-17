package com.example.globetravel

import com.example.globetravel.domain.RouteTextParser
import com.example.globetravel.domain.model.City
import org.junit.Assert.*
import org.junit.Test

class RouteTextParserTest {
    @Test fun parsesRouteAndTransport() {
        val cities = listOf(City("Москва",55.75,37.61,"Россия"), City("Токио",35.68,139.69,"Япония"))
        val result = RouteTextParser(cities).parse("1. Москва - Токио - самолет")
        assertEquals(1, result.routes.size)
        assertTrue(result.errors.isEmpty())
    }
    @Test fun reportsUnknownCity() {
        val result = RouteTextParser(listOf(City("Москва",55.75,37.61,"Россия")))
            .parse("Москва - Атлантида - поезд")
        assertTrue(result.errors.any { it.contains("Атлантида") })
    }
}
