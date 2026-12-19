package com.siteledger.expenses.data

import com.siteledger.expenses.domain.model.Project

fun ProjectEntity.toDomain() = Project(
    id = id,
    name = name,
    site = site,
    budgetPaise = budgetPaise,
    status = status,
)

fun Project.toEntity() = ProjectEntity(
    id = id,
    name = name,
    site = site,
    budgetPaise = budgetPaise,
    status = status,
)
