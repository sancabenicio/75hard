package com.cmu.a75hard.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Embedded

@Entity(tableName = "day_data")
data class DayData(
    @PrimaryKey val dayNumber: Int,
    val isCompleted: Boolean = false,
    @Embedded val outdoorWorkout: WorkoutData? = null,
    @Embedded(prefix = "indoor_") val indoorWorkout: WorkoutData? = null,
    val diet: Boolean = false,
    val reading: Boolean = false,
    val waterIntake: Double = 0.0,
    val progressPictureUrl: String? = null,
    val noAlcohol: Boolean = false,
    val weight: Float? = null
)



data class WorkoutData(
    val duration: String,
    val maxSpeed: Double,
    val pace: String,
    val caloriesBurned: Int,
    val distance: Double
)


