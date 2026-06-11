package com.yutong.careerresearchlog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val position: String,
    val status: String,
    val priority: Int,
    val nextEvent: String
)