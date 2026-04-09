package com.android.ajit.childsafety.data.repository

import com.android.ajit.childsafety.data.local.CategoryPolicyEntity
import com.android.ajit.childsafety.data.local.dao.PolicyDao
import kotlinx.coroutines.flow.Flow

class PolicyRepository(private val policyDao: PolicyDao) {
    
    val allPolicies: Flow<List<CategoryPolicyEntity>> = policyDao.getAllPolicies()

    suspend fun getPolicyById(categoryId: String): CategoryPolicyEntity? {
        return policyDao.getPolicyById(categoryId)
    }

    suspend fun savePolicy(policy: CategoryPolicyEntity) {
        policyDao.insertPolicy(policy)
    }
}
