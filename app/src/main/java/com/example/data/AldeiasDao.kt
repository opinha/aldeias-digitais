package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AldeiasDao {
    @Query("SELECT * FROM villages ORDER BY name ASC")
    fun getAllVillages(): Flow<List<Village>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVillage(village: Village): Long

    @Query("SELECT * FROM members WHERE villageId = :villageId ORDER BY ethnicName ASC")
    fun getMembersByVillage(villageId: Int): Flow<List<Member>>

    @Query("SELECT * FROM members ORDER BY ethnicName ASC")
    fun getAllMembers(): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE id = :memberId LIMIT 1")
    fun getMemberById(memberId: Int): Flow<Member?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member): Long

    @Delete
    suspend fun deleteMember(member: Member)
}
