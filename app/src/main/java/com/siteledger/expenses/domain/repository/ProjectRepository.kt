package com.siteledger.expenses.domain.repository

import com.siteledger.expenses.domain.model.Project
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    val projects: Flow<List<Project>>

    suspend fun save(project: Project)

    suspend fun deleteIfEmpty(project: Project): Boolean
}
