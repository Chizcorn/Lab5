package com.example.lab5.domain.repository

import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.Flight
import kotlinx.coroutines.flow.Flow

interface FlightSearchRepository {
    fun searchAirports(query: String): Flow<List<Airport>>

    suspend fun findAirport(query: String): Airport?

    fun observeFlightsFromAirport(departureCode: String): Flow<List<Flight>>

    fun observeFavoriteFlights(): Flow<List<Flight>>

    fun observeLastSearchCode(): Flow<String>

    suspend fun saveLastSearchCode(iataCode: String)

    suspend fun toggleFavoriteFlight(flight: Flight)
}
