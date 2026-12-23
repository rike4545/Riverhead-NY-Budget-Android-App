package com.riverheadny.budget.data.models

/**
 * The unofficial result of the November 3, 2026 Town Supervisor race, from the Suffolk County
 * Board of Elections' results page, as on the website (web/lib/election-results-2026.ts). It is
 * not certified: replace it with the certified count when the Board publishes one.
 */
object SupervisorResult2026 {
    data class Row(val name: String, val lines: String, val votes: Int, val percent: String)

    const val AS_OF = "November 4, 2026, 12:24 AM"
    val rows = listOf(
        Row("Jerry Halpin", "Democratic 6,587 + Taxpayers First 192", 6_779, "52.40%"),
        Row("Ken Rothwell", "Republican 5,264 + Conservative 888", 6_152, "47.55%"),
        Row("Write-in", "", 7, "0.05%"),
    )
    const val TOTAL = 12_938
    const val MARGIN = 627
    const val STATUS =
        "The County still marked this count unofficial on December 22: its results data, re-published December 8, shows no change since election night. The Board of Elections certifies the final count."
    /** Suffolk County Board of Elections, 2026 General Election results. */
    const val SOURCE_URL = "https://app.enhancedvoting.com/results/public/suffolk-county-ny/elections/GE2026_20261028145605"
}
