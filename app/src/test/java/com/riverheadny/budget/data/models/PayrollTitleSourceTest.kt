package com.riverheadny.budget.data.models

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A title the Town's own payroll report didn't give is flagged in either case, and the overtime-by-rank figures leave it out. */
class PayrollTitleSourceTest {
    private fun officer(year: Int, flags: String?, resolution: String? = null) =
        PayrollRecordRaw(y = year, n = "Example, Officer", t = "Police Officer", u = "PBA", r = 100_000.0, o = 15_000.0, g = 115_000.0, i = flags, q = resolution)

    @Test
    fun titlesFromResolutionsAndOtherYearsAreFlagged() {
        assertFalse(officer(2025, null).titleIsInferred)
        assertFalse(officer(2025, "h").titleIsInferred)
        assertTrue(officer(2018, "dcT").titleIsInferred)
        assertTrue(officer(2018, "T", "2018-522").titleIsInferred)
        assertTrue(officer(2021, "dt").titleIsInferred)
        assertTrue(officer(2018, "cTD").departmentIsInferred)
        assertFalse(officer(2018, "cT").departmentIsInferred)
    }

    @Test
    fun rankFiguresCountOnlyReportedTitles() {
        val trends = OvertimeStaffing.rankTrends(listOf(officer(2025, null), officer(2025, "T", "2025-9"), officer(2025, "t"), officer(2018, "T")))
        assertTrue(trends.single().years.single().let { it.year == 2025 && it.headcount == 1 })
    }
}
