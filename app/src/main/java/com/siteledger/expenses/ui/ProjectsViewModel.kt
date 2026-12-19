package com.siteledger.expenses.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siteledger.expenses.domain.model.Project
import com.siteledger.expenses.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProjectsViewModel(private val repository: ProjectRepository) : ViewModel() {
    val projects: StateFlow<List<Project>> = repository.projects.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun save(project: Project) {
        viewModelScope.launch { repository.save(project) }
    }

    fun delete(project: Project, onResult: (Boolean) -> Unit) {
        viewModelScope.launch { onResult(repository.deleteIfEmpty(project)) }
    }
}

class ProjectsViewModelFactory(
    private val repository: ProjectRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ProjectsViewModel::class.java))
        return ProjectsViewModel(repository) as T
    }
}
