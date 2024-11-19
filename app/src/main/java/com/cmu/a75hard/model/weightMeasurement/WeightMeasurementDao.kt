package com.cmu.a75hard.model.weightMeasurement

import androidx.room.*

@Dao
interface WeightMeasurementDao {
    @Insert
    suspend fun insert(weightMeasurement: WeightMeasurement)

    @Update
    suspend fun update(weightMeasurement: WeightMeasurement)

    @Delete
    suspend fun delete(weightMeasurement: WeightMeasurement)

    @Query("SELECT * FROM weight_measurement_table WHERE userOwnerId = :userId")
    suspend fun getWeightMeasurementsForUser(userId: Int): List<WeightMeasurement>
}
