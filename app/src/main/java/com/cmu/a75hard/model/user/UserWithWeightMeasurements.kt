package com.cmu.a75hard.model.user

import androidx.room.Embedded
import androidx.room.Relation
import com.cmu.a75hard.model.weightMeasurement.WeightMeasurement

data class UserWithWeightMeasurements(
    @Embedded val user: User,
    @Relation(
        parentColumn = "userId",
        entityColumn = "userOwnerId"
    )
    val weightMeasurements: List<WeightMeasurement>
)