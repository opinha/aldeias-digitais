package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "members",
    foreignKeys = [
        ForeignKey(
            entity = Village::class,
            parentColumns = ["id"],
            childColumns = ["villageId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["villageId"])]
)
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val villageId: Int,
    val ethnicName: String,
    val socialName: String,
    val address: String,
    val villageName: String,
    val photoUrl: String? = null
)
