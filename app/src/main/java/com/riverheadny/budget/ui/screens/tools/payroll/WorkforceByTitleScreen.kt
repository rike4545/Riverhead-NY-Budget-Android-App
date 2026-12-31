package com.riverheadny.budget.ui.screens.tools.payroll

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.riverheadny.budget.ui.components.HeroCard
import com.riverheadny.budget.ui.components.PageColumn
import com.riverheadny.budget.ui.theme.BrandNavy
import com.riverheadny.budget.ui.theme.CardSurface
import com.riverheadny.budget.ui.theme.MutedText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// How many employees hold each civil-service title, and how it changes year to
// year (2022 onward). Reads the shared titles-by-year.json asset (same data as
// the web "Workforce by Title" view).
@Serializable
private data class Wage(
    val n: Int = 0,
    val hrMin: Double? = null,
    val hrMax: Double? = null,
    val annMin: Int? = null,
    val annMax: Int? = null,
    // Present only where the resolution prints an annual salary and leaves the
    // hourly column blank: the annual bracketed between the two CSEA workweeks.
    val hrBasisLow: Int? = null,
    val hrBasisHigh: Int? = null,
    val hrLowLabel: String? = null,
    val hrHighLabel: String? = null,
    val hrDerivedMin: Double? = null,
    val hrDerivedMax: Double? = null,
)

@Serializable
private data class TitleRow(
    val title: String,
    val counts: Map<String, Int> = emptyMap(),
    val latest: Int = 0,
    val delta: Int = 0,
    val wage2026: Wage? = null,
)

private fun wageLine(w: Wage): String {
    val parts = mutableListOf<String>()
    if (w.hrMin != null && w.hrMax != null) {
        parts += if (w.hrMin == w.hrMax) "$%.4f/hr".format(w.hrMin)
        else "$%.4f–$%.4f/hr".format(w.hrMin, w.hrMax)
    }
    if (w.annMin != null && w.annMax != null) {
        parts += if (w.annMin == w.annMax) "$%,d/yr".format(w.annMin)
        else "$%,d–$%,d/yr".format(w.annMin, w.annMax)
    }
    return if (parts.isEmpty()) "" else "2026 authorized rate · " + parts.joinToString(" · ")
}

// The computed hourly bracket for titles the Town publishes only an annual
// salary for — kept out of wageLine so it never reads as a Board-authorized rate.
private fun derivedWageLine(w: Wage): String {
    if (w.hrMin != null || w.hrDerivedMin == null || w.hrDerivedMax == null) return ""
    if (w.hrLowLabel == null || w.hrHighLabel == null) return ""
    return "≈ $%.4f/hr on %s to $%.4f/hr on %s — computed by this app, not a published rate"
        .format(w.hrDerivedMin, w.hrLowLabel, w.hrDerivedMax, w.hrHighLabel)
}

@Serializable
private data class TitlesFile(
    val years: List<Int> = emptyList(),
    val note: String = "",
    val titles: List<TitleRow> = emptyList(),
)

private val titlesJson = Json { ignoreUnknownKeys = true }

private fun loadTitles(context: Context): TitlesFile = try {
    val text = context.assets.open("data/payroll/titles-by-year.json").bufferedReader().use { it.readText() }
    titlesJson.decodeFromString<TitlesFile>(text)
} catch (e: Exception) {
    TitlesFile()
}

private enum class TitleSort(val label: String) {
    LATEST("Most now"), GAIN("Biggest ↑"), DROP("Biggest ↓"), NAME("A–Z")
}

@Composable
fun WorkforceByTitleScreen() {
    val context = LocalContext.current
    val data = remember { loadTitles(context) }
    val years = data.years
    val latestYear = years.lastOrNull()?.toString() ?: ""

    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(TitleSort.LATEST) }

    val rows = remember(query, sort, data) {
        val q = query.trim().lowercase()
        data.titles.asSequence()
            .filter { q.isEmpty() || it.title.lowercase().contains(q) }
            .sortedWith(
                when (sort) {
                    TitleSort.LATEST -> compareByDescending<TitleRow> { it.latest }.thenBy { it.title }
                    TitleSort.GAIN -> compareByDescending { it.delta }
                    TitleSort.DROP -> compareBy { it.delta }
                    TitleSort.NAME -> compareBy { it.title }
                }
            )
            .toList()
    }

    PageColumn {
        HeroCard(
            eyebrow = "People & Pay",
            title = "Workforce by Title",
            body = "How many people hold each job title, and how each title's headcount has changed. The Town’s payroll reports give titles from 2022; seasonal roles (lifeguards, recreation aides) run high in summer.",
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search a title (e.g., Police Officer)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            TitleSort.values().forEach { s ->
                FilterChip(selected = sort == s, onClick = { sort = s }, label = { Text(s.label, style = MaterialTheme.typography.labelMedium) })
            }
        }

        Text("${rows.size} of ${data.titles.size} titles", color = MutedText, style = MaterialTheme.typography.labelMedium)

        rows.forEach { t -> TitleCard(t, years, latestYear) }

        if (data.note.isNotEmpty()) {
            Text(data.note, color = MutedText, style = MaterialTheme.typography.labelSmall)
        }
        Text(
            "The teal line is what the Board's January 2026 salary resolutions actually print. Those rosters have " +
                "an ANNUAL SALARY column and an HOURLY column, but the Town fills the hourly one in only for " +
                "part-time staff and for the Water District — the one department that publishes both. For every " +
                "other full-time title no hourly rate is published, so the grey ≈ line brackets it: the annual " +
                "over 2,088 hours (a 40-hour week) to over 1,827 hours (a 35-hour week). Those are the two regular " +
                "workweeks in the CSEA agreement on Riverhead's 261-workday year, and all 16 of the Water " +
                "District's published rates land on exactly one or the other. The Town pays biweekly, but the rate " +
                "is struck on that 261-day year, not on 26 × 80 hours. Police Officers and Detectives are bracketed " +
                "on their own contract: the PBA agreement sets an eight-hour tour and a duty chart of 238 work days " +
                "a year, or 260 during an officer's first 30 months. The rosters don't say which schedule each " +
                "title is on — that's why it's a range, and why it's arithmetic by this app rather than a rate the " +
                "Board voted on. No hourly figure at all is shown for elected officials, board members (paid a " +
                "stipend, not a wage), or sergeants and above, a separate Superior Officers unit whose duty chart " +
                "we don't hold.",
            color = MutedText,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun TitleCard(t: TitleRow, years: List<Int>, latestYear: String) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardSurface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(t.title, fontWeight = FontWeight.Bold, color = BrandNavy, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f).padding(end = 8.dp))
                val (c, bg) = when {
                    t.delta > 0 -> Color(0xFF15803D) to Color(0xFFDCFCE7)
                    t.delta < 0 -> Color(0xFFB91C1C) to Color(0xFFFEE2E2)
                    else -> MutedText to Color(0xFFF1F5F9)
                }
                Text(
                    if (t.delta > 0) "▲ +${t.delta}" else if (t.delta < 0) "▼ ${-t.delta}" else "no change",
                    color = c, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.background(bg, RoundedCornerShape(999.dp)).padding(horizontal = 9.dp, vertical = 3.dp),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                years.forEach { y ->
                    val v = t.counts[y.toString()] ?: 0
                    val isLatest = y.toString() == latestYear
                    Column {
                        Text(y.toString(), color = MutedText, style = MaterialTheme.typography.labelSmall)
                        Text(
                            if (v > 0) v.toString() else "—",
                            color = if (v > 0) BrandNavy else MutedText,
                            fontWeight = if (isLatest) FontWeight.Black else FontWeight.Normal,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
            t.wage2026?.let { w ->
                val line = wageLine(w)
                if (line.isNotEmpty()) {
                    Text(line, color = Color(0xFF0F766E), style = MaterialTheme.typography.labelMedium)
                }
                val derived = derivedWageLine(w)
                if (derived.isNotEmpty()) {
                    Text(derived, color = MutedText, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
