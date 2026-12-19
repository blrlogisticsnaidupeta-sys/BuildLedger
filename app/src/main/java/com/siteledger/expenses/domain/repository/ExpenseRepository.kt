package com.siteledger.expenses.domain.repository

import com.siteledger.expenses.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    val expenses: Flow<List<Expense>>

    suspend fun save(expense: Expense)

    suspend fun delete(expense: Expense)
}
