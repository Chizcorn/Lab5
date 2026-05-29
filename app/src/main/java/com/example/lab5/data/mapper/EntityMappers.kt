package com.example.lab5.data.mapper

import com.example.lab5.data.local.entity.AirportEntity
import com.example.lab5.data.local.model.FavoriteFlightRow
import com.example.lab5.data.local.model.FlightRow
import com.example.lab5.domain.model.Airport
import com.example.lab5.domain.model.Flight

fun AirportEntity.toDomain(): Airport = Airport(
    id = id,
    name = name,
    iataCode = iataCode,
    passengers = passengers
)

fun FlightRow.toDomain(): Flight = Flight(
    departureCode = departureCode,
    departureName = departureName,
    destinationCode = destinationCode,
    destinationName = destinationName,
    isFavorite = isFavorite
)

fun FavoriteFlightRow.toDomain(): Flight = Flight(
    departureCode = departureCode,
    departureName = departureName,
    destinationCode = destinationCode,
    destinationName = destinationName,
    isFavorite = isFavorite
)
