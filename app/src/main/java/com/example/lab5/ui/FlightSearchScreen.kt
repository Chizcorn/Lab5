package com.example.lab5.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.Flight
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FlightSearchScreen(viewModel: FlightSearchViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FlightSearchContent(
        uiState = uiState,
        onQueryChanged = viewModel::onQueryChanged,
        onSearchSubmitted = viewModel::onSearchSubmitted,
        onAirportSelected = viewModel::onAirportSelected,
        onClearSearch = viewModel::clearSearch,
        onToggleFavorite = viewModel::toggleFavorite,
        onDismissError = viewModel::dismissError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlightSearchContent(
    uiState: FlightSearchUiState,
    onQueryChanged: (String) -> Unit,
    onSearchSubmitted: () -> Unit,
    onAirportSelected: (Airport) -> Unit,
    onClearSearch: () -> Unit,
    onToggleFavorite: (Flight) -> Unit,
    onDismissError: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Поиск рейсов",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SearchTextField(
                query = uiState.query,
                onQueryChanged = onQueryChanged,
                onSearchSubmitted = onSearchSubmitted,
                onClearSearch = onClearSearch
            )

            uiState.errorMessage?.let { message ->
                ErrorBanner(
                    message = message,
                    onDismiss = onDismissError
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    uiState.isRestoring -> LoadingState()
                    uiState.query.isBlank() -> FavoriteFlightsSection(
                        flights = uiState.favoriteFlights,
                        onToggleFavorite = onToggleFavorite
                    )
                    uiState.selectedAirport == null -> AirportSuggestionsSection(
                        query = uiState.query,
                        suggestions = uiState.suggestions,
                        onAirportSelected = onAirportSelected
                    )
                    else -> SearchResultsSection(
                        airport = uiState.selectedAirport,
                        flights = uiState.flights,
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchTextField(
    query: String,
    onQueryChanged: (String) -> Unit,
    onSearchSubmitted: () -> Unit,
    onClearSearch: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChanged,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text("Аэропорт") },
        placeholder = { Text("Введите IATA-код или название") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null
            )
        },
        trailingIcon = {
            if (query.isNotBlank()) {
                IconButton(onClick = onClearSearch) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = "Очистить поиск"
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchSubmitted() })
    )
}

@Composable
private fun AirportSuggestionsSection(
    query: String,
    suggestions: List<Airport>,
    onAirportSelected: (Airport) -> Unit
) {
    if (suggestions.isEmpty()) {
        EmptyState(
            title = "Аэропорты не найдены",
            body = "Проверьте код IATA или часть названия: $query"
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SectionTitle(
                    title = "Подсказки",
                    subtitle = "Выберите аэропорт для поиска рейсов"
                )
            }
            items(
                items = suggestions,
                key = { airport -> airport.id }
            ) { airport ->
                AirportSuggestionItem(
                    airport = airport,
                    onClick = { onAirportSelected(airport) }
                )
            }
        }
    }
}

@Composable
private fun SearchResultsSection(
    airport: Airport,
    flights: List<Flight>,
    onToggleFavorite: (Flight) -> Unit
) {
    if (flights.isEmpty()) {
        EmptyState(
            title = "Рейсы не найдены",
            body = "Для ${airport.iataCode} нет доступных направлений"
        )
    } else {
        FlightList(
            title = "Рейсы из ${airport.iataCode}",
            subtitle = airport.name,
            flights = flights,
            showDeparture = false,
            onToggleFavorite = onToggleFavorite
        )
    }
}

@Composable
private fun FavoriteFlightsSection(
    flights: List<Flight>,
    onToggleFavorite: (Flight) -> Unit
) {
    if (flights.isEmpty()) {
        EmptyState(
            title = "Избранных рейсов пока нет",
            body = "Начните вводить аэропорт, выберите направление и отметьте его сердцем"
        )
    } else {
        FlightList(
            title = "Избранное",
            subtitle = "Сохраненные направления доступны без поиска",
            flights = flights,
            showDeparture = true,
            onToggleFavorite = onToggleFavorite
        )
    }
}

@Composable
private fun FlightList(
    title: String,
    subtitle: String,
    flights: List<Flight>,
    showDeparture: Boolean,
    onToggleFavorite: (Flight) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            SectionTitle(
                title = title,
                subtitle = subtitle
            )
        }
        items(
            items = flights,
            key = { flight -> "${flight.departureCode}-${flight.destinationCode}" }
        ) { flight ->
            FlightItem(
                flight = flight,
                showDeparture = showDeparture,
                onToggleFavorite = { onToggleFavorite(flight) }
            )
        }
    }
}

@Composable
private fun AirportSuggestionItem(
    airport: Airport,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = airport.iataCode,
                modifier = Modifier.width(58.dp),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = airport.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${airport.passengers.formatPassengers()} пассажиров в год",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FlightItem(
    flight: Flight,
    showDeparture: Boolean,
    onToggleFavorite: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${flight.departureCode} -> ${flight.destinationCode}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Рейс ${flight.flightNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (showDeparture) {
                        "${flight.departureName} -> ${flight.destinationName}"
                    } else {
                        flight.destinationName
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (flight.isFavorite) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Outlined.FavoriteBorder
                    },
                    contentDescription = if (flight.isFavorite) {
                        "Удалить из избранного"
                    } else {
                        "Добавить в избранное"
                    },
                    tint = if (flight.isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Clear,
                    contentDescription = "Скрыть ошибку"
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    title: String,
    body: String
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(modifier = Modifier.size(36.dp))
    }
}

private fun Int.formatPassengers(): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(this)
