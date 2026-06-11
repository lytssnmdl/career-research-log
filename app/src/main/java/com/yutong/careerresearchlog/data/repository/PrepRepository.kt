package com.yutong.careerresearchlog.data.repository

import com.yutong.careerresearchlog.data.local.PrepItemDao
import com.yutong.careerresearchlog.data.local.PrepItemEntity
import kotlinx.coroutines.flow.Flow

class PrepRepository(
    private val prepItemDao: PrepItemDao
) {
    fun observePrepItemsByCompany(companyId: Long): Flow<List<PrepItemEntity>> {
        return prepItemDao.observePrepItemsByCompany(companyId)
    }

    suspend fun insertPrepItem(item: PrepItemEntity): Long {
        return prepItemDao.insertPrepItem(item)
    }

    suspend fun updatePrepItem(item: PrepItemEntity) {
        prepItemDao.updatePrepItem(item)
    }

    suspend fun deletePrepItemById(id: Long) {
        prepItemDao.deletePrepItemById(id)
    }
}