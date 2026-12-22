package com.riverheadny.budget.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Matches web/public/data/assessment-roll-2026.json: town-wide totals from the 2026 assessment
// rolls, synced from the web repo through its shared-data manifest. The home screen reads two
// figures from it, the final roll's uniform percentage and the one-family homes' median market
// value, to name the same typical home the website's home page and /tax-bill/ use.
@Serializable
data class AssessmentRollFile(
    @SerialName("final") val finalRoll: AssessmentRollTotals = AssessmentRollTotals(),
    val oneFamilyHomes: OneFamilyHomes = OneFamilyHomes(),
)

@Serializable
data class AssessmentRollTotals(
    val title: String? = null,
    /** The percent of market value the roll assesses at: 7.73 on the 2026 final roll. */
    val uniformPercent: Double? = null,
)

@Serializable
data class OneFamilyHomes(
    val count: Int = 0,
    /** The median market value of a one-family home, in dollars. */
    val median: Double = 0.0,
)
