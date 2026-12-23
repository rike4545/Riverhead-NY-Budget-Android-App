package com.riverheadny.budget.data.models

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlinx.serialization.Serializable

// Who holds each elected Town office, and until when, from the file the website uses
// (web/public/data/office-terms.json), which the daily sync copies. No screen types a term's
// dates, so a new term is entered once.

/** One person's term in one elected office. Days are as the file writes them, "2026-01-01". */
@Serializable
data class OfficeTerm(
    val last: String,
    val name: String,
    val office: String,
    val starts: String,
    val ends: String,
    /** The County has not certified the count yet. */
    val unofficial: Boolean = false,
) {
    /** The day the seat is next on the ballot: the election in the term's last year. */
    val ballotDay: String get() = electionDay(ends.take(4).toInt())
}

@Serializable
data class OfficeTerms(
    /** The day the file was last checked against its sources. */
    val checked: String,
    val terms: List<OfficeTerm>,
) {
    /** The term someone is serving on a day, by a name as a screen writes it ("James M. Wooten"), or null. */
    fun current(name: String, day: String = riverheadToday()): OfficeTerm? =
        terms.firstOrNull { name.endsWith(it.last) && it.starts <= day && day <= it.ends }

    /** A further term someone has already won, before the current one ends. */
    fun next(after: OfficeTerm): OfficeTerm? =
        terms.firstOrNull { it.last == after.last && it.office == after.office && it.starts > after.ends }

    /** When someone's seat is next on the ballot, "2028-11-07", or null for someone not in office. */
    fun nextElection(name: String, day: String = riverheadToday()): String? =
        current(name, day)?.let { (next(it) ?: it).ballotDay }

    /** "Term ends December 31, 2026; re-elected through December 31, 2028", or null for someone not in office. */
    fun endsLine(name: String, day: String = riverheadToday()): String? {
        val term = current(name, day) ?: return null
        val next = next(term) ?: return "Term ends ${longDay(term.ends)}"
        val count = if (next.unofficial) ", on a count the County still marks unofficial" else ""
        return "Term ends ${longDay(term.ends)}; re-elected through ${longDay(next.ends)}$count"
    }
}

/** The Tuesday after the first Monday in November, "2028-11-07". */
internal fun electionDay(year: Int): String =
    LocalDate.of(year, 11, 1).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY)).plusDays(1).toString()

/** Today's date in Riverhead, as the file writes days, so a term does not end early in UTC. */
internal fun riverheadToday(): String = LocalDate.now(ZoneId.of("America/New_York")).toString()

/** "2026-12-31" as "December 31, 2026". */
internal fun longDay(day: String): String =
    LocalDate.parse(day).format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US))
