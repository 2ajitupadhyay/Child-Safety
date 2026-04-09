package com.android.ajit.childsafety.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "category_policy")
data class CategoryPolicyEntity(
    @PrimaryKey
    val categoryId: String,
    val timeLimitMinutes: Int // Daily limit in minutes
)
