package com.siteledger.expenses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.siteledger.expenses.domain.model.Expense
import com.siteledger.expenses.domain.model.Project
import com.siteledger.expenses.ui.ExpensesScreen
import com.siteledger.expenses.ui.ProjectDetailScreen
import com.siteledger.expenses.ui.ExpensesViewModel
import com.siteledger.expenses.ui.ExpensesViewModelFactory
import com.siteledger.expenses.ui.formatExpenseRupees
import com.siteledger.expenses.ui.ProjectsViewModel
import com.siteledger.expenses.ui.ProjectsViewModelFactory
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val LedgerGreen = Color(0xFF153C32)
private val LedgerBackground = Color(0xFFF6F7F5)
private val ProjectStatuses = listOf("Active", "On hold", "Completed")

private enum class LedgerTab(val label: String, val symbol: String) {
    Overview("Overview", "▦"),
    Projects("Projects", "▤"),
    Expenses("Expenses", "▧"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SiteLedgerTheme {
                SiteLedgerApp()
            }
        }
    }
}

@Composable
private fun SiteLedgerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = LedgerGreen,
            background = LedgerBackground,
            surface = Color.White,
        ),
        content = content,
    )
}

@Composable
private fun SiteLedgerApp() {
    val application = LocalContext.current.applicationContext as SiteLedgerApplication
    val projectsViewModel: ProjectsViewModel = viewModel(
        factory = ProjectsViewModelFactory(application.projectRepository),
    )
    val expensesViewModel: ExpensesViewModel = viewModel(
        factory = ExpensesViewModelFactory(application.expenseRepository),
    )
    val projects by projectsViewModel.projects.collectAsStateWithLifecycle()
    val expenses by expensesViewModel.expenses.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(LedgerTab.Overview.name) }
    var projectBeingEdited by remember { mutableStateOf<Project?>(null) }
    var isCreatingProject by rememberSaveable { mutableStateOf(false) }
    var projectPendingDelete by remember { mutableStateOf<Project?>(null) }
    var projectDeleteBlocked by remember { mutableStateOf<Project?>(null) }
    var projectDetailsId by rememberSaveable { mutableStateOf<String?>(null) }
    val currentTab = LedgerTab.valueOf(selectedTab)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Scaffold(
            topBar = { SiteLedgerTopBar() },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    LedgerTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = { selectedTab = tab.name },
                            icon = { Text(text = tab.symbol, fontSize = 19.sp) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { contentPadding ->
            when (currentTab) {
                LedgerTab.Overview -> OverviewScreen(
                    modifier = Modifier.padding(contentPadding),
                    projects = projects,
                    expenses = expenses,
                    onShowProjects = { selectedTab = LedgerTab.Projects.name },
                    onShowExpenses = { selectedTab = LedgerTab.Expenses.name },
                    onAddProject = { isCreatingProject = true },
                    onOpenProject = { project ->
                        projectDetailsId = project.id
                        selectedTab = LedgerTab.Projects.name
                    },
                )
                LedgerTab.Projects -> {
                    val focusedProject = projects.firstOrNull { it.id == projectDetailsId }
                    if (focusedProject == null) {
                        projectDetailsId = null
                        ProjectsScreen(
                            modifier = Modifier.padding(contentPadding),
                            projects = projects,
                            onAddProject = { isCreatingProject = true },
                            onEditProject = { projectBeingEdited = it },
                            onDeleteProject = { projectPendingDelete = it },
                            onOpenProject = { projectDetailsId = it.id },
                        )
                    } else {
                        ProjectDetailScreen(
                            modifier = Modifier.padding(contentPadding),
                            project = focusedProject,
                            expenses = expenses.filter { it.projectId == focusedProject.id },
                            onBack = { projectDetailsId = null },
                        )
                    }
                }
                LedgerTab.Expenses -> ExpensesScreen(
                    modifier = Modifier.padding(contentPadding),
                    projects = projects,
                    expenses = expenses,
                    onShowProjects = { selectedTab = LedgerTab.Projects.name },
                    onSaveExpense = expensesViewModel::save,
                    onDeleteExpense = expensesViewModel::delete,
                )
            }
        }
    }

    if (isCreatingProject || projectBeingEdited != null) {
        ProjectEditorDialog(
            project = projectBeingEdited,
            onDismiss = {
                isCreatingProject = false
                projectBeingEdited = null
            },
            onSave = { projectsViewModel.save(it) },
        )
    }

    projectPendingDelete?.let { project ->
        AlertDialog(
            onDismissRequest = { projectPendingDelete = null },
            title = { Text("Delete project?") },
            text = { Text("${project.name} will be removed from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    projectsViewModel.delete(project) { deleted ->
                        projectPendingDelete = null
                        if (!deleted) projectDeleteBlocked = project
                    }
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { projectPendingDelete = null }) { Text("Cancel") }
            },
        )
    }

    projectDeleteBlocked?.let { project ->
        AlertDialog(
            onDismissRequest = { projectDeleteBlocked = null },
            title = { Text("Project has expenses") },
            text = { Text("Move or delete the expenses in ${project.name} before deleting this project.") },
            confirmButton = { TextButton(onClick = { projectDeleteBlocked = null }) { Text("OK") } },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SiteLedgerTopBar() {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Site", fontWeight = FontWeight.Bold, color = LedgerGreen)
                Text("Ledger", fontWeight = FontWeight.Bold, color = Color(0xFF6B8F71))
            }
        },
        actions = {
            Row(
                modifier = Modifier.padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(8.dp),
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF6B8F71),
                    content = {},
                )
                Text(
                    text = "On device",
                    modifier = Modifier.padding(start = 7.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
    )
}

@Composable
private fun OverviewScreen(
    modifier: Modifier = Modifier,
    projects: List<Project>,
    expenses: List<Expense>,
    onShowProjects: () -> Unit,
    onShowExpenses: () -> Unit,
    onAddProject: () -> Unit,
    onOpenProject: (Project) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "CONSTRUCTION FINANCE",
                style = MaterialTheme.typography.labelMedium,
                color = LedgerGreen,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp,
            )
            Text("Overview", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                "Track spending across your construction projects.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        PortfolioSummaryCard(projects, expenses)

        SectionHeading(title = "Projects", actionLabel = "All projects", onAction = onShowProjects)
        if (projects.isEmpty()) {
            EmptyStateCard(
                symbol = "▤",
                title = "Create your first project",
                description = "Add a construction site to start recording its costs.",
                actionLabel = "New project",
                onAction = onAddProject,
            )
        } else {
            projects.take(3).forEach { project ->
                ProjectSummaryCard(project = project, onClick = { onOpenProject(project) })
            }
        }

        SectionHeading(title = "Recent expenses", actionLabel = "All expenses", onAction = onShowExpenses)
        if (expenses.isEmpty()) {
            EmptyStateCard(
                symbol = "₹",
                title = "No expenses to show",
                description = "Recorded expenses will appear here.",
            )
        } else {
            expenses.take(5).forEach { expense ->
                RecentExpenseCard(
                    expense = expense,
                    projectName = projects.firstOrNull { it.id == expense.projectId }?.name.orEmpty(),
                )
            }
        }
    }
}

@Composable
private fun PortfolioSummaryCard(projects: List<Project>, expenses: List<Expense>) {
    val budgetedProjects = projects.filter { it.budgetPaise != null }
    val totalBudget = budgetedProjects.sumOf { it.budgetPaise ?: 0L }
    val budgetedProjectIds = budgetedProjects.mapTo(mutableSetOf()) { it.id }
    val totalSpent = expenses.sumOf { it.amountPaise }
    val budgetedSpent = expenses.filter { it.projectId in budgetedProjectIds }.sumOf { it.amountPaise }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = LedgerGreen),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "TOTAL RECORDED SPEND",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFC8D9D0),
                    letterSpacing = 1.sp,
                )
                Text(
                    formatExpenseRupees(totalSpent),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            HorizontalDivider(color = Color(0xFF557568))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryMetric("Active projects", projects.count { it.status == "Active" }.toString(), Modifier.weight(1f))
                SummaryMetric("Project budgets", if (budgetedProjects.isEmpty()) "—" else formatRupees(totalBudget), Modifier.weight(1f))
                SummaryMetric("Budget balance", if (budgetedProjects.isEmpty()) "—" else formatExpenseRupees(totalBudget - budgetedSpent), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFC8D9D0))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}

@Composable
private fun RecentExpenseCard(expense: Expense, projectName: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(expense.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    listOf(projectName, expense.category, com.siteledger.expenses.ui.displayExpenseDate(expense.date)).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(formatExpenseRupees(expense.amountPaise), style = MaterialTheme.typography.titleSmall, color = LedgerGreen, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel, color = LedgerGreen) }
        }
    }
}

@Composable
private fun EmptyStateCard(
    symbol: String,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFE9F0EB),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(symbol, color = LedgerGreen, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (actionLabel != null && onAction != null) {
                Button(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}

@Composable
private fun ProjectsScreen(
    modifier: Modifier = Modifier,
    projects: List<Project>,
    onAddProject: () -> Unit,
    onEditProject: (Project) -> Unit,
    onDeleteProject: (Project) -> Unit,
    onOpenProject: (Project) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("CONSTRUCTION SITES", style = MaterialTheme.typography.labelMedium, color = LedgerGreen, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text("Projects", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("${projects.size} ${if (projects.size == 1) "project" else "projects"}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = onAddProject) { Text("+ New") }
        }

        if (projects.isEmpty()) {
            EmptyStateCard(
                symbol = "▤",
                title = "No projects yet",
                description = "Create a project to group its construction expenses.",
                actionLabel = "New project",
                onAction = onAddProject,
            )
        } else {
            projects.forEach { project ->
                ProjectCard(
                    project = project,
                    onEdit = { onEditProject(project) },
                    onDelete = { onDeleteProject(project) },
                    onOpen = { onOpenProject(project) },
                )
            }
        }
    }
}

@Composable
private fun ProjectSummaryCard(project: Project, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(project.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    listOf(project.site, project.status).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = project.budgetPaise?.let(::formatRupees) ?: "No budget",
                style = MaterialTheme.typography.labelLarge,
                color = LedgerGreen,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ProjectCard(
    project: Project,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(project.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        project.site.ifBlank { "Project ledger" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFE9F0EB),
                ) {
                    Text(
                        text = project.status,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = LedgerGreen,
                    )
                }
            }
            HorizontalDivider(color = Color(0xFFE7EAE7))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("PROJECT BUDGET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.8.sp)
                    Text(
                        project.budgetPaise?.let(::formatRupees) ?: "No budget set",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Row {
                    TextButton(onClick = onOpen) { Text("Details") }
                    TextButton(onClick = onEdit) { Text("Edit") }
                    TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

@Composable
private fun ProjectEditorDialog(
    project: Project?,
    onDismiss: () -> Unit,
    onSave: (Project) -> Unit,
) {
    var name by rememberSaveable(project?.id) { mutableStateOf(project?.name.orEmpty()) }
    var site by rememberSaveable(project?.id) { mutableStateOf(project?.site.orEmpty()) }
    var budget by rememberSaveable(project?.id) {
        mutableStateOf(project?.budgetPaise?.let { BigDecimal.valueOf(it, 2).stripTrailingZeros().toPlainString() }.orEmpty())
    }
    var status by rememberSaveable(project?.id) { mutableStateOf(project?.status ?: ProjectStatuses.first()) }
    var statusMenuExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (project == null) "New project" else "Edit project") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 100) name = it },
                    label = { Text("Project name") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = site,
                    onValueChange = { if (it.length <= 120) site = it },
                    label = { Text("Site or location") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = budget,
                    onValueChange = { if (it.length <= 20) budget = it },
                    label = { Text("Budget (₹, optional)") },
                    singleLine = true,
                )
                androidx.compose.foundation.layout.Box {
                    OutlinedButton(onClick = { statusMenuExpanded = true }) {
                        Text("Status: $status")
                    }
                    DropdownMenu(
                        expanded = statusMenuExpanded,
                        onDismissRequest = { statusMenuExpanded = false },
                    ) {
                        ProjectStatuses.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    status = option
                                    statusMenuExpanded = false
                                },
                            )
                        }
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cleanName = name.trim()
                val cleanBudget = budget.trim()
                if (cleanName.isEmpty()) {
                    error = "Enter a project name."
                } else if (cleanBudget.isNotEmpty() && !cleanBudget.matches(Regex("^\\d{1,10}(\\.\\d{1,2})?$"))) {
                    error = "Enter a budget with up to two decimal places."
                } else {
                    val budgetPaise = cleanBudget.takeIf(String::isNotEmpty)?.let { value ->
                        val parts = value.split('.')
                        parts[0].toLong() * 100 + (parts.getOrNull(1) ?: "").padEnd(2, '0').toLongOrNull().orZero()
                    }
                    onSave(
                        Project(
                            id = project?.id ?: java.util.UUID.randomUUID().toString(),
                            name = cleanName,
                            site = site.trim(),
                            budgetPaise = budgetPaise,
                            status = status,
                        ),
                    )
                    onDismiss()
                }
            }) { Text("Save project") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

private fun Long?.orZero(): Long = this ?: 0L

private fun formatRupees(paise: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("en").setRegion("IN").build()).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }
    return formatter.format(BigDecimal.valueOf(paise, 2))
}

