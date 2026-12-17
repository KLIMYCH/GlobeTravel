package com.example.globetravel.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.globetravel.data.CitiesRepository
import com.example.globetravel.data.RoutesRepository
import com.example.globetravel.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class GlobeUiState(
    val cities: List<City> = emptyList(),
    val routes: List<TravelRoute> = emptyList(),
    val playing: Boolean = true,
    val speed: Float = 1f,
    val selectedRouteId: String? = null
)

class GlobeViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = RoutesRepository(app)
    private val _state = MutableStateFlow(GlobeUiState())
    val state: StateFlow<GlobeUiState> = _state.asStateFlow()

    init {
        _state.update { it.copy(cities = runCatching { CitiesRepository(app).load() }.getOrDefault(emptyList())) }
        viewModelScope.launch {
            repository.routes.collect { routes -> _state.update { it.copy(routes = routes) } }
        }
    }

    fun add(route: TravelRoute) = updateRoutes { it + route }
    fun addAll(routes: List<TravelRoute>) = updateRoutes { it + routes }
    fun remove(id: String) = updateRoutes { it.filterNot { route -> route.id == id } }
    fun clear() = updateRoutes { emptyList() }
    fun togglePlay() { _state.update { it.copy(playing = !it.playing) } }
    fun setSpeed(speed: Float) { _state.update { it.copy(speed = speed) } }
    fun focus(id: String) { _state.update { it.copy(selectedRouteId = id) } }

    private fun updateRoutes(transform: (List<TravelRoute>) -> List<TravelRoute>) {
        val updated = transform(_state.value.routes)
        _state.update { it.copy(routes = updated) }
        viewModelScope.launch { repository.save(updated) }
    }
}
