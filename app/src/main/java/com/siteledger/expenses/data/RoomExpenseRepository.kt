package com.siteledger.expenses.data

import com.siteledger.expenses.domain.model.Expense
import com.siteledger.expenses.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomExpenseRepository(private val expenseDao: ExpenseDao) : ExpenseRepository {
    override val expenses: Flow<List<Expense>> = expenseDao.observeAll().map { rows ->
        rows.map(ExpenseEntity::toDomain)
    }

    override suspend fun save(expense: Expense) {
        val entity = expense.toEntity()
        if (expenseDao.update(entity) == 0) expenseDao.insert(entity)
    }

    override suspend fun delete(expense: Expense) = expenseDao.delete(expense.toEntity())
}
