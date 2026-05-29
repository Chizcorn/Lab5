package com.example.lab5.data.local.model

import androidx.room.ColumnInfo

data class FavoriteFlightRow(
    @ColumnInfo(name = "favorite_id")
    val favoriteId: Int,
    @ColumnInfo(name = "departure_code")
    val departureCode: String,
    @ColumnInfo(name = "departure_name")
    val departureName: String,
    @ColumnInfo(name = "destination_code")
    val destinationCode: String,
    @ColumnInfo(name = "destination_name")
    val destinationName: String,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean
)
