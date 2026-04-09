package com.android.ajit.childsafety.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.android.ajit.childsafety.data.model.Category
import com.android.ajit.childsafety.data.repository.PolicyRepository
import com.android.ajit.childsafety.data.repository.UsageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CategoryUsageInfo(
    val category: Category,
    val usedMinutes: Long,
    val limitMinutes: Int? // null if not set
)

class DashboardViewModel(
    private val usageRepository: UsageRepository,
    private val policyRepository: PolicyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<List<CategoryUsageInfo>>(emptyList())
    val uiState: StateFlow<List<CategoryUsageInfo>> = _uiState

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch(Dispatchers.IO) {
            val infos = Category.predefinedCategories.map { category ->
                val used = usageRepository.getTodayTotalUsageForCategory(category)
                val policy = policyRepository.getPolicyById(category.id)
                CategoryUsageInfo(
                    category = category,
                    usedMinutes = used,
                    limitMinutes = policy?.timeLimitMinutes
                )
            }
            _uiState.value = infos
        }
    }
}

class DashboardViewModelFactory(
    private val usageRepository: UsageRepository,
    private val policyRepository: PolicyRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DashboardViewModel(usageRepository, policyRepository) as T
    }
}
