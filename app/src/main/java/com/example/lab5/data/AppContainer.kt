package com.example.lab5.data

import android.content.Context
import androidx.room.Room
import com.example.lab5.data.local.FlightSearchDatabase
import com.example.lab5.data.preferences.SearchPreferencesDataSource
import com.example.lab5.data.repository.DefaultFlightSearchRepository
import com.example.lab5.domain.repository.FlightSearchRepository
import com.example.lab5.domain.usecase.FindAirportUseCase
import com.example.lab5.domain.usecase.FlightSearchUseCases
import com.example.lab5.domain.usecase.ObserveFavoriteFlightsUseCase
import com.example.lab5.domain.usecase.ObserveFlightsFromAirportUseCase
import com.example.lab5.domain.usecase.ObserveLastSearchUseCase
import com.example.lab5.domain.usecase.SaveLastSearchUseCase
import com.example.lab5.domain.usecase.SearchAirportsUseCase
import com.example.lab5.domain.usecase.ToggleFavoriteFlightUseCase

class AppContainer(context: Context) {
    private val applicationContext = context.applicationContext

    private val database = Room.databaseBuilder(
        applicationContext,
        FlightSearchDatabase::class.java,
        DATABASE_NAME
    )
        .createFromAsset(ASSET_DATABASE_NAME)
        .build()

    private val preferencesDataSource = SearchPreferencesDataSource(applicationContext)

    val repository: FlightSearchRepository = DefaultFlightSearchRepository(
        dao = database.flightSearchDao(),
        preferencesDataSource = preferencesDataSource
    )

    val useCases = FlightSearchUseCases(
        searchAirports = SearchAirportsUseCase(repository),
        findAirport = FindAirportUseCase(repository),
        observeFlightsFromAirport = ObserveFlightsFromAirportUseCase(repository),
        observeFavoriteFlights = ObserveFavoriteFlightsUseCase(repository),
        observeLastSearch = ObserveLastSearchUseCase(repository),
        saveLastSearch = SaveLastSearchUseCase(repository),
        toggleFavoriteFlight = ToggleFavoriteFlightUseCase(repository)
    )

    private companion object {
        const val DATABASE_NAME = "flight_search.db"
        const val ASSET_DATABASE_NAME = "flight_search.db"
    }
}
