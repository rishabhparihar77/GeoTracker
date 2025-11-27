package com.rishabh.geotracking.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey val id: String,
    val lat: Double,
    val lng: Double,
    val accuracy: Float,
    val timestamp: Long,
    val synced: Boolean = false
)
