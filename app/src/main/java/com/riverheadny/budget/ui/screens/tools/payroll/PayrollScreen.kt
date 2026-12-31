package com.riverheadny.budget.ui.screens.tools.payroll

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.People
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
import androidx.compose.ui.semantics.Role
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
import com.riverheadny.budget.ui.theme.BrandBlue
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

        LinkCard(ToolLink("What the Town paid each person", "Every employee’s totals by year, on the website. Choose “See details” there for their full Town service.", Icons.Filled.People, "$SITE/payroll/"))

        LoadStateView(state) { summary ->
            val years = summary.yearSummaries.sortedByDescending { it.year }
            years.forEach { year -> YearCard(year) }
        }

        PrivacyNote()
        SeeThroughNyNote()
    }
}

private const val SITE = "https://rike4545.github.io/Riverhead-NY-Budget-Web-App"

/** The website's /payroll/#privacy, in short. */
@Composable
private fun PrivacyNote() {
    SectionTitle("What’s public, and what we leave out")
    ElevatedCard(colors = CardDefaults.elevatedCardColors()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                "New York’s Freedom of Information Law makes a public employee’s name, title and pay public. It also protects personal details. So we show what the Town paid first, and the rest when you choose “See details.” Home addresses, phone numbers, payroll file numbers and anything medical are left out.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    LinkCard(ToolLink("What the law says", "And how to ask for a correction", Icons.Filled.Description, "$SITE/payroll/#privacy"))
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

/** Someone's name and what the Town paid them that year. Their job and overtime open on request, as on the website. */
@Composable
private fun TopEarnerRow(earner: TopEarner) {
    var open by remember(earner.name) { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button) { open = !open }
            .padding(vertical = 6.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(earner.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text(currency(earner.gross), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        Text(if (open) "Hide details" else "See details", color = BrandBlue, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        if (open) {
            Text(earner.title?.takeIf { it.isNotBlank() } ?: "Job not on record", style = MaterialTheme.typography.bodySmall)
            Text("Overtime: ${currency(earner.overtime)}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
