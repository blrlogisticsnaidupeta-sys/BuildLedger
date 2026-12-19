package com.siteledger.expenses.domain.model

import java.util.UUID

data class Project(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val site: String,
    val budgetPaise: Long?,
    val status: String,
)
