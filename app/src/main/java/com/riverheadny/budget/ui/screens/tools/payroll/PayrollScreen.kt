package com.riverheadny.budget.ui.screens.tools.payroll

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.riverheadny.budget.data.models.OvertimeStaffing
import com.riverheadny.budget.data.models.PayrollYearSummary
import com.riverheadny.budget.data.models.TopEarner
import com.riverheadny.budget.ui.components.HeroCard
import com.riverheadny.budget.ui.components.LinkCard
import com.riverheadny.budget.ui.components.LoadStateView
import com.riverheadny.budget.ui.components.MetricRow
import com.riverheadny.budget.ui.components.PageColumn
import com.riverheadny.budget.ui.components.SectionTitle
import com.riverheadny.budget.ui.components.ToolLink
import com.riverheadny.budget.ui.components.currency
import com.riverheadny.budget.ui.theme.MutedText

@Composable
fun PayrollScreen(viewModel: PayrollViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()

    PageColumn {
        HeroCard(
            eyebrow = "Tools",
            title = "Payroll Explorer",
            body = "What the Town paid its employees each year, from its own payroll reports: real pay, not budgeted salary lines.",
        )

        LoadStateView(state) { summary ->
            val years = summary.yearSummaries.sortedByDescending { it.year }
            years.forEach { year -> YearCard(year) }
        }

        SeeThroughNyNote()
    }
}

/** The same note as the website's /payroll/#seethroughny. Link only: no figure of SeeThroughNY's is copied. */
@Composable
private fun SeeThroughNyNote() {
    SectionTitle("Another place to look up public pay")
    ElevatedCard(colors = CardDefaults.elevatedCardColors()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("SeeThroughNY has only part of a town’s payroll", fontWeight = FontWeight.SemiBold)
            Text(
                "SeeThroughNY, run by the Empire Center, is a public search of government pay across New York. Its town figures come from the State retirement system, so they count only pay that goes toward a State pension. By its own notes, it leaves out anyone who retired during the year and retirees who came back to work. Most part-time and seasonal staff choose whether to join the retirement system, so some of them may be missing too. Its year runs from April through March.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                "It helps when you want a year before 2018, another town or a school district. The records in this app come from the Town itself and are more complete.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    LinkCard(ToolLink("Search town pay on SeeThroughNY", "Towns across New York, 2009 onward", Icons.Filled.Search, "https://www.seethroughny.net/payrolls/towns"))
    LinkCard(ToolLink("SeeThroughNY’s notes on town pay", "Where its figures come from and who is left out", Icons.Filled.Description, "https://www.seethroughny.net/data-notes/municipal/"))
}

@Composable
private fun YearCard(year: PayrollYearSummary) {
    var expanded by remember { mutableStateOf(false) }
    ElevatedCard(onClick = { expanded = !expanded }, colors = CardDefaults.elevatedCardColors()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(year.year.toString(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                Text("${year.headcount} employees", color = Color.DarkGray, style = MaterialTheme.typography.bodySmall)
            }
            MetricRow("Total gross", currency(year.totalGross))
            MetricRow("Total overtime", currency(year.totalOvertime))
            MetricRow("Average gross", currency(year.avgGross))
            MetricRow("Median gross", currency(year.medianGross))

            if (expanded) {
                Text("Top earners", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                year.topEarners.take(10).forEach { TopEarnerRow(it) }
                Text(
                    if (year.year < OvertimeStaffing.TITLE_DATA_FROM) {
                        "The Town’s payroll report has no job titles for this year. These are the jobs held that year, from the Town Board’s own records. Two titles mean the person changed jobs during it."
                    } else {
                        "These are the jobs held that year. The payroll report gives the title on file when the Town made it, so the Town Board’s records come first. Two titles mean the person changed jobs during it."
                    },
                    color = MutedText,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            } else {
                Text("Tap to see top earners", color = MutedText, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun TopEarnerRow(earner: TopEarner) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.weight(1f)) {
            Text(earner.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            earner.title?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = MutedText)
            }
        }
        Text(currency(earner.gross), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
