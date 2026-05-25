package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PosyanduDao {
    @Query("SELECT * FROM children ORDER BY name ASC")
    fun getAllChildren(): Flow<List<Child>>

    @Query("SELECT * FROM children WHERE id = :id")
    suspend fun getChildById(id: Int): Child?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChild(child: Child): Long

    @Query("DELETE FROM children WHERE id = :id")
    suspend fun deleteChildById(id: Int)

    @Query("SELECT * FROM posyandu_logs WHERE childId = :childId ORDER BY ageInMonths ASC")
    fun getLogsForChild(childId: Int): Flow<List<PosyanduLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: PosyanduLog): Long

    @Query("DELETE FROM posyandu_logs WHERE id = :id")
    suspend fun deleteLogById(id: Int)
    
    @Query("DELETE FROM posyandu_logs WHERE childId = :childId")
    suspend fun deleteLogsByChildId(childId: Int)
}
