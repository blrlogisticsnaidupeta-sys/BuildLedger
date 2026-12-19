package com.siteledger.expenses.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siteledger.expenses.domain.model.Expense
import com.siteledger.expenses.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpensesViewModel(private val repository: ExpenseRepository) : ViewModel() {
    val expenses: StateFlow<List<Expense>> = repository.expenses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun save(expense: Expense) {
        viewModelScope.launch { repository.save(expense) }
    }

    fun delete(expense: Expense) {
        viewModelScope.launch { repository.delete(expense) }
    }
}

class ExpensesViewModelFactory(
    private val repository: ExpenseRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ExpensesViewModel::class.java))
        return ExpensesViewModel(repository) as T
    }
}
