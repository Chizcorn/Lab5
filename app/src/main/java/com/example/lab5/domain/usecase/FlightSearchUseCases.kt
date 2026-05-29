package com.example.lab5.domain.usecase

import com.example.lab5.domain.model.Flight
import com.example.lab5.domain.repository.FlightSearchRepository

data class FlightSearchUseCases(
    val searchAirports: SearchAirportsUseCase,
    val findAirport: FindAirportUseCase,
    val observeFlightsFromAirport: ObserveFlightsFromAirportUseCase,
    val observeFavoriteFlights: ObserveFavoriteFlightsUseCase,
    val observeLastSearch: ObserveLastSearchUseCase,
    val saveLastSearch: SaveLastSearchUseCase,
    val toggleFavoriteFlight: ToggleFavoriteFlightUseCase
)

class SearchAirportsUseCase(
    private val repository: FlightSearchRepository
) {
    operator fun invoke(query: String) = repository.searchAirports(query)
}

class FindAirportUseCase(
    private val repository: FlightSearchRepository
) {
    suspend operator fun invoke(query: String) = repository.findAirport(query)
}

class ObserveFlightsFromAirportUseCase(
    private val repository: FlightSearchRepository
) {
    operator fun invoke(departureCode: String) = repository.observeFlightsFromAirport(departureCode)
}

class ObserveFavoriteFlightsUseCase(
    private val repository: FlightSearchRepository
) {
    operator fun invoke() = repository.observeFavoriteFlights()
}

class ObserveLastSearchUseCase(
    private val repository: FlightSearchRepository
) {
    operator fun invoke() = repository.observeLastSearchCode()
}

class SaveLastSearchUseCase(
    private val repository: FlightSearchRepository
) {
    suspend operator fun invoke(iataCode: String) = repository.saveLastSearchCode(iataCode)
}

class ToggleFavoriteFlightUseCase(
    private val repository: FlightSearchRepository
) {
    suspend operator fun invoke(flight: Flight) = repository.toggleFavoriteFlight(flight)
}
