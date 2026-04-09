package com.android.ajit.childsafety.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.android.ajit.childsafety.data.local.CategoryPolicyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PolicyDao {
    @Query("SELECT * FROM category_policy")
    fun getAllPolicies(): Flow<List<CategoryPolicyEntity>>

    @Query("SELECT * FROM category_policy WHERE categoryId = :categoryId")
    suspend fun getPolicyById(categoryId: String): CategoryPolicyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPolicy(policy: CategoryPolicyEntity)
}
