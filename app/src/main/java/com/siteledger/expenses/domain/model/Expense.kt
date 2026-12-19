package com.siteledger.expenses.domain.model

import java.util.UUID

data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val title: String,
    val amountPaise: Long,
    val date: String,
    val category: String,
    val vendor: String,
    val notes: String,
    val createdAt: Long,
)
