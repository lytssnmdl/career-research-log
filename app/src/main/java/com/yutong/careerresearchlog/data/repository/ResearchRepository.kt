package com.yutong.careerresearchlog.data.repository

import com.yutong.careerresearchlog.data.local.ResearchLogDao
import com.yutong.careerresearchlog.data.local.ResearchLogEntity
import kotlinx.coroutines.flow.Flow

class ResearchRepository(
    private val researchLogDao: ResearchLogDao
) {
    fun observeResearchLogs(): Flow<List<ResearchLogEntity>> {
        return researchLogDao.observeResearchLogs()
    }

    suspend fun insertResearchLog(log: ResearchLogEntity): Long {
        return researchLogDao.insertResearchLog(log)
    }

    suspend fun deleteResearchLogById(id: Long) {
        researchLogDao.deleteResearchLogById(id)
    }
}