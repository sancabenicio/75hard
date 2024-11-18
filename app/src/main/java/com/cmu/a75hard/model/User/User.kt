package com.cmu.a75hard.model.User

import androidx.room.PrimaryKey
import okhttp3.Address

data class User(
    @PrimaryKey(autoGenerate = true) val userId: Int = 0,
    val name: String,
    val email: String,
    val address: String
)
