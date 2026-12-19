package com.siteledger.expenses.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [ProjectEntity::class, ExpenseEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class SiteLedgerDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun expenseDao(): ExpenseDao

}
