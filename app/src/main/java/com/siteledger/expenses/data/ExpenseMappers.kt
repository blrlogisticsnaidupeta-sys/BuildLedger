package com.siteledger.expenses.data

import com.siteledger.expenses.domain.model.Expense

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    projectId = projectId,
    title = title,
    amountPaise = amountPaise,
    date = date,
    category = category,
    vendor = vendor,
    notes = notes,
    createdAt = createdAt,
)

fun Expense.toEntity() = ExpenseEntity(
    id = id,
    projectId = projectId,
    title = title,
    amountPaise = amountPaise,
    date = date,
    category = category,
    vendor = vendor,
    notes = notes,
    createdAt = createdAt,
)
