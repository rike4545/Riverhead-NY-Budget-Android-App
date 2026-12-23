package com.riverheadny.budget.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector

/** The five root tabs — same shape as the iOS app's Home / Budget / Civic / Tools / More tab bar. */
enum class RootTab(val label: String, val icon: ImageVector, val route: String) {
    Home("Home", Icons.Filled.Home, Routes.HOME),
    Budget("Budget", Icons.Filled.Assessment, Routes.BUDGET),
    Civic("Civic", Icons.Filled.Search, Routes.CIVIC),
    Tools("Tools", Icons.Filled.People, Routes.TOOLS),
    More("More", Icons.Filled.MoreHoriz, Routes.MORE),
}

/** Route constants for the single flat NavHost — see RiverheadNavHost.kt. */
object Routes {
    const val HOME = "home"
    const val BUDGET = "budget"
    const val CIVIC = "civic"
    const val TOOLS = "tools"
    const val MORE = "more"
    const val BUDGET_GUIDE = "more/guide"
    const val SEARCH = "search"
    const val SOURCE_TRAIL = "tools/sources"
    const val ABOUT = "more/about"
    const val WEB_PARITY = "more/web-parity"
    const val WEB_PARITY_TOPIC = "more/web-parity/{topic}"
    fun webParityTopic(topic: String) = "more/web-parity/$topic"
    const val BUDGET_2027_OUTLOOK = "budget/outlook-2027"
    const val LINE_ITEM_LEDGER = "budget/ledger"
    const val OFF_BALANCE_LIABILITIES = "budget/off-balance"
    const val RESERVE_FUND_BREAKDOWN = "budget/reserves/breakdown"
    const val PEER_RESERVE_BENCHMARK = "budget/reserves/peers"
    const val BUDGET_TERM_GLOSSARY = "more/glossary"
    const val ACCESSIBILITY_CHECKLIST = "more/accessibility"
    const val PERFORMANCE_PLAN = "more/performance"
    const val TAX_IMPACT_CALCULATOR = "budget/tax-impact"
    const val FUND_BALANCE_TREND = "budget/fund-balance-trend"
    const val BUDGET_OVERVIEW = "budget/overview"
    const val FUND_BALANCE_USE = "budget/overview/fund-balance-use"

    const val FUNDS_LIST = "budget/funds"
    const val FUND_DETAIL = "budget/funds/{code}"
    fun fundDetail(code: String) = "budget/funds/$code"

    const val GENERAL_FUND_HISTORY = "budget/generalfund"
    const val TAX_CAP = "budget/taxcap"
    const val TAX_BILL = "budget/taxbill"
    const val ROAD_SPENDING = "budget/roadspending"
    const val FUND_BALANCE = "budget/fundbalance"
    const val PAYROLL = "tools/payroll"
    const val OVERTIME_STAFFING = "tools/overtimestaffing"
    const val SEPARATION_PAY = "tools/separationpay"
    const val WORKFORCE_BY_TITLE = "tools/payroll/titles"

    const val PROCUREMENT_WATCH = "civic/procurement"
    const val CAMPAIGN_ETHICS = "civic/ethics"

    const val MEETINGS_LIST = "civic/meetings"
    const val MEETING_DETAIL = "civic/meetings/{slug}"
    fun meetingDetail(slug: String) = "civic/meetings/$slug"

    const val SPENDING_REDUCTION = "budget/spendingreduction"
    const val BUDGET_SIMULATOR = "budget/simulator"

    const val SCORECARD = "civic/scorecard"

    const val COMMUNITY_PRESERVATION_FUND = "budget/cpf"
    const val COMMUNITY_BLOCK_GRANTS = "budget/blockgrants"

    const val OFFICIALS_PENSIONS = "civic/officials"
    const val CANDIDATE_WATCH = "civic/candidates"
    const val CANDIDATE_COST_BENEFIT = "civic/candidate-cost-benefit"
    const val BOARD_ELECTIONS = "civic/board-elections"
    const val REBALANCED_SPENDING = "budget/rebalanced"
    const val HEALTH_BUYBACK = "budget/health-buyback"
    const val HOUSING_AFFORDABILITY = "budget/housing-affordability"
    const val BUDGET_SIGNALS = "budget/signals"
    const val CREDIT_RATING = "budget/credit-rating"
    const val PLURALITY = "civic/plurality"
    const val DEFAMATION_RISK = "civic/defamation"
    const val RETIREMENT_WAIVERS = "tools/retirement-waivers"
    const val POLICE_STEPS = "tools/police-steps"
    const val SALARY_COMPARISON = "budget/salary-comparison"
    const val ACCURACY_WATCHLIST = "budget/accuracy-watchlist"
    const val SNOW_OVERRUN = "budget/snow-overrun"
    const val WHAT_CHANGED = "budget/what-changed"
    const val DEBT_SAVINGS = "budget/debt-savings"
    const val DEPT_EXPENSE_EXPLORER = "budget/department-expenses"
    const val START_HERE = "tools/start-here"
    const val RESIDENT_TOOLKIT = "tools/resident-toolkit"
}
