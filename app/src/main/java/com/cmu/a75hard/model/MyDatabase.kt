package com.cmu.a75hard.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [DayData::class], version = 2, exportSchema = false)
abstract class MyDatabase : RoomDatabase() {

    abstract fun dayDataDao(): DayDataDao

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
                    .fallbackToDestructiveMigration() // Permite que o banco de dados seja reconstruído se houver mudanças no esquema
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
