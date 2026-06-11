package com.yutong.careerresearchlog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PrepItemDao {

    @Query("SELECT * FROM prep_items WHERE companyId = :companyId ORDER BY isDone ASC, id DESC")
    fun observePrepItemsByCompany(companyId: Long): Flow<List<PrepItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrepItem(item: PrepItemEntity): Long

    @Update
    suspend fun updatePrepItem(item: PrepItemEntity)

    @Query("DELETE FROM prep_items WHERE id = :id")
    suspend fun deletePrepItemById(id: Long)
}