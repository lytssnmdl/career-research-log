package com.yutong.careerresearchlog.data.repository

import com.yutong.careerresearchlog.data.local.InterviewLogDao
import com.yutong.careerresearchlog.data.local.InterviewLogEntity
import kotlinx.coroutines.flow.Flow

class InterviewLogRepository(
    private val interviewLogDao: InterviewLogDao
) {
    fun observeInterviewLogsByCompany(companyId: Long): Flow<List<InterviewLogEntity>> {
        return interviewLogDao.observeInterviewLogsByCompany(companyId)
    }

    suspend fun insertInterviewLog(log: InterviewLogEntity): Long {
        return interviewLogDao.insertInterviewLog(log)
    }

    suspend fun deleteInterviewLogById(id: Long) {
        interviewLogDao.deleteInterviewLogById(id)
    }
}