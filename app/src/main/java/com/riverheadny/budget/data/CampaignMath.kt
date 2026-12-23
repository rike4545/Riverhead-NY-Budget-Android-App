package com.riverheadny.budget.data

import com.riverheadny.budget.data.models.Committee
import com.riverheadny.budget.data.models.ContributionRow
import com.riverheadny.budget.data.models.ReportScheduleRow

/*
 * The two rules a committee's totals turn on, the same as the website's
 * (etl/build_campaign_totals.py) and the iPhone app's.
 */

private val reportOrder = listOf(
    "January Periodic", "32-Day Pre-Primary", "11-Day Pre-Primary", "10-Day Post-Primary",
    "July Periodic", "32-Day Pre-General", "11-Day Pre-General", "27-Day Post-General",
)

/** Where a report falls in the order committees file them. One not listed (Off Cycle, a special election's) sorts after the July Periodic. */
private fun reportRank(row: ReportScheduleRow): Double {
    val position = reportOrder.indexOf(row.filing_desc)
    return (row.election_year?.toDoubleOrNull() ?: 0.0) * 100 + if (position >= 0) position.toDouble() else 4.5
}

/** What was still owed in the latest report, and that report's name. */
data class OwedBalance(val amount: Double, val report: String)

/**
 * Every report repeats the loans and bills still open, so what is owed is Schedule N in the latest
 * report alone. Adding a year's reports together counts the same loan once for each of them.
 */
fun owedAtLatestReport(rows: List<ReportScheduleRow>): OwedBalance? {
    val latest = rows.filter { it.filing_desc != null }.maxByOrNull(::reportRank) ?: return null
    val amount = rows
        .filter { it.filing_sched_abbrev == "N" && reportRank(it) == reportRank(latest) }
        .sumOf { it.still_owed?.toDoubleOrNull() ?: 0.0 }
    return OwedBalance(amount, "${latest.election_year.orEmpty()} ${latest.filing_desc.orEmpty()}")
}

private fun nameKey(name: String) = name.lowercase().filter { it.isLetterOrDigit() }

/** Schedule G money that moved in from the member's own other or earlier committee: moved, not newly raised. */
fun ownTransfers(rows: List<ContributionRow>, committees: List<Committee>): Double {
    val own = committees.map { nameKey(it.name) }.toSet()
    return rows
        .filter { it.filing_sched_abbrev == "G" && nameKey(it.senderName()) in own }
        .sumOf { it.org_amt?.toDoubleOrNull() ?: 0.0 }
}

private fun ContributionRow.senderName(): String =
    flng_ent_name ?: listOfNotNull(flng_ent_first_name, flng_ent_middle_name, flng_ent_last_name).joinToString(" ")
