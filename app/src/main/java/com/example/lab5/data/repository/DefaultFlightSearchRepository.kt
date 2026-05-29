package com.example.lab5.data.repository

import com.example.lab5.data.local.FlightSearchDao
import com.example.lab5.data.local.entity.FavoriteFlightEntity
import com.example.lab5.data.mapper.toDomain
import com.example.lab5.data.preferences.SearchPreferencesDataSource
import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.Flight
import com.example.lab5.domain.repository.FlightSearchRepository
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DefaultFlightSearchRepository(
    private val dao: FlightSearchDao,
    private val preferencesDataSource: SearchPreferencesDataSource,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : FlightSearchRepository {

    override fun searchAirports(query: String): Flow<List<Airport>> {
        val cleanedQuery = query.trim()
        if (cleanedQuery.isBlank()) return flowOf(emptyList())

        return dao.searchAirports(cleanedQuery)
            .map { airports -> airports.map { it.toDomain() } }
    }

    override suspend fun findAirport(query: String): Airport? = withContext(ioDispatcher) {
        val cleanedQuery = query.trim()
        if (cleanedQuery.isBlank()) return@withContext null

        dao.getAirportByIataCode(cleanedQuery.uppercase(Locale.US))?.toDomain()
            ?: dao.findBestAirportMatch(cleanedQuery)?.toDomain()
    }

    override fun observeFlightsFromAirport(departureCode: String): Flow<List<Flight>> {
        val normalizedCode = departureCode.trim().uppercase(Locale.US)
        if (normalizedCode.isBlank()) return flowOf(emptyList())

        return dao.observeFlightsFromAirport(normalizedCode)
            .map { flights -> flights.map { it.toDomain() } }
    }

    override fun observeFavoriteFlights(): Flow<List<Flight>> =
        dao.observeFavoriteFlights()
            .map { flights -> flights.map { it.toDomain() } }

    override fun observeLastSearchCode(): Flow<String> = preferencesDataSource.lastSearchCode

    override suspend fun saveLastSearchCode(iataCode: String) = withContext(ioDispatcher) {
        preferencesDataSource.saveLastSearchCode(iataCode)
    }

    override suspend fun toggleFavoriteFlight(flight: Flight) = withContext(ioDispatcher) {
        val departureCode = flight.departureCode.trim().uppercase(Locale.US)
        val destinationCode = flight.destinationCode.trim().uppercase(Locale.US)
        val favoriteId = dao.findFavoriteId(departureCode, destinationCode)

        if (favoriteId == null) {
            dao.insertFavorite(
                FavoriteFlightEntity(
                    departureCode = departureCode,
                    destinationCode = destinationCode
                )
            )
        } else {
            dao.deleteFavorite(departureCode, destinationCode)
        }
    }
}
