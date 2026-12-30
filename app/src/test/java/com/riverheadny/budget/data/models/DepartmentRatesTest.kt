package com.riverheadny.budget.data.models

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import kotlin.math.roundToInt

/** The department screen's 2027 totals against the budget's own lines, and what each comes to a day and a month. */
class DepartmentRatesTest {
    private fun JsonObject.word(key: String) = getValue(key).jsonPrimitive.content

    @Test
    fun everyDepartmentAddsUpToItsBudgetLines() {
        val file = File("src/main/assets/data/budget-2027-preliminary-lines.json").readText()
        val lines = Json.parseToJsonElement(file).jsonObject.getValue("lines").jsonArray.map { it.jsonObject }
            .filter { it.word("kind") == "expenditure" }
        DepartmentBudgetLens.departmentRecords.forEach { record ->
            // "A01-3120", or two functions together: "ES1-8110/8130".
            val fund = record.fundCode.substringBefore("-")
            val functions = record.fundCode.substringAfter("-").split("/")
            val total = lines.filter { it.word("fund") == fund && it.word("account").split("-")[2] in functions }
                .sumOf { it["preliminary"]?.jsonPrimitive?.doubleOrNull ?: 0.0 }
            assertEquals(record.budgetDepartment, total, record.adopted2027 ?: 0.0, 0.5)
        }
    }

    /** The website's department page gives the same two figures for the police. */
    @Test
    fun aDayAndAMonthAreTheYearSpreadEvenly() {
        val police = DepartmentBudgetLens.departmentRecords.first { it.fundCode == "A01-3120" }
        assertEquals(63_682, police.perDay2027?.roundToInt())
        assertEquals(1_937_008, police.perMonth2027?.roundToInt())
    }
}
