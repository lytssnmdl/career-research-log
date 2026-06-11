package com.yutong.careerresearchlog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "research_logs")
data class ResearchLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val category: String,
    val title: String,
    val content: String,
    val progress: Int
)