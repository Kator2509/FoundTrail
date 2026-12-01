package com.foundtrail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foundtrail.data.FlightRepository
import com.foundtrail.data.local.Airport
import com.foundtrail.data.local.FavoriteFlight
import com.foundtrail.model.FlightResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FlightViewModel(private val repository: FlightRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedAirport = MutableStateFlow<Airport?>(null)
    val selectedAirport = _selectedAirport.asStateFlow()

    private val _flights = MutableStateFlow<List<FlightResult>>(emptyList())
    val flights = _flights.asStateFlow()

    val suggestions: StateFlow<List<Airport>> = _searchQuery
        .flatMapLatest { query ->
            if (query.length < 2) kotlinx.coroutines.flow.flowOf(emptyList())
            else repository.searchAirports(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteFlight>> = repository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lastAirportCode: StateFlow<String?> = repository.lastAirportCode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun onQueryChanged(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _selectedAirport.value = null
            _flights.value = emptyList()
        }
    }

    fun selectAirport(airport: Airport) {
        _selectedAirport.value = airport
        _searchQuery.value = "${airport.iataCode} — ${airport.name}"
        viewModelScope.launch {
            _flights.value = repository.getFlightsFrom(airport.iataCode)
            repository.saveLastAirportCode(airport.iataCode)
        }
    }

    fun searchByCode(code: String) {
        viewModelScope.launch {
            val airport = repository.getAirport(code) ?: return@launch
            _selectedAirport.value = airport
            _searchQuery.value = "${airport.iataCode} — ${airport.name}"
            _flights.value = repository.getFlightsFrom(airport.iataCode)
            repository.saveLastAirportCode(airport.iataCode)
        }
    }

    fun clearQuery() {
        _searchQuery.value = ""
        _selectedAirport.value = null
        _flights.value = emptyList()
        viewModelScope.launch { repository.saveLastAirportCode("") }
    }

    fun toggleFavorite(flight: FlightResult) {
        viewModelScope.launch {
            val dep = flight.departureAirport.iataCode
            val dest = flight.arrivalAirport.iataCode
            val currentFavorites = favorites.value
            val exists = currentFavorites.any { it.departureCode == dep && it.destinationCode == dest }
            if (exists) repository.removeFavorite(dep, dest)
            else repository.addFavorite(dep, dest)
        }
    }

    fun isFavorite(dep: String, dest: String): Boolean =
        favorites.value.any { it.departureCode == dep && it.destinationCode == dest }

    class Factory(private val repository: FlightRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FlightViewModel(repository) as T
        }
    }
}