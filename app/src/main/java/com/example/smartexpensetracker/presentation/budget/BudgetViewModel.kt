
package com.example.smartexpensetracker.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.domain.model.Budget
import com.example.smartexpensetracker.domain.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    val budgets: StateFlow<List<Budget>> =
        budgetRepository.getBudgets()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun addBudget(budget: Budget) {
        viewModelScope.launch {
            try {
                budgetRepository.addBudget(budget)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteBudget(id: Int) {
        viewModelScope.launch {
            try {
                budgetRepository.deleteBudget(id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
