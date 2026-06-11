package com.yutong.careerresearchlog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InterviewLogDao {

    @Query("SELECT * FROM interview_logs WHERE companyId = :companyId ORDER BY id DESC")
    fun observeInterviewLogsByCompany(companyId: Long): Flow<List<InterviewLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInterviewLog(log: InterviewLogEntity): Long

    @Query("DELETE FROM interview_logs WHERE id = :id")
    suspend fun deleteInterviewLogById(id: Long)
}