package com.siteledger.expenses.data

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index(value = ["projectId"])],
)
data class ExpenseEntity(
    @PrimaryKey
    val id: String,
    val projectId: String,
    val title: String,
    val amountPaise: Long,
    val date: String,
    val category: String,
    val vendor: String,
    val notes: String,
    val createdAt: Long,
)
