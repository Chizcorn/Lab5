package com.example.lab5.domain.model

data class Flight(
    val departureCode: String,
    val departureName: String,
    val destinationCode: String,
    val destinationName: String,
    val isFavorite: Boolean
) {
    val flightNumber: String
        get() = "$departureCode-$destinationCode"
}
