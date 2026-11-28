package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CycleEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {
    @Query("SELECT * FROM cycle_entries ORDER BY startDate DESC")
    fun getAllCycles(): Flow<List<CycleEntry>>

    @Query("SELECT * FROM cycle_entries ORDER BY startDate DESC LIMIT 1")
    fun getLatestCycle(): Flow<CycleEntry?>

    @Query("SELECT * FROM cycle_entries ORDER BY startDate DESC LIMIT 1")
    suspend fun getLatestCycleSync(): CycleEntry?

    @Query("SELECT * FROM cycle_entries WHERE id = :id")
    suspend fun getCycleById(id: Long): CycleEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCycle(cycle: CycleEntry): Long

    @Update
    suspend fun updateCycle(cycle: CycleEntry)

    @Delete
    suspend fun deleteCycle(cycle: CycleEntry)

    @Query("DELETE FROM cycle_entries WHERE id = :id")
    suspend fun deleteCycleById(id: Long)
}
