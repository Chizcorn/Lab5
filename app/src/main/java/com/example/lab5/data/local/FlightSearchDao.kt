package com.example.lab5.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.lab5.data.local.entity.AirportEntity
import com.example.lab5.data.local.entity.FavoriteFlightEntity
import com.example.lab5.data.local.model.FavoriteFlightRow
import com.example.lab5.data.local.model.FlightRow
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightSearchDao {
    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code COLLATE NOCASE LIKE '%' || :query || '%'
           OR name COLLATE NOCASE LIKE '%' || :query || '%'
        ORDER BY passengers DESC, name ASC
        LIMIT 15
        """
    )
    fun searchAirports(query: String): Flow<List<AirportEntity>>

    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code COLLATE NOCASE = :iataCode
        LIMIT 1
        """
    )
    suspend fun getAirportByIataCode(iataCode: String): AirportEntity?

    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code COLLATE NOCASE LIKE '%' || :query || '%'
           OR name COLLATE NOCASE LIKE '%' || :query || '%'
        ORDER BY
            CASE
                WHEN iata_code COLLATE NOCASE = :query THEN 0
                WHEN iata_code COLLATE NOCASE LIKE :query || '%' THEN 1
                ELSE 2
            END,
            passengers DESC,
            name ASC
        LIMIT 1
        """
    )
    suspend fun findBestAirportMatch(query: String): AirportEntity?

    @Query(
        """
        SELECT
            origin.iata_code AS departure_code,
            origin.name AS departure_name,
            destination.iata_code AS destination_code,
            destination.name AS destination_name,
            CASE WHEN favorite.id IS NULL THEN 0 ELSE 1 END AS is_favorite
        FROM airport AS origin
        JOIN airport AS destination ON destination.iata_code != origin.iata_code
        LEFT JOIN favorite AS favorite
            ON favorite.departure_code = origin.iata_code
           AND favorite.destination_code = destination.iata_code
        WHERE origin.iata_code COLLATE NOCASE = :departureCode
        ORDER BY destination.passengers DESC, destination.name ASC
        """
    )
    fun observeFlightsFromAirport(departureCode: String): Flow<List<FlightRow>>

    @Query(
        """
        SELECT
            favorite.id AS favorite_id,
            departure.iata_code AS departure_code,
            departure.name AS departure_name,
            destination.iata_code AS destination_code,
            destination.name AS destination_name,
            1 AS is_favorite
        FROM favorite
        INNER JOIN airport AS departure ON departure.iata_code = favorite.departure_code
        INNER JOIN airport AS destination ON destination.iata_code = favorite.destination_code
        ORDER BY favorite.id DESC
        """
    )
    fun observeFavoriteFlights(): Flow<List<FavoriteFlightRow>>

    @Query(
        """
        SELECT id FROM favorite
        WHERE departure_code = :departureCode
          AND destination_code = :destinationCode
        LIMIT 1
        """
    )
    suspend fun findFavoriteId(departureCode: String, destinationCode: String): Int?

    @Insert
    suspend fun insertFavorite(favoriteFlight: FavoriteFlightEntity)

    @Query(
        """
        DELETE FROM favorite
        WHERE departure_code = :departureCode
          AND destination_code = :destinationCode
        """
    )
    suspend fun deleteFavorite(departureCode: String, destinationCode: String)
}
