package com.cmu.a75hard.model.weightMeasurement

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.cmu.a75hard.model.user.User
import java.util.Date

@Entity(
    tableName = "Weight_measurement_table",
    foreignKeys = [ForeignKey(
        entity = User::class,
        parentColumns = ["userId"],
        childColumns = ["userOwnerId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class WeightMeasurement(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userOwnerId: Int, //FK para o user
    val weighingDate: Date,
    val weight: Float
)
