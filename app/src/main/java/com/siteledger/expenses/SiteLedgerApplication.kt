package com.siteledger.expenses

import android.app.Application
import androidx.room3.Room
import com.siteledger.expenses.data.RoomExpenseRepository
import com.siteledger.expenses.data.RoomProjectRepository
import com.siteledger.expenses.data.SiteLedgerDatabase
import com.siteledger.expenses.domain.repository.ExpenseRepository
import com.siteledger.expenses.domain.repository.ProjectRepository

class SiteLedgerApplication : Application() {
    lateinit var projectRepository: ProjectRepository
        private set
    lateinit var expenseRepository: ExpenseRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = Room.databaseBuilder(
            applicationContext,
            SiteLedgerDatabase::class.java,
            "siteledger.db",
        ).fallbackToDestructiveMigration().build()
        projectRepository = RoomProjectRepository(database.projectDao())
        expenseRepository = RoomExpenseRepository(database.expenseDao())
    }
}
