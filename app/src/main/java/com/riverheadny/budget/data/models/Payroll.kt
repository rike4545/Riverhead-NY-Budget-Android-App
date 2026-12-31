package com.riverheadny.budget.data.models

import kotlinx.serialization.Serializable

// Matches web/public/data/payroll/summary.json
// (byUnion/byDepartment/overtimeLeaders/turnover/tenureKnown/hasDepartments are present in the
// source file but unused by this screen; ignoreUnknownKeys means they're simply skipped.)
@Serializable
data class PayrollSummary(
    val years: List<Int> = emptyList(),
    val yearSummaries: List<PayrollYearSummary> = emptyList(),
)

@Serializable
data class PayrollYearSummary(
    val year: Int,
    val headcount: Int = 0,
    val totalGross: Double = 0.0,
    val totalRegular: Double = 0.0,
    val totalOvertime: Double = 0.0,
    val avgGross: Double = 0.0,
    val medianGross: Double = 0.0,
    val maxGross: Double = 0.0,
    val avgTenureYears: Double? = null,
    val topEarners: List<TopEarner> = emptyList(),
)

@Serializable
data class TopEarner(
    val name: String,
    val title: String? = null,
    val department: String? = null,
    val gross: Double = 0.0,
    val overtime: Double = 0.0,
)

// Matches web/public/data/payroll/records.json — full per-employee-per-year rows (name in
// "Last, First Middle" form), used for the employee-donor name cross-reference. Only the fields
// needed for that match are declared; the pay figures are unused here so they're skipped.
@Serializable
data class PayrollRecordsFile(
    val count: Int = 0,
    val records: List<PayrollRecordRaw> = emptyList(),
)

@Serializable
data class PayrollRecordRaw(
    val y: Int,
    val n: String,
    val d: String? = null,
    /** The job held that year. Two, joined by "; ", when the person changed jobs during it. */
    val t: String? = null,
    /** The one of two jobs held longer that year, where [t] has two. */
    val j: String? = null,
    /** The payroll report's own title, where it is another job: it gives the one on file when the Town made the report. */
    val x: String? = null,
    /** The person's later name, on a year whose report writes it another way: an earlier surname, or no middle initial. */
    val w: String? = null,
    /** Pay class, e.g. "PBA 8-40". Names the bargaining unit in many cases. */
    val c: String? = null,
    /** Union / group code: PBA, SOA, CSE, NON, ELE, APT, CON. */
    val u: String? = null,
    /** Regular (base) earnings. */
    val r: Double = 0.0,
    /** Overtime earnings. */
    val o: Double = 0.0,
    /** Gross pay. */
    val g: Double = 0.0,
    /**
     * Which of this row's descriptive fields are not the payroll report's own:
     * "d" department, "t" title, "c" pay class, "u" union.
     *
     * The report has no titles before 2022, and from 2022 it gives the title on
     * file when it was made. Upper case ("T", "D") is from the Town Board's
     * records of the year: the January salary list, the resolutions named in
     * [q], or both ("L"). Lower case is carried from the same person's other
     * years, where the record supports it, so a promotion is never written into
     * an earlier year.
     */
    val i: String? = null,
    /** The resolutions a title comes from ("2018-522"), when it is not only the January salary list. */
    val q: String? = null,
) {
    /**
     * Who the row is about, whichever way the year's report writes the name. Anything that follows someone from year to year
     * goes by this, so a new surname isn't one person leaving and another being hired.
     */
    val person: String get() = w ?: n

    /** The one job to count this person under for the year. */
    val job: String get() = (j ?: t)?.trim().orEmpty()

    /** Carried from another year, so not known to be the job held in this one. */
    val titleIsCarried: Boolean get() = i?.contains('t') == true
    val departmentIsInferred: Boolean get() = i?.contains("d", ignoreCase = true) == true
}
