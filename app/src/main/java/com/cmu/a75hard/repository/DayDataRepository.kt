package com.cmu.a75hard.repository

import com.cmu.a75hard.model.DayData.DayData
import com.cmu.a75hard.model.DayData.DayDataDao
import com.cmu.a75hard.model.user.UserDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DayDataRepository(private val dayDataDao: DayDataDao, private val userDao: UserDao) {

    // Método para buscar todos os pesos
    suspend fun getAllWeights(): List<Float> {
        return withContext(Dispatchers.IO) {
            dayDataDao.getAllDaysData().mapNotNull { it.weight }
        }
    }

    // Método para buscar mudanças de peso diárias
    suspend fun getDailyWeightChanges(): List<Float> {
        val weights = getAllWeights()
        return weights.zipWithNext { prev, current -> current - prev }
    }

    // Método para atualizar o peso de um dia
    suspend fun updateWeightForDay(dayNumber: Int, weight: Float) {
        withContext(Dispatchers.IO) {
            dayDataDao.updateWeightForDay(dayNumber, weight)
        }
    }

    suspend fun insertOrUpdateDayData(dayData: DayData) {
        withContext(Dispatchers.IO) {
            dayDataDao.insertOrUpdateDayData(dayData)
        }
    }

    suspend fun getDayData(dayNumber: Int): DayData? {
        return withContext(Dispatchers.IO) {
            dayDataDao.getDayData(dayNumber)
        }
    }

    suspend fun getDayDataForUser(dayNumber: Int, userId: Int): DayData? {
        return withContext(Dispatchers.IO) {
            dayDataDao.getDayDataForUser(dayNumber, userId)
        }
    }

    suspend fun clearAllData() {
        withContext(Dispatchers.IO) {
            dayDataDao.clearAllData()
        }
    }

    suspend fun updateDayCompletionStatus(dayNumber: Int, isCompleted: Boolean) {
        withContext(Dispatchers.IO) {
            dayDataDao.updateDayCompletionStatus(dayNumber, isCompleted)
        }
    }

    suspend fun getAllProgressUrls(): List<DayDataDao.ProgressImage> {
        return withContext(Dispatchers.IO) {
            dayDataDao.getAllProgressUrls()
        }
    }

    suspend fun getWeightForDay(dayNumber: Int): Float? {
        return withContext(Dispatchers.IO) {
            dayDataDao.getWeightForDay(dayNumber)
        }
    }


    // Atualiza o campo weightLost no User com base no peso inicial e atual
    suspend fun updateWeightLost(userId: Int) {
        withContext(Dispatchers.IO) {
            val firstDayWeight = dayDataDao.getDayDataForUser(1, userId)?.weight ?: return@withContext
            val latestWeight = dayDataDao.getAllDaysData().lastOrNull { it.userId == userId }?.weight ?: return@withContext

            val weightLost = if (latestWeight < firstDayWeight) {
                firstDayWeight - latestWeight
            } else {
                0.0F
            }

            val user = userDao.getUserById(userId)
            if (user != null) {
                val updatedUser = user.copy(weightLost = weightLost)
                userDao.update(updatedUser)
            }
        }
    }


    suspend fun areAllTasksCompletedForDays(userId: Int, untilDayNumber: Int): Boolean {
        return withContext(Dispatchers.IO) {
            for (day in 1 until untilDayNumber) {
                val dayData = dayDataDao.getDayDataForUser(day, userId)
                val allTasksCompleted = dayData?.let {
                    isCompleted(it)
                } ?: false
                if (!allTasksCompleted) {
                    return@withContext false
                }
            }
            true
        }
    }

    private fun isCompleted(dayData: DayData): Boolean {
        return dayData.diet &&
                dayData.reading &&
                dayData.waterIntake >= 3.7 &&
                dayData.progressPictureUrl != null &&
                dayData.noAlcohol &&
                dayData.indoorWorkout != null &&
                dayData.outdoorWorkout != null
    }


}
