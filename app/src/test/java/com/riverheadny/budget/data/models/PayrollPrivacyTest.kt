package com.riverheadny.budget.data.models

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** What the app holds and shows about Town employees, and how it counts them. The website and the iPhone app do the same. */
class PayrollPrivacyTest {
    private val assets = File("src/main/assets/data")
    private val json = Json { ignoreUnknownKeys = true }
    private val records = json.decodeFromString<PayrollRecordsFile>(File(assets, "payroll/records.json").readText()).records

    @Test
    fun theRecordsHaveNoFileNumbers() {
        val rows = json.parseToJsonElement(File(assets, "payroll/records.json").readText()).jsonObject.getValue("records").jsonArray
        assertTrue(rows.size > 4_000)
        assertTrue(rows.none { "f" in it.jsonObject })
        val people = json.parseToJsonElement(File(assets, "search/payroll.json").readText()).jsonObject.getValue("entries").jsonArray
        assertTrue(people.size > 1_000)
        assertTrue(people.none { "k" in it.jsonObject })
    }

    /** A name the reports write two ways, such as with a new surname, is one person: paid once a year. */
    @Test
    fun aPersonHasOneRowAYear() {
        assertTrue(records.any { it.w != null })
        assertTrue(records.groupBy { it.y to it.person }.values.all { it.size == 1 })
        assertTrue(records.distinctBy { it.person }.size < records.distinctBy { it.n }.size)
        assertEquals(235, SeparationPay.summarise(records).separations)
    }

    /** Overtime once seemed to fall at the end of a career, from ten officers. Seven still worked for the Town. */
    @Test
    fun theOvertimeFindingSaysHowManyOfficersItRestsOn() {
        val found = SeparationPay.endOfCareerOvertime(records)
        assertEquals(EndOfCareerOvertime(left = 23, compared = 3, above = 1), found)
        assertTrue(SeparationPay.overtimeFinding(found).contains("so only three have a full last year to compare. One had more overtime in it than in their average earlier year, and two had less."))
    }

    @Test
    fun anEmployeesResultStartsWithTheTotal() {
        val officer = SearchEntry("payroll", "Example, Officer", "Police Officer · Squad 4 - Police · 2025 gross pay · $6,512 overtime", 178_392.9, "/payroll/?q=Example%2C+Officer&year=all")
        assertEquals("2025 gross pay", officer.contextFor("example"))
        assertEquals("Police Officer · Squad 4 - Police · 2025 gross pay", officer.contextFor("squad 4"))
        assertEquals("2025 gross pay · $6,512 overtime", officer.contextFor("overtime"))
        // Found only by words that run across the total: all of it, so it is plain why it is there.
        assertEquals(officer.context, officer.contextFor("police · 2025"))
        val salary = SearchEntry("salary", "Example, Clerk", "Senior Clerk · CSEA · 2026 authorized salary · $2,000 raise from 2025 (+3.0%)", 68_000.0)
        assertEquals("2026 authorized salary", salary.contextFor("example"))
        val vote = SearchEntry("resolution", "Resolution 2026-1", "Adopts the salary list")
        assertEquals("Adopts the salary list", vote.contextFor("2026-1"))
    }

    /** The app has no list of employees, so someone found by name opens on the website, where each person's years are. */
    @Test
    fun aPersonOpensOnTheWebsite() {
        val someone = SearchEntry("payroll", "Example, Officer", "2025 gross pay", 1.0, "/payroll/?q=Example%2C+Officer&year=all")
        assertEquals(SearchTarget.External("https://rike4545.github.io/Riverhead-NY-Budget-Web-App/payroll/?q=Example%2C+Officer&year=all"), someone.destination())
        assertEquals(SearchTarget.Payroll, someone.copy(target = "/payroll/").destination())
        assertFalse(someone.destination() == SearchTarget.None)
    }
}
