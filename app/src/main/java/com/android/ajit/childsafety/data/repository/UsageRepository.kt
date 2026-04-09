package com.android.ajit.childsafety.data.repository

import com.android.ajit.childsafety.data.local.AppUsageEntity
import com.android.ajit.childsafety.data.local.dao.UsageDao
import com.android.ajit.childsafety.data.model.Category
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppUsageInfo(
    val packageName: String,
    val totalTimeInForegroundMinutes: Long
)

class UsageRepository(private val usageDao: UsageDao) {

    private fun getCurrentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    suspend fun getTodayUsageForCategory(category: Category): List<AppUsageInfo> {
        val today = getCurrentDateString()
        val usages = usageDao.getUsageForCategory(category.id, today)
        
        return usages
            .filter { it.usedSeconds > 0 }
            .map {
                AppUsageInfo(
                    packageName = it.packageName,
                    totalTimeInForegroundMinutes = it.usedSeconds / 60
                )
            }
            .sortedByDescending { it.totalTimeInForegroundMinutes }
    }

    suspend fun getTodayTotalUsageForCategory(category: Category): Long {
        val today = getCurrentDateString()
        val usages = usageDao.getUsageForCategory(category.id, today)
        val totalSeconds = usages.sumOf { it.usedSeconds }
        return totalSeconds / 60
    }
}
