package com.android.ajit.childsafety.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.android.ajit.childsafety.data.local.CategoryPolicyEntity
import com.android.ajit.childsafety.data.repository.PolicyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val policyRepository: PolicyRepository
) : ViewModel() {

    val allPolicies = policyRepository.allPolicies

    fun saveLimit(categoryId: String, limitMinutes: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            policyRepository.savePolicy(CategoryPolicyEntity(categoryId, limitMinutes))
        }
    }
}

class SettingsViewModelFactory(
    private val policyRepository: PolicyRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SettingsViewModel(policyRepository) as T
    }
}
