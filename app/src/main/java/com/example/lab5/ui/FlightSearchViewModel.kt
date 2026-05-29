package com.example.lab5.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.Flight
import com.example.lab5.domain.usecase.FlightSearchUseCases
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FlightSearchUiState(
    val query: String = "",
    val selectedAirport: Airport? = null,
    val suggestions: List<Airport> = emptyList(),
    val flights: List<Flight> = emptyList(),
    val favoriteFlights: List<Flight> = emptyList(),
    val isRestoring: Boolean = true,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class FlightSearchViewModel(
    private val useCases: FlightSearchUseCases
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedAirport = MutableStateFlow<Airport?>(null)
    private val isRestoring = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val suggestions = combine(query, selectedAirport) { text, airport ->
        SuggestionRequest(
            query = text,
            selectedAirportCode = airport?.iataCode
        )
    }
        .debounce(250)
        .distinctUntilChanged()
        .flatMapLatest { request ->
            val cleanedQuery = request.query.trim()
            val selectedCode = request.selectedAirportCode

            if (
                cleanedQuery.isBlank() ||
                selectedCode?.equals(cleanedQuery, ignoreCase = true) == true
            ) {
                flowOf(emptyList())
            } else {
                useCases.searchAirports(cleanedQuery)
                    .catch {
                        errorMessage.value = "Не удалось прочитать список аэропортов"
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val flights = selectedAirport
        .flatMapLatest { airport ->
            if (airport == null) {
                flowOf(emptyList())
            } else {
                useCases.observeFlightsFromAirport(airport.iataCode)
                    .catch {
                        errorMessage.value = "Не удалось загрузить рейсы"
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val favoriteFlights = useCases.observeFavoriteFlights()
        .catch {
            errorMessage.value = "Не удалось загрузить избранные рейсы"
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val contentLists = combine(
        suggestions,
        flights,
        favoriteFlights
    ) { airportSuggestions, searchFlights, favoriteSearchFlights ->
        ContentLists(
            suggestions = airportSuggestions,
            flights = searchFlights,
            favoriteFlights = favoriteSearchFlights
        )
    }

    val uiState: StateFlow<FlightSearchUiState> = combine(
        query,
        selectedAirport,
        contentLists,
        isRestoring,
        errorMessage
    ) { text, airport, lists, restoring, error ->
        FlightSearchUiState(
            query = text,
            selectedAirport = airport,
            suggestions = lists.suggestions,
            flights = lists.flights,
            favoriteFlights = lists.favoriteFlights,
            isRestoring = restoring,
            errorMessage = error
        )
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FlightSearchUiState())

    init {
        restoreLastSearch()
    }

    fun onQueryChanged(value: String) {
        query.value = value
        errorMessage.value = null

        val cleanedQuery = value.trim()
        val currentAirport = selectedAirport.value
        if (cleanedQuery.isBlank()) {
            selectedAirport.value = null
            viewModelScope.launch {
                useCases.saveLastSearch("")
            }
        } else if (currentAirport == null || !currentAirport.iataCode.equals(cleanedQuery, ignoreCase = true)) {
            selectedAirport.value = null
        }
    }

    fun onAirportSelected(airport: Airport) {
        selectAirport(airport)
    }

    fun onSearchSubmitted() {
        val text = query.value.trim()
        if (text.isBlank()) {
            clearSearch()
            return
        }

        viewModelScope.launch {
            val airport = runCatching {
                useCases.findAirport(text)
            }
                .onFailure {
                    errorMessage.value = "Не удалось выполнить поиск"
                }
                .getOrNull()

            if (airport == null) {
                selectedAirport.value = null
                errorMessage.value = "Аэропорт не найден"
            } else {
                selectAirport(airport)
            }
        }
    }

    fun clearSearch() {
        query.value = ""
        selectedAirport.value = null
        errorMessage.value = null
        viewModelScope.launch {
            useCases.saveLastSearch("")
        }
    }

    fun toggleFavorite(flight: Flight) {
        viewModelScope.launch {
            runCatching {
                useCases.toggleFavoriteFlight(flight)
            }.onFailure {
                errorMessage.value = "Не удалось обновить избранное"
            }
        }
    }

    fun dismissError() {
        errorMessage.value = null
    }

    private fun restoreLastSearch() {
        viewModelScope.launch {
            val savedCode = runCatching {
                useCases.observeLastSearch().first()
            }
                .onFailure {
                    errorMessage.value = "Не удалось прочитать сохраненный поиск"
                }
                .getOrDefault("")

            if (savedCode.isNotBlank()) {
                val airport = runCatching {
                    useCases.findAirport(savedCode)
                }
                    .onFailure {
                        errorMessage.value = "Не удалось восстановить сохраненный аэропорт"
                    }
                    .getOrNull()

                if (airport == null) {
                    useCases.saveLastSearch("")
                } else {
                    selectedAirport.value = airport
                    query.value = airport.iataCode
                }
            }

            isRestoring.value = false
        }
    }

    private fun selectAirport(airport: Airport) {
        selectedAirport.value = airport
        query.value = airport.iataCode
        errorMessage.value = null
        viewModelScope.launch {
            useCases.saveLastSearch(airport.iataCode)
        }
    }

    private data class SuggestionRequest(
        val query: String,
        val selectedAirportCode: String?
    )

    private data class ContentLists(
        val suggestions: List<Airport>,
        val flights: List<Flight>,
        val favoriteFlights: List<Flight>
    )
}

class FlightSearchViewModelFactory(
    private val useCases: FlightSearchUseCases
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlightSearchViewModel::class.java)) {
            return FlightSearchViewModel(useCases) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
