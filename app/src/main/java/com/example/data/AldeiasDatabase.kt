package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Village::class, Member::class], version = 1, exportSchema = false)
abstract class AldeiasDatabase : RoomDatabase() {
    abstract val dao: AldeiasDao

    companion object {
        @Volatile
        private var INSTANCE: AldeiasDatabase? = null

        fun getDatabase(context: Context): AldeiasDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AldeiasDatabase::class.java,
                    "aldeias_digitais_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
