package com.riverheadny.budget.data.models

import kotlinx.serialization.Serializable

/** One of a member's committees, or their own candidate filing, by its number on the State Board of Elections' list. */
data class Committee(val name: String, val filerId: String)

/** Static Town Board roster — grades are informal and hardcoded, matching iOS. A member's committees are every one they have had for a Town race, as on the website. Terms and next elections come from office-terms.json (OfficeTerms.kt). */
data class ScorecardMember(
    val name: String,
    val role: String,
    val grade: String,
    val superlative: String,
    val committees: List<Committee>,
    /** Official Town headshot, same source iOS uses. */
    val photoUrl: String? = null,
) {
    val filerIds: List<String> get() = committees.map { it.filerId }
}

val currentCouncilMembers = listOf(
    ScorecardMember(
        "Honorable Jerome Halpin", "Riverhead Town Supervisor", "B-", "The Budget Referee",
        listOf(Committee("Friends of Jerry Halpin", "506796")),
        "https://www.townofriverheadny.gov/ImageRepository/Document?documentID=3086",
    ),
    ScorecardMember(
        "Kenneth Rothwell", "Councilman", "C+", "The Process Hawk",
        listOf(Committee("Friends of Ken Rothwell", "154927"), Committee("Ken Rothwell Supervisor filing", "154926")),
        "https://www.townofriverheadny.gov/ImageRepository/Document?documentID=186",
    ),
    ScorecardMember(
        "Joann Waski", "Councilwoman", "B-", "The Community Anchor",
        listOf(Committee("Friends of Joann Waski", "320293")),
        "https://www.townofriverheadny.gov/ImageRepository/Document?documentID=195",
    ),
    ScorecardMember(
        "Robert \"Bob\" Kern", "Councilman", "C", "The Detail Driver",
        listOf(Committee("Friends of Robert Kern", "527501"), Committee("Friends of Bob Kern", "154941")),
        "https://www.townofriverheadny.gov/ImageRepository/Document?documentID=3106",
    ),
    ScorecardMember(
        "Denise Merrifield", "Councilwoman", "C", "The Community Listener",
        // Two committees share this name: a new one, and the one from the 2023 race.
        listOf(Committee("Committee to Elect Denise Merrifield", "602664"), Committee("Committee to Elect Denise Merrifield", "319756")),
        "https://www.townofriverheadny.gov/ImageRepository/Document?documentID=193",
    ),
)

// Socrata returns every field as a JSON string, matching NY BOE's raw schema.
@Serializable
data class RaisedRow(
    val filer_id: String,
    val total_raised: String? = null,
    val last_reported: String? = null,
)

@Serializable
data class ContributionRow(
    val filer_id: String,
    val filing_sched_abbrev: String? = null,
    val cntrbr_type_desc: String? = null,
    val flng_ent_name: String? = null,
    val flng_ent_first_name: String? = null,
    val flng_ent_middle_name: String? = null,
    val flng_ent_last_name: String? = null,
    val org_amt: String? = null,
    val sched_date: String? = null,
)

@Serializable
data class ContributorTypeRow(
    val filer_id: String,
    val election_year: String? = null,
    val cntrbr_type_desc: String? = null,
    val amount: String? = null,
    val row_count: String? = null,
)

@Serializable
data class LoanTotalRow(
    val filer_id: String,
    val amount: String? = null,
)

/** One committee's report and schedule. Every report is listed, so a latest one with nothing owed reads as nothing. */
@Serializable
data class ReportScheduleRow(
    val filer_id: String,
    val election_year: String? = null,
    val filing_desc: String? = null,
    val filing_sched_abbrev: String? = null,
    /** What is still owed, on Schedule N rows. */
    val still_owed: String? = null,
)

data class TopContribution(
    val donorName: String,
    val amount: Double,
    val date: String?,
)

data class ContributorTypeAmount(
    val type: String,
    val amount: Double,
    val donorCount: Int,
)

/** One cycle's donation summary — either the current election cycle or everything before it. */
data class CycleBreakdown(
    val label: String,
    val raised: Double,
    val donorCount: Int,
    val avgDonationPerDonor: Double?,
    val typeBreakdown: List<ContributorTypeAmount>,
)

// Socrata row for the employee-donor cross-reference query — needs election_year and
// filing_desc alongside the donor name fields, unlike ContributionRow used elsewhere.
@Serializable
data class IndividualContributionRow(
    val filer_id: String,
    val election_year: String? = null,
    val filing_desc: String? = null,
    val flng_ent_first_name: String? = null,
    val flng_ent_last_name: String? = null,
    val org_amt: String? = null,
    val sched_date: String? = null,
)

/** A Town payroll employee whose name matches an individual campaign donor. Disclosure context,
 * not an accusation — modest personal donations from Town employees to sitting or former
 * officials are common and legal. Matched by name only. */
data class EmployeeDonorMatch(
    val employeeName: String,
    val department: String?,
    val title: String?,
    val mostRecentPayrollYear: Int,
    val officialName: String,
    val committeeName: String,
    val electionYear: String,
    val filingDesc: String,
    val amount: Double,
    val date: String?,
)

data class ScorecardResult(
    val member: ScorecardMember,
    val lifetimeRaisedTotal: Double?,
    val lastReported: String?,
    val currentCycle: CycleBreakdown,
    val petrocelliContributions: List<TopContribution>,
    val scottPointeContributions: List<TopContribution>,
    val loansReceivedTotal: Double?,
    val outstandingLoanBalance: Double?,
    /** The report the balance is read from, e.g. "2026 27-Day Post-General". */
    val outstandingLoanReport: String?,
    val daysUntilElection: Long?,
    /** Direct contributions by calendar/election year, most recent first, excluding the current cycle. */
    val historicalByYear: List<CycleBreakdown>,
)
