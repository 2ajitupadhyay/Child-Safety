package com.android.ajit.childsafety.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.android.ajit.childsafety.data.local.AppUsageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageDao {
    @Query("SELECT * FROM app_usage WHERE dateString = :dateString")
    fun getUsageForDate(dateString: String): Flow<List<AppUsageEntity>>
    
    @Query("SELECT * FROM app_usage WHERE categoryId = :categoryId AND dateString = :dateString")
    suspend fun getUsageForCategory(categoryId: String, dateString: String): List<AppUsageEntity>

    @Query("SELECT * FROM app_usage WHERE packageName = :packageName AND dateString = :dateString")
    suspend fun getUsageForPackage(packageName: String, dateString: String): AppUsageEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUsage(usage: AppUsageEntity): Long

    @Query("UPDATE app_usage SET usedSeconds = usedSeconds + :extraSeconds WHERE packageName = :packageName AND dateString = :dateString")
    suspend fun incrementUsage(packageName: String, dateString: String, extraSeconds: Long): Int
}
