package com.riverheadny.budget.data.models

/**
 * Is a police rank staffed by overtime rather than by headcount?
 *
 * THE THRESHOLD THAT DOESN'T WORK
 * The intuitive test — flag anyone whose overtime exceeds 1.5x their base
 * salary — finds nobody in Riverhead. Not one sworn officer in any year
 * 2018-2025 comes close; the single highest individual ratio on record is about
 * 97% of base, and only a dozen records have ever passed even half of base. A
 * test that never fires is broken, not conservative, so it is still computed and
 * reported precisely so the screen can say out loud that the Town does NOT have
 * a runaway-individual overtime problem.
 *
 * THE SIGNAL THAT IS THERE
 * Overtime is paid at 1.5x, so a rank's overtime dollars divided by 1.5 and then
 * by its average base give the number of full positions' worth of straight-time
 * hours that overtime represents. A rank running a full position or more, year
 * after year, is a rank being staffed by premium rather than by headcount.
 *
 * PROVENANCE
 * Rank figures go by the rank held that year, from the Town Board's records, and
 * someone promoted during it counts at the rank held longer. A title carried
 * from another year is left out: it would let a since-promoted officer's rank
 * absorb overtime earned at a lower one. The report's union code is the one on
 * file when the Town made the report, so it only says who is a sworn officer.
 * The rank says which unit: the PBA is police officers and detectives, and the
 * Superior Officers are sergeants and up.
 *
 * Mirrors web/lib/overtime-staffing.ts.
 */

data class RankYear(
    val year: Int,
    val union: String,
    val title: String,
    val headcount: Int,
    val totalBase: Double,
    val totalOvertime: Double,
) {
    val avgBase: Double get() = if (headcount > 0) totalBase / headcount else 0.0
    val otShareOfBase: Double get() = if (totalBase > 0) totalOvertime / totalBase else 0.0

    /** Full positions' worth of straight-time hours the overtime represents. */
    val fteCovered: Double
        get() = if (avgBase > 0) totalOvertime / OvertimeStaffing.OT_PREMIUM / avgBase else 0.0
}

data class RankTrend(
    val union: String,
    val title: String,
    val years: List<RankYear>,
) {
    val latest: RankYear get() = years.last()
    val meanFte: Double get() = years.map { it.fteCovered }.average()

    /** Ran a full position or more in most years on record — not a one-off spike. */
    val persistent: Boolean get() = years.count { it.fteCovered >= 1.0 } > years.size / 2.0
}

data class IndividualRatioCheck(
    val threshold: Double,
    val recordsChecked: Int,
    val countOverThreshold: Int,
    val countOverHalfBase: Int,
    val highestRatio: Double,
    val highestRatioYear: Int,
    val highestRatioTitle: String,
)

object OvertimeStaffing {

    /** FLSA / contract overtime premium: overtime hours cost 1.5x straight time. */
    const val OT_PREMIUM = 1.5

    /** The payroll report gives titles from 2022. */
    const val TITLE_DATA_FROM = 2022

    const val INDIVIDUAL_RATIO_THRESHOLD = 1.5

    val SWORN_UNIONS = setOf("PBA", "SOA")

    /** Only rank Riverhead hires into externally; the rest are promotional. */
    const val ENTRY_RANK_TITLE = "Police Officer"

    private val PBA_RANKS = setOf("Police Officer", "Detective", "Police Officer P/T Seasonal", "Detective P/T Seasonal")

    fun unitOf(rank: String): String = if (rank in PBA_RANKS) "PBA" else "SOA"

    fun rankTrends(records: List<PayrollRecordRaw>): List<RankTrend> {
        val buckets = LinkedHashMap<String, MutableList<PayrollRecordRaw>>()
        records.forEach { r ->
            val title = r.job
            if (r.y < TITLE_DATA_FROM) return@forEach
            if (r.u !in SWORN_UNIONS) return@forEach
            if (r.r <= 0 || title.isEmpty()) return@forEach
            if (r.titleIsCarried) return@forEach
            buckets.getOrPut("${r.y}|$title") { mutableListOf() }.add(r)
        }

        val rankYears = buckets.values.map { rows ->
            val first = rows.first()
            RankYear(
                year = first.y,
                union = unitOf(first.job),
                title = first.job,
                headcount = rows.size,
                totalBase = rows.sumOf { it.r },
                totalOvertime = rows.sumOf { it.o },
            )
        }

        val latestYear = rankYears.maxOfOrNull { it.year } ?: return emptyList()

        return rankYears
            .groupBy { it.union to it.title }
            .mapNotNull { (key, years) ->
                val sorted = years.sortedBy { it.year }
                if (sorted.last().year != latestYear) return@mapNotNull null
                RankTrend(key.first, key.second, sorted)
            }
            .sortedByDescending { it.latest.fteCovered }
    }

    /** Ranks worth costing a post out: a full position in the latest year, sustained. */
    fun flaggedRanks(trends: List<RankTrend>): List<RankTrend> =
        trends.filter { it.latest.fteCovered >= 1.0 && it.persistent }

    /**
     * The individual 1.5x test, reported because it finds nothing. Uses every
     * sworn year on record, not just the title years.
     */
    fun individualCheck(records: List<PayrollRecordRaw>): IndividualRatioCheck {
        val sworn = records.filter { it.u in SWORN_UNIONS && it.r > 0 }
        var max = 0.0
        var maxYear = 0
        var maxTitle = ""
        sworn.forEach { r ->
            val ratio = r.o / r.r
            if (ratio > max) { max = ratio; maxYear = r.y; maxTitle = r.job }
        }
        return IndividualRatioCheck(
            threshold = INDIVIDUAL_RATIO_THRESHOLD,
            recordsChecked = sworn.size,
            countOverThreshold = sworn.count { it.o / it.r >= INDIVIDUAL_RATIO_THRESHOLD },
            countOverHalfBase = sworn.count { it.o / it.r >= 0.5 },
            highestRatio = max,
            highestRatioYear = maxYear,
            // Rank, not name: the argument is about how a rank is staffed, and
            // nobody is doing anything wrong by working overtime offered to them.
            highestRatioTitle = maxTitle,
        )
    }

    val caveats = listOf(
        "Not all overtime is vacancy coverage. Court appearances, grant-funded details, special events and genuine emergencies all land in the same line, and none are fixed by adding headcount.",
        "A position is permanent; overtime is not. Overtime flexes down in a quiet year, and a hire made in a busy one still has to be paid in the quiet one — with a pension obligation that outlives the budget that created it.",
        "Supervisory ranks can't be hired into. Detective, Sergeant and Lieutenant are promotional, so adding one means promoting a serving officer and hiring an entry-step officer to backfill.",
        "Contract terms shape the floor. Minimum call-in guarantees and shift-swap rules can mean a rank cannot convert overtime hours into a post one-for-one.",
        "A new officer isn't available immediately. Academy and field training mean a hire authorised this budget year does not relieve overtime until well into the next one.",
    )

    const val SOURCE_NOTE =
        "Computed from the Town of Riverhead Gross Earnings reports bundled with this app — actual paid base and overtime by employee and year. The reports give titles from 2022, so rank-level figures start there. Ranks are the ones the Town Board’s records give for each year."
}
