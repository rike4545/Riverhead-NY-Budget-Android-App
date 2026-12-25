package com.riverheadny.budget.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.riverheadny.budget.RiverheadApplication
import com.riverheadny.budget.data.models.AssessmentRollFile
import com.riverheadny.budget.data.models.BudgetStagesFile
import com.riverheadny.budget.data.models.MeetingSchedule
import com.riverheadny.budget.data.models.MeetingSummary
import com.riverheadny.budget.data.models.adopted
import com.riverheadny.budget.data.models.adoptedYears
import com.riverheadny.budget.ui.components.currency
import com.riverheadny.budget.ui.navigation.Routes
import com.riverheadny.budget.ui.screens.civic.votes.formatMeeting
import com.riverheadny.budget.ui.theme.BrandBlue
import com.riverheadny.budget.ui.theme.BrandNavy
import com.riverheadny.budget.ui.theme.CardSurface
import com.riverheadny.budget.ui.theme.MutedText
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

// The two cards that open the website's home page, "Your Town tax in 2027" and "Latest from Town
// Hall", built from the same data files the website reads (budget-stages.json, the 2026
// assessment roll, meetings/index.json and meetings/upcoming.json), so the app and the site give
// a resident the same figures.

/** The roll the typical home comes from, as named in the asset path AssetRepository reads. */
private const val ROLL_YEAR = 2026

// The website's fund colours (web/lib/fund-colors.ts: blue, gold, indigo), light values: this
// app has only a light theme. Each fund is also named beside its swatch, so colour is never the
// only way to tell them apart.
private val SeriesBlue = Color(0xFF2E6FB7)
private val SeriesGold = Color(0xFFB98416)
private val SeriesIndigo = Color(0xFF8158CC)

internal data class TypicalTownTax(
    val year: Int,
    val priorYear: Int,
    val market: Double,
    val assessed: Double,
    val tax: Double,
    val priorTax: Double,
    val generalFund: Double,
    val highway: Double,
    val streetLighting: Double,
) {
    val change: Double get() = tax - priorTax
}

/**
 * The typical home's assessed value, as the website takes it (web/lib/town-tax.ts): the final
 * roll's median one-family market value at its uniform percentage, rounded to $100. floor(x + 0.5)
 * is JavaScript's Math.round for these positive values; kotlin.math.round would send a half to
 * the even neighbour instead.
 */
internal fun typicalAssessed(roll: AssessmentRollFile): Double? {
    val percent = roll.finalRoll.uniformPercent ?: return null
    val median = roll.oneFamilyHomes.median
    if (percent <= 0.0 || median <= 0.0) return null
    return floor(median * (percent / 100.0) / 100.0 + 0.5) * 100.0
}

/**
 * The typical home's Town tax at the newest adopted budget's town-wide rates, and at the adopted
 * rates of the year before, each from that year's own book in budget-stages.json. For 2027
 * against 2026 these are the rates the website uses: 72.487 and 71.598 per $1,000.
 */
internal fun typicalTownTax(stages: BudgetStagesFile, roll: AssessmentRollFile): TypicalTownTax? {
    val year = stages.adoptedYears().lastOrNull() ?: return null
    val now = stages.adopted(year)?.townWide ?: return null
    val before = stages.adopted(year - 1)?.townWide ?: return null
    val funds = now.fundRates ?: return null
    val generalFund = funds["A01"]?.rate ?: return null
    val highway = funds["DA1"]?.rate ?: return null
    val streetLighting = funds["SL1"]?.rate ?: return null
    val assessed = typicalAssessed(roll) ?: return null
    val thousands = assessed / 1000.0
    return TypicalTownTax(
        year = year,
        priorYear = year - 1,
        market = roll.oneFamilyHomes.median,
        assessed = assessed,
        tax = thousands * now.rate,
        priorTax = thousands * before.rate,
        generalFund = thousands * generalFund,
        highway = thousands * highway,
        streetLighting = thousands * streetLighting,
    )
}

/** "Up $41 (1.2%) from 2026, or about $280 a month.", worded as the website words it. */
internal fun changeLine(e: TypicalTownTax): String {
    val pct = if (e.priorTax > 0) " (${String.format(Locale.US, "%.1f", abs(e.change) / e.priorTax * 100)}%)" else ""
    val direction = if (e.change >= 0) "Up" else "Down"
    return "$direction ${currency(abs(e.change))}$pct from ${e.priorYear}, or about ${currency(e.tax / 12)} a month."
}

/** What the vote record says, in words: "58 resolutions, all adopted unanimously". */
internal fun voteSummary(m: MeetingSummary): String {
    val n = "${m.total} resolution${if (m.total == 1) "" else "s"}"
    if (m.total > 0 && m.unanimous == m.total) return "$n, all adopted unanimously"
    val parts = listOfNotNull(
        m.unanimous.takeIf { it > 0 }?.let { "$it unanimous" },
        m.contested.takeIf { it > 0 }?.let { "$it split" },
        m.failed.takeIf { it > 0 }?.let { "$it failed" },
        m.tabled.takeIf { it > 0 }?.let { "$it tabled" },
    )
    return if (parts.isEmpty()) n else "$n: ${parts.joinToString(", ")}"
}

/**
 * The next Board meeting as the home card shows it. [posted] is a meeting the Town has posted,
 * with its time, which the votes screen's Coming up card lists. Otherwise it is a date on the
 * Board's adopted calendar alone: the votes screen does not list it and it has no agenda yet, so
 * the card points to the Town's schedule instead. A date with a posted meeting is never
 * calendar-only, even once that meeting has been held.
 */
internal data class NextMeeting(val text: String, val posted: Boolean)

/** The next meeting on or after `today` (Riverhead's date), or null when no date lies ahead. */
internal fun nextMeeting(schedule: MeetingSchedule, today: LocalDate): NextMeeting? {
    val key = today.toString()
    schedule.meetings.map { it.startDateTime }.filter { it.take(10) >= key }.minOrNull()
        ?.let { return NextMeeting(formatMeeting(it), posted = true) }
    val postedDays = (schedule.meetings + schedule.recent).map { it.startDateTime.take(10) }.toSet()
    return schedule.officialScheduleDates.filter { it >= key && it !in postedDays }.minOrNull()
        ?.let { NextMeeting(formatMeeting(it), posted = false) }
}

/** "2026-12-15" -> "December 15, 2026". */
private fun longDate(iso: String): String = runCatching {
    val d = LocalDate.parse(iso)
    "${d.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${d.dayOfMonth}, ${d.year}"
}.getOrDefault(iso)

@Composable
internal fun TownTaxCard(navController: NavController) {
    val repository = RiverheadApplication.instance.repository
    val estimate by produceState<TypicalTownTax?>(initialValue = null) {
        value = runCatching { typicalTownTax(repository.budgetStages(), repository.assessmentRoll()) }.getOrNull()
    }
    // Nothing to show until both files load; the "What does this mean for my tax bill?" goal
    // below still opens the calculator if either is missing.
    val e = estimate ?: return

    ElevatedCard(
        onClick = { navController.navigate(Routes.TAX_BILL) },
        colors = CardDefaults.elevatedCardColors(containerColor = CardSurface),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("Your Town tax in ${e.year}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            Text(
                "${currency(e.tax)} for a typical home",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = BrandNavy,
            )
            Text(changeLine(e), style = MaterialTheme.typography.bodyMedium)

            Text(
                "Where it goes",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MutedText,
                modifier = Modifier.padding(top = 6.dp),
            )
            SplitBar(listOf(e.generalFund to SeriesBlue, e.highway to SeriesGold, e.streetLighting to SeriesIndigo))
            FundRow("General Fund", e.generalFund, SeriesBlue)
            FundRow("Highway Fund", e.highway, SeriesGold)
            FundRow("Street Lighting", e.streetLighting, SeriesIndigo)

            Text(
                "A typical home is the median one-family home on the Town's $ROLL_YEAR final assessment roll: " +
                    "${currency(e.market)} market value, assessed at ${currency(e.assessed)}. " +
                    "Town taxes only, at the adopted ${e.year} rate. School, county, fire and library taxes " +
                    "are separate lines on your bill. An estimate, not a bill.",
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
            )
            Text("Estimate your own home", color = BrandBlue, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** The three funds' shares of the bill, side by side with 2dp gaps. Drawn only: the rows name them. */
@Composable
private fun SplitBar(parts: List<Pair<Double, Color>>) {
    Row(
        modifier = Modifier.fillMaxWidth().height(12.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        parts.filter { it.first > 0 }.forEach { (amount, color) ->
            Box(
                Modifier
                    .weight(amount.toFloat())
                    .fillMaxHeight()
                    .background(color, RoundedCornerShape(3.dp)),
            )
        }
    }
}

@Composable
private fun FundRow(name: String, amount: Double, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(8.dp))
        Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(currency(amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun TownHallCard(navController: NavController) {
    val repository = RiverheadApplication.instance.repository
    val loaded by produceState<Pair<MeetingSummary?, MeetingSchedule?>?>(initialValue = null) {
        launch { repository.refreshMeetings() }
        // The app's own copies at once, then the website's when they arrive.
        repository.meetingUpdates.collect {
            val latest = runCatching { repository.meetingsIndex().meetings.firstOrNull() }.getOrNull()
            val schedule = runCatching { repository.meetingSchedule() }.getOrNull()
            value = latest to schedule
        }
    }
    val (latest, schedule) = loaded ?: return
    if (latest == null && schedule == null) return
    val uriHandler = LocalUriHandler.current

    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = CardSurface)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Latest from Town Hall", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })

            if (latest != null) {
                val fromMinutes = latest.voteSource == "minutes"
                SubHeading("Latest votes on record")
                Text(
                    "The ${latest.date} ${latest.type.lowercase()}: " +
                        if (fromMinutes) "${voteSummary(latest)}." else "its votes are not in the published minutes yet.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(onClick = { navController.navigate(Routes.meetingDetail(latest.slug)) }) {
                    Text(if (fromMinutes) "See the votes" else "See the meeting")
                }
            }

            if (schedule != null) {
                SubHeading("Next Board meeting")
                val next = nextMeeting(schedule, LocalDate.now(ZoneId.of("America/New_York")))
                if (next != null && next.posted) {
                    Text("${next.text}.", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { navController.navigate(Routes.MEETINGS_LIST) }) {
                        Text("Agenda and timeline")
                    }
                } else {
                    val last = schedule.officialScheduleDates.maxOrNull()
                    Text(
                        if (next != null) {
                            "${next.text}, on the Board's calendar. No agenda is posted yet."
                        } else {
                            "The Town's published schedule lists no meeting after ${last?.let(::longDate) ?: "the last one"} yet."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    schedule.scheduleSource?.url?.let { url ->
                        TextButton(onClick = { uriHandler.openUri(url) }) { Text("The Town's meeting schedule") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubHeading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MutedText,
        modifier = Modifier.padding(top = 6.dp),
    )
}
