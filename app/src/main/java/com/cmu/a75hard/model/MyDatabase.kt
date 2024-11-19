package com.cmu.a75hard.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.cmu.a75hard.model.user.UserDao
import com.cmu.a75hard.model.user.User
import com.cmu.a75hard.model.weightMeasurement.Converters
import com.cmu.a75hard.model.weightMeasurement.WeightMeasurement
import com.cmu.a75hard.model.weightMeasurement.WeightMeasurementDao

@Database(
    entities = [DayData::class, User::class, WeightMeasurement::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class MyDatabase : RoomDatabase() {

    abstract fun dayDataDao(): DayDataDao
    abstract fun userDao(): UserDao
    abstract fun weightMeasurementDao(): WeightMeasurementDao

    companion object {
        @Volatile
        private var INSTANCE: MyDatabase? = null

        fun getDatabase(context: Context): MyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MyDatabase::class.java,
                    "day_data_database"
                )
                    .fallbackToDestructiveMigration() // Permite que a BD seja reconstruída se houver mudanças no esquema
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
