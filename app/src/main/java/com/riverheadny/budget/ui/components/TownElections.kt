package com.riverheadny.budget.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.riverheadny.budget.RiverheadApplication
import com.riverheadny.budget.data.models.OfficeTerms
import com.riverheadny.budget.data.models.SupervisorResult2026
import com.riverheadny.budget.ui.theme.BrandNavy
import com.riverheadny.budget.ui.theme.CardSurface
import com.riverheadny.budget.ui.theme.MutedText

/** Who holds each office, once the file has loaded. Null if it can't be read, and a screen then leaves the term out. */
@Composable
fun rememberOfficeTerms(): OfficeTerms? {
    val terms by produceState<OfficeTerms?>(initialValue = null) {
        value = runCatching { RiverheadApplication.instance.repository.officeTerms() }.getOrNull()
    }
    return terms
}

/** The unofficial count of the November 3, 2026 Supervisor race, with its source and how final it is. */
@Composable
fun SupervisorResultCard() {
    val uriHandler = LocalUriHandler.current
    val result = SupervisorResult2026

    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = CardSurface), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Unofficial result: Town Supervisor, November 3, 2026",
                fontWeight = FontWeight.Bold,
                color = BrandNavy,
                modifier = Modifier.semantics { heading() },
            )
            result.rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(row.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        if (row.lines.isNotEmpty()) Text(row.lines, style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                    Text("${"%,d".format(row.votes)} (${row.percent})", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Text(
                "${"%,d".format(result.TOTAL)} votes in the race. Halpin leads by ${result.MARGIN} votes, for a two-year term from January 1, 2027.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text("As of ${result.AS_OF}. ${result.STATUS}", style = MaterialTheme.typography.bodySmall, color = MutedText)
            TextButton(onClick = { uriHandler.openUri(result.SOURCE_URL) }, contentPadding = PaddingValues(vertical = 8.dp)) { Text("See the County’s results") }
        }
    }
}
