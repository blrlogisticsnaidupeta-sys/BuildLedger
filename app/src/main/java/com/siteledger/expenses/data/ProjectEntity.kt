package com.siteledger.expenses.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val site: String,
    val budgetPaise: Long?,
    val status: String,
)
