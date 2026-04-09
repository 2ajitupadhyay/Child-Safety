package com.android.ajit.childsafety.data.local

import androidx.room.Entity

@Entity(tableName = "app_usage", primaryKeys = ["packageName", "dateString"])
data class AppUsageEntity(
    val packageName: String,
    val categoryId: String,
    val dateString: String, // format: "yyyy-MM-dd"
    val usedSeconds: Long
)
