package com.siteledger.expenses.data

import com.siteledger.expenses.domain.model.Project
import com.siteledger.expenses.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomProjectRepository(private val projectDao: ProjectDao) : ProjectRepository {
    override val projects: Flow<List<Project>> = projectDao.observeAll().map { rows ->
        rows.map(ProjectEntity::toDomain)
    }

    override suspend fun save(project: Project) {
        val entity = project.toEntity()
        if (projectDao.update(entity) == 0) projectDao.insert(entity)
    }

    override suspend fun deleteIfEmpty(project: Project): Boolean {
        if (projectDao.countExpenses(project.id) > 0) return false
        projectDao.delete(project.toEntity())
        return true
    }
}
