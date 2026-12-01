package com.foundtrail.data

import com.foundtrail.data.local.Airport
import com.foundtrail.data.local.AirportDao
import com.foundtrail.data.local.FavoriteDao
import com.foundtrail.data.local.FavoriteFlight
import com.foundtrail.model.FlightResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FlightRepository(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao,
    private val prefs: SearchPreferences
) {

    fun searchAirports(query: String): Flow<List<Airport>> =
        airportDao.searchAirports(query)

    suspend fun getAirport(code: String): Airport? =
        airportDao.getByIata(code)

    suspend fun getFlightsFrom(departureCode: String): List<FlightResult> {
        val departure = airportDao.getByIata(departureCode) ?: return emptyList()
        val all = airportDao.getAllAirports()
        return all
            .filter { it.iataCode != departureCode }
            .map { dest ->
                FlightResult(
                    flightNumber = "FL${departureCode}${dest.iataCode}",
                    departureAirport = departure,
                    arrivalAirport = dest
                )
            }
    }

    fun getFavorites(): Flow<List<FavoriteFlight>> = favoriteDao.getAllFavorites()

    fun isFavorite(dep: String, dest: String): Flow<Boolean> =
        favoriteDao.isFavorite(dep, dest)

    suspend fun addFavorite(dep: String, dest: String) {
        favoriteDao.insert(FavoriteFlight(departureCode = dep, destinationCode = dest))
    }

    suspend fun removeFavorite(dep: String, dest: String) {
        favoriteDao.deleteByCodes(dep, dest)
    }

    val lastAirportCode: Flow<String?> = prefs.lastAirportCode

    suspend fun saveLastAirportCode(code: String) = prefs.saveLastAirportCode(code)
}