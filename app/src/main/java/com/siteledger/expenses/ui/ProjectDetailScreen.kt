package com.siteledger.expenses.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.siteledger.expenses.domain.model.Expense
import com.siteledger.expenses.domain.model.Project
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val DetailGreen = Color(0xFF153C32)

@Composable
internal fun ProjectDetailScreen(
    modifier: Modifier = Modifier,
    project: Project,
    expenses: List<Expense>,
    onBack: () -> Unit,
) {
    val sortedExpenses = expenses.sortedWith(compareByDescending<Expense> { it.date }.thenByDescending { it.createdAt })
    val spent = expenses.sumOf { it.amountPaise }
    val budget = project.budgetPaise
    val remaining = budget?.minus(spent)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Text("‹  All projects")
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("PROJECT LEDGER", style = MaterialTheme.typography.labelMedium, color = DetailGreen, fontWeight = FontWeight.Bold)
            Text(project.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                listOf(project.site.ifBlank { "No location added" }, project.status).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DetailGreen),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("TOTAL SPENT", style = MaterialTheme.typography.labelMedium, color = Color(0xFFC8D9D0))
                Text(formatExpenseRupees(spent), style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Bold)
                HorizontalDivider(color = Color(0xFF557568))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ProjectMetric("Budget", budget?.let(::formatDetailRupees) ?: "Not set")
                    ProjectMetric("${if (remaining != null && remaining < 0) "Over budget" else "Remaining"}", remaining?.let(::formatExpenseRupees) ?: "—")
                }
                if (budget != null && budget > 0L) {
                    LinearProgressIndicator(
                        progress = { (spent.toDouble() / budget).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFB8D7BE),
                        trackColor = Color(0xFF557568),
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Expenses", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("${expenses.size} · ${formatExpenseRupees(spent)}", style = MaterialTheme.typography.labelLarge, color = DetailGreen, fontWeight = FontWeight.SemiBold)
        }

        if (sortedExpenses.isEmpty()) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("No expenses yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Expenses assigned to this project will appear here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            sortedExpenses.forEachIndexed { index, expense ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(expense.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    listOf(expense.category, displayExpenseDate(expense.date), expense.vendor.takeIf(String::isNotBlank)).filterNotNull().joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(formatExpenseRupees(expense.amountPaise), style = MaterialTheme.typography.titleMedium, color = DetailGreen, fontWeight = FontWeight.Bold)
                        }
                        if (expense.notes.isNotBlank()) Text(expense.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFC8D9D0))
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatDetailRupees(paise: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("en").setRegion("IN").build()).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }
    return formatter.format(BigDecimal.valueOf(paise, 2))
}
