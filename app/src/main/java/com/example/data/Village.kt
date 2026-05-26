package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "villages")
data class Village(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String = ""
)
