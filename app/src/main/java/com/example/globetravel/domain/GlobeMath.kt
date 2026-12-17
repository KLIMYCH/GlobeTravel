package com.example.globetravel.domain

import kotlin.math.*

data class Vec3(val x: Double, val y: Double, val z: Double)

object GlobeMath {
    fun latLonToVector(lat: Double, lon: Double, radius: Double = 1.0): Vec3 {
        val p = Math.toRadians(lat)
        val l = Math.toRadians(lon)
        return Vec3(radius * cos(p) * cos(l), radius * sin(p), radius * cos(p) * sin(l))
    }

    // Сферическая интерполяция даёт кратчайшую дугу большого круга.
    fun slerp(a: Vec3, b: Vec3, t: Double): Vec3 {
        val dot = (a.x*b.x + a.y*b.y + a.z*b.z).coerceIn(-1.0, 1.0)
        val omega = acos(dot)
        if (omega < 1e-8) return Vec3(
            a.x + (b.x-a.x)*t, a.y + (b.y-a.y)*t, a.z + (b.z-a.z)*t
        )
        val sinOmega = sin(omega)
        val x = sin((1-t)*omega)/sinOmega
        val y = sin(t*omega)/sinOmega
        return Vec3(x*a.x+y*b.x, x*a.y+y*b.y, x*a.z+y*b.z)
    }

    fun distanceKm(a: com.example.globetravel.domain.model.City, b: com.example.globetravel.domain.model.City): Int {
        val p1 = Math.toRadians(a.lat); val p2 = Math.toRadians(b.lat)
        val dp = p2-p1; val dl = Math.toRadians(b.lon-a.lon)
        val h = sin(dp/2).pow(2) + cos(p1)*cos(p2)*sin(dl/2).pow(2)
        return (6371.0 * 2 * asin(sqrt(h.coerceIn(0.0, 1.0)))).roundToInt()
    }
}
