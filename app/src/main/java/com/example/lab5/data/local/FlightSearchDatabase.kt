package com.example.lab5.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.lab5.data.local.entity.AirportEntity
import com.example.lab5.data.local.entity.FavoriteFlightEntity

@Database(
    entities = [
        AirportEntity::class,
        FavoriteFlightEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FlightSearchDatabase : RoomDatabase() {
    abstract fun flightSearchDao(): FlightSearchDao
}
