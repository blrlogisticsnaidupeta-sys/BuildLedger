package com.siteledger.expenses.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.siteledger.expenses.domain.model.Expense
import com.siteledger.expenses.domain.model.Project
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ExpenseCategories = listOf(
    "Materials",
    "Labour",
    "Subcontractors",
    "Equipment",
    "Transport",
    "Permits & fees",
    "Site overhead",
    "Other",
)

private val ExpenseGreen = Color(0xFF153C32)

@Composable
internal fun ExpensesScreen(
    modifier: Modifier = Modifier,
    projects: List<Project>,
    expenses: List<Expense>,
    onShowProjects: () -> Unit,
    onSaveExpense: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
) {
    var search by rememberSaveable { mutableStateOf("") }
    var projectFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var filterMenuExpanded by remember { mutableStateOf(false) }
    var creatingExpense by rememberSaveable { mutableStateOf(false) }
    var expenseBeingEdited by remember { mutableStateOf<Expense?>(null) }
    var expensePendingDelete by remember { mutableStateOf<Expense?>(null) }

    val selectedProjectName = projects.firstOrNull { it.id == projectFilter }?.name
    val filteredExpenses = expenses.filter { expense ->
        (projectFilter == null || expense.projectId == projectFilter) &&
            listOf(expense.title, expense.vendor, expense.notes, expense.category, projects.firstOrNull { it.id == expense.projectId }?.name.orEmpty())
                .joinToString(" ")
                .contains(search.trim(), ignoreCase = true)
    }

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
                Text("COST REGISTER", style = MaterialTheme.typography.labelMedium, color = ExpenseGreen, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text("Expenses", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Search, filter, and review recorded costs.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = { creatingExpense = true }, enabled = projects.isNotEmpty()) { Text("+ Expense") }
        }

        if (projects.isEmpty()) {
            ExpenseEmptyState(
                title = "Create a project first",
                description = "Expenses need a project so costs stay grouped by construction site.",
                actionLabel = "View projects",
                onAction = onShowProjects,
            )
        } else {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search expenses") },
                singleLine = true,
            )
            Box {
                OutlinedButton(onClick = { filterMenuExpanded = true }) {
                    Text(selectedProjectName ?: "All projects")
                }
                DropdownMenu(
                    expanded = filterMenuExpanded,
                    onDismissRequest = { filterMenuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("All projects") },
                        onClick = {
                            projectFilter = null
                            filterMenuExpanded = false
                        },
                    )
                    projects.forEach { project ->
                        DropdownMenuItem(
                            text = { Text(project.name) },
                            onClick = {
                                projectFilter = project.id
                                filterMenuExpanded = false
                            },
                        )
                    }
                }
            }

            if (filteredExpenses.isEmpty()) {
                ExpenseEmptyState(
                    title = if (expenses.isEmpty()) "No expenses to show" else "No matching expenses",
                    description = if (expenses.isEmpty()) "Add a cost to this register when a project expense comes in." else "Try a different search or project filter.",
                    actionLabel = if (expenses.isEmpty()) "Add expense" else null,
                    onAction = if (expenses.isEmpty()) ({ creatingExpense = true }) else null,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${filteredExpenses.size} ${if (filteredExpenses.size == 1) "expense" else "expenses"}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(formatExpenseRupees(filteredExpenses.sumOf { it.amountPaise }), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ExpenseGreen)
                }
                filteredExpenses.forEach { expense ->
                    ExpenseCard(
                        expense = expense,
                        projectName = projects.firstOrNull { it.id == expense.projectId }?.name.orEmpty(),
                        onEdit = { expenseBeingEdited = expense },
                        onDelete = { expensePendingDelete = expense },
                    )
                }
            }
        }
    }

    if (creatingExpense || expenseBeingEdited != null) {
        ExpenseEditorDialog(
            expense = expenseBeingEdited,
            projects = projects,
            onDismiss = {
                creatingExpense = false
                expenseBeingEdited = null
            },
            onSave = onSaveExpense,
        )
    }

    expensePendingDelete?.let { expense ->
        AlertDialog(
            onDismissRequest = { expensePendingDelete = null },
            title = { Text("Delete expense?") },
            text = { Text("${expense.title} will be removed from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteExpense(expense)
                    expensePendingDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { expensePendingDelete = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ExpenseCard(
    expense: Expense,
    projectName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(expense.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        listOf(projectName, expense.category, displayExpenseDate(expense.date)).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(formatExpenseRupees(expense.amountPaise), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ExpenseGreen)
            }
            if (expense.vendor.isNotBlank() || expense.notes.isNotBlank()) {
                HorizontalDivider(color = Color(0xFFE7EAE7))
                if (expense.vendor.isNotBlank()) Text("Payee: ${expense.vendor}", style = MaterialTheme.typography.bodySmall)
                if (expense.notes.isNotBlank()) Text(expense.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun ExpenseEditorDialog(
    expense: Expense?,
    projects: List<Project>,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit,
) {
    val firstProjectId = projects.firstOrNull()?.id
    var projectId by rememberSaveable(expense?.id, firstProjectId) {
        mutableStateOf(expense?.projectId ?: firstProjectId.orEmpty())
    }
    var title by rememberSaveable(expense?.id) { mutableStateOf(expense?.title.orEmpty()) }
    var amount by rememberSaveable(expense?.id) {
        mutableStateOf(expense?.amountPaise?.let { BigDecimal.valueOf(it, 2).stripTrailingZeros().toPlainString() }.orEmpty())
    }
    var date by rememberSaveable(expense?.id) { mutableStateOf(expense?.date ?: LocalDate.now().toString()) }
    var category by rememberSaveable(expense?.id) { mutableStateOf(expense?.category ?: ExpenseCategories.first()) }
    var vendor by rememberSaveable(expense?.id) { mutableStateOf(expense?.vendor.orEmpty()) }
    var notes by rememberSaveable(expense?.id) { mutableStateOf(expense?.notes.orEmpty()) }
    var projectMenuExpanded by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (expense == null) "New expense" else "Edit expense") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box {
                    OutlinedButton(onClick = { projectMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Project: ${projects.firstOrNull { it.id == projectId }?.name ?: "Select project"}")
                    }
                    DropdownMenu(expanded = projectMenuExpanded, onDismissRequest = { projectMenuExpanded = false }) {
                        projects.forEach { project ->
                            DropdownMenuItem(
                                text = { Text(project.name) },
                                onClick = {
                                    projectId = project.id
                                    projectMenuExpanded = false
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Expense description") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { if (it.length <= 20) amount = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Amount (₹)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { if (it.length <= 10) date = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                )
                Box {
                    OutlinedButton(onClick = { categoryMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Category: $category")
                    }
                    DropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }) {
                        ExpenseCategories.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    categoryMenuExpanded = false
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = vendor,
                    onValueChange = { if (it.length <= 120) vendor = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Vendor or payee (optional)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 500) notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Notes (optional)") },
                    minLines = 2,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cleanTitle = title.trim()
                val cleanAmount = amount.trim()
                val cleanDate = runCatching { LocalDate.parse(date.trim()).toString() }.getOrNull()
                val amountPaise = parseExpenseAmount(cleanAmount)
                when {
                    projectId.isEmpty() -> error = "Select a project."
                    cleanTitle.isEmpty() -> error = "Enter an expense description."
                    amountPaise == null || amountPaise <= 0L -> error = "Enter an amount greater than zero with up to two decimal places."
                    cleanDate == null -> error = "Enter a valid date in YYYY-MM-DD format."
                    else -> {
                        onSave(
                            Expense(
                                id = expense?.id ?: java.util.UUID.randomUUID().toString(),
                                projectId = projectId,
                                title = cleanTitle,
                                amountPaise = amountPaise,
                                date = cleanDate,
                                category = category,
                                vendor = vendor.trim(),
                                notes = notes.trim(),
                                createdAt = expense?.createdAt ?: System.currentTimeMillis(),
                            ),
                        )
                        onDismiss()
                    }
                }
            }) { Text("Save expense") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun ExpenseEmptyState(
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
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFFE9F0EB)) {
                Text("₹", modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp), color = ExpenseGreen, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (actionLabel != null && onAction != null) Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}

internal fun formatExpenseRupees(paise: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("en").setRegion("IN").build()).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }
    return formatter.format(BigDecimal.valueOf(paise, 2))
}

internal fun displayExpenseDate(isoDate: String): String =
    runCatching { LocalDate.parse(isoDate).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.Builder().setLanguage("en").setRegion("IN").build())) }
        .getOrDefault(isoDate)

private fun parseExpenseAmount(value: String): Long? {
    if (!value.matches(Regex("^\\d{1,10}(\\.\\d{1,2})?$"))) return null
    val parts = value.split('.')
    val whole = parts[0].toLongOrNull() ?: return null
    val fraction = (parts.getOrNull(1) ?: "").padEnd(2, '0').toLongOrNull() ?: 0L
    return whole * 100 + fraction
}
