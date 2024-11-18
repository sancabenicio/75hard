package com.cmu.a75hard.model

import androidx.room.*

@Dao
interface DayDataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDayData(dayData: DayData)

    @Update
    suspend fun updateDayData(dayData: DayData)

    @Query("SELECT * FROM day_data WHERE dayNumber = :dayNumber")
    suspend fun getDayData(dayNumber: Int): DayData?

    @Query("SELECT * FROM day_data")
    suspend fun getAllDaysData(): List<DayData>

    @Query("UPDATE day_data SET isCompleted = :isCompleted WHERE dayNumber = :dayNumber")
    suspend fun updateDayCompletionStatus(dayNumber: Int, isCompleted: Boolean)

    @Query("DELETE FROM day_data") // Limpa todos os dados para reiniciar o progresso
    suspend fun clearAllData()

    @Query("SELECT dayNumber, progressPictureUrl FROM day_data WHERE progressPictureUrl IS NOT NULL")
    suspend fun getAllProgressUrls(): List<ProgressImage>


    @Query("SELECT weight FROM day_data WHERE dayNumber = :dayNumber")
    suspend fun getWeightForDay(dayNumber: Int): Float?

    @Query("UPDATE day_data SET weight = :weight WHERE dayNumber = :dayNumber")
    suspend fun updateWeightForDay(dayNumber: Int, weight: Float)

    // Classe de suporte para armazenar dia e URL
    data class ProgressImage(
        val dayNumber: Int,
        val progressPictureUrl: String
    )

}
