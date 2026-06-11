package com.yutong.careerresearchlog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ResearchLogDao {

    @Query("SELECT * FROM research_logs ORDER BY id DESC")
    fun observeResearchLogs(): Flow<List<ResearchLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResearchLog(log: ResearchLogEntity): Long

    @Query("DELETE FROM research_logs WHERE id = :id")
    suspend fun deleteResearchLogById(id: Long)
}