package com.riverheadny.budget.data.models

import kotlinx.serialization.Serializable

/** Static Town Board roster — grades are informal and hardcoded, matching iOS. Filer IDs are real NY BOE COMMCAND filer IDs. */
data class ScorecardMember(
    val name: String,
    val role: String,
    val grade: String,
    val superlative: String,
    val committeeName: String,
    val filerId: String,
    /** ISO yyyy-MM-dd, matches web's campaign-finance.json nextElection field. */
    val nextElection: String,
    /** Official Town headshot, same source iOS uses. */
    val photoUrl: String? = null,
)

val currentCouncilMembers = listOf(
    ScorecardMember(
        "Honorable Jerome Halpin", "Riverhead Town Supervisor", "B-", "The Budget Referee",
        "Friends of Jerry Halpin", "506796", "2026-11-03",
        "https://www.townofriverheadny.gov/ImageRepository/Document?documentID=3086",
    ),
    // Rothwell ran for Supervisor on Nov 3, 2026 and trailed Halpin 6,779 to 6,152 in the
    // County's unofficial count; he conceded at the Nov 5 Town Board meeting. His council
    // seat runs through Dec 31, 2028, so its next election is Nov 7, 2028.
    ScorecardMember(
        "Kenneth Rothwell", "Councilman", "C+", "The Process Hawk",
        "Friends of Ken Rothwell", "154927", "2028-11-07",
        "https://www.townofriverheadny.gov/ImageRepository/Document?documentID=186",
    ),
    ScorecardMember(
        "Joann Waski", "Councilwoman", "B-", "The Community Anchor",
        "Friends of Joann Waski", "320293", "2027-11-02",
        "https://www.townofriverheadny.gov/ImageRepository/Document?documentID=195",
    ),
    ScorecardMember(
        "Robert \"Bob\" Kern", "Councilman", "C", "The Detail Driver",
        "Friends of Robert Kern", "527501", "2028-11-07",
        "https://www.townofriverheadny.gov/ImageRepository/Document?documentID=3106",
    ),
    ScorecardMember(
        "Denise Merrifield", "Councilwoman", "C", "The Community Listener",
        "Committee to Elect Denise Merrifield", "319756", "2027-11-02",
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

@Serializable
data class OutstandingLoanRow(
    val filer_id: String,
    val election_year: String? = null,
    val amount: String? = null,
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
    val outstandingLoanYear: String?,
    val daysUntilElection: Long?,
    /** Direct contributions by calendar/election year, most recent first, excluding the current cycle. */
    val historicalByYear: List<CycleBreakdown>,
)
