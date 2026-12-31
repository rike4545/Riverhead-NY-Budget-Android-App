package com.riverheadny.budget.data.models

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * A payroll title is the job held that year, from the Town Board's records. The figures by rank count each person once, at the
 * job held longer, and leave out a title carried from another year. The website's overtime and separation pages do the same.
 */
class PayrollTitleSourceTest {
    private fun officer(year: Int, flags: String?, title: String = "Police Officer", longer: String? = null, union: String = "PBA") =
        PayrollRecordRaw(y = year, n = "Example, Officer", t = title, j = longer, u = union, r = 100_000.0, o = 15_000.0, g = 115_000.0, i = flags)

    /** Three years on the payroll and gone before 2025, with no union code. */
    private fun left(title: String, longer: String? = null, payClass: String? = null) =
        (2019..2021).map { PayrollRecordRaw(y = it, n = title, t = title, j = longer, c = payClass, r = 50_000.0, g = if (it == 2021) 80_000.0 else 50_000.0) }

    private val bundled = Json { ignoreUnknownKeys = true }
        .decodeFromString<PayrollRecordsFile>(File("src/main/assets/data/payroll/records.json").readText()).records

    @Test
    fun aTitleCarriedFromAnotherYearIsMarked() {
        assertFalse(officer(2025, null).titleIsCarried)
        assertFalse(officer(2018, "dcT").titleIsCarried)
        assertFalse(officer(2025, "TL").titleIsCarried)
        assertTrue(officer(2021, "dt").titleIsCarried)
        assertTrue(officer(2018, "cTD").departmentIsInferred)
        assertFalse(officer(2018, "cT").departmentIsInferred)
    }

    @Test
    fun someoneWithTwoJobsCountsAtTheOneHeldLonger() {
        val promoted = officer(2025, "TL", "Police Officer; Police Sergeant", longer = "Police Sergeant")
        assertEquals("Police Sergeant", promoted.job)
        assertEquals("Police Officer", officer(2025, null).job)
        val trends = OvertimeStaffing.rankTrends(listOf(officer(2025, null), officer(2025, "T"), officer(2025, "t"), officer(2018, "T"), promoted))
        assertEquals(mapOf("Police Officer" to 2, "Police Sergeant" to 1), trends.associate { it.title to it.latest.headcount })
        // The report's code is the one on file when it was made, so the rank says which unit.
        assertEquals(mapOf("Police Officer" to "PBA", "Police Sergeant" to "SOA"), trends.associate { it.title to it.union })
    }

    @Test
    fun theBundledRanksAreOneJobEach() {
        val trends = OvertimeStaffing.rankTrends(bundled)
        assertTrue(trends.any { it.title == "Police Officer" && it.union == "PBA" })
        assertTrue(trends.none { ';' in it.title })
        assertEquals(trends.size, trends.map { it.title }.distinct().size)
    }

    @Test
    fun officesResidentsElectAreInOneGroup() {
        val group = { people: List<PayrollRecordRaw> -> SeparationPay.summarise(people).byGroup.single().group }
        listOf("Councilwoman", "Town Supervisor", "Town Clerk", "Town Justice", "Assessor, Chairperson", "Receiver of Taxes", "Superintendent of Highways").forEach { assertEquals(it, "ELE", group(left(it))) }
        listOf("Member, Planning Board", "Chair, Zoning Board of Appeals", "Member of Planning Board").forEach { assertEquals(it, "APT", group(left(it))) }
        assertEquals("~appointed", group(left("Chief of Police", payClass = "DEPT HEAD")))
        assertEquals("~unknown", group(left("Assessment Clerk")))
    }
}
