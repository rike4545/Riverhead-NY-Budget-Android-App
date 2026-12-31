package com.riverheadny.budget.ui.screens.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.House
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.riverheadny.budget.ui.components.HeroCard
import com.riverheadny.budget.ui.navigation.Routes
import com.riverheadny.budget.ui.theme.BrandNavy
import com.riverheadny.budget.ui.theme.CardSurface
import com.riverheadny.budget.ui.theme.MutedText
import java.text.Normalizer
import java.util.Locale

// The website's menu (web/lib/site-menu.ts): its nine topics, their sections and page names, in
// its order, with its topic colours ("Topic colours" in web/app/site.css; this app has only the
// light theme). Each page has one plain sentence, the same one the iOS app shows.
// scripts/verify-web-parity.mjs reads this file, so keep each entry in the form it has here.

private const val WEB_BASE = "https://rike4545.github.io/Riverhead-NY-Budget-Web-App"

private data class WebParityRoute(val title: String, val path: String, val detail: String)

private data class WebParitySection(val title: String, val routes: List<WebParityRoute>)

/** `band` goes behind a topic's content, `line` round it, `mark` on icons and `ink` on words: at least 7:1 on the band. */
private data class WebParityTopic(
    val title: String,
    val key: String,
    val hint: String,
    val icon: ImageVector,
    val band: Color,
    val line: Color,
    val mark: Color,
    val ink: Color,
    val sections: List<WebParitySection>,
) {
    val routes: List<WebParityRoute> get() = sections.flatMap { it.routes }
}

private val searchRoute = WebParityRoute("Search all records", "/search/", "Search budget lines, pay, votes and the pages of Town documents.")

private val topics = listOf(
    WebParityTopic(
        "Taxes", "taxes", "Your bill, its limits and tax breaks", Icons.Filled.House,
        band = Color(0xFFE4F1FE), line = Color(0xFFBBD8F4), mark = Color(0xFF4285C1), ink = Color(0xFF1E507B),
        sections = listOf(
            WebParitySection("Your taxes", listOf(
                WebParityRoute("Your property taxes", "/tax-bill/", "Estimate the Town part of your property-tax bill from your home’s assessed value."),
                WebParityRoute("Where your Town levy goes", "/taxpayer-impact/", "How the Town levy divides among its funds, and what that means in your own tax dollars."),
                WebParityRoute("Assessment roll", "/assessment/", "The 2026 assessment rolls in graphs: value by property class, exemptions and home values."),
                WebParityRoute("Population and tax base", "/community/", "Population, the value of the tax base, the largest taxpayers and assessment disputes."),
            )),
            WebParitySection("Limits and breaks", listOf(
                WebParityRoute("Property-tax cap", "/tax-cap/", "How the State’s levy limit works, what an override does, and Riverhead’s audited record."),
                WebParityRoute("The tax-cap letter, checked", "/tax-cap-letter/", "The Suffolk supervisors’ October 2026 letter on the tax cap, checked against Riverhead’s record."),
                WebParityRoute("A 0% or 1% levy for 2027", "/zero-percent-2027/", "What holding the 2027 levy increase to zero or one percent would take."),
                WebParityRoute("IDA tax breaks", "/ida/", "What the Riverhead Industrial Development Agency’s projects were spared in taxes, paid back in PILOTs and reported in jobs."),
            )),
            WebParitySection("Household budgets", listOf(
                WebParityRoute("Energy bills and Albany", "/energy-bills/", "What the State Comptroller found about rising utility bills, what it means for LIPA and National Grid customers, and what the Legislature could do."),
                WebParityRoute("Optimum cable franchise and Verizon", "/cable-franchise/", "The 2016 Optimum franchise terms, the fees the Town receives, when it is due for renewal, and whether Verizon could compete."),
                WebParityRoute("Social Security and Riverhead", "/social-security/", "What the 2026 Trustees Report says about a shortfall in 2032, and what it would mean for Riverhead households and the Town."),
            )),
        ),
    ),
    WebParityTopic(
        "2027 budget", "budget", "What was adopted and what changed", Icons.AutoMirrored.Filled.MenuBook,
        band = Color(0xFFF8EEDC), line = Color(0xFFE5D2B0), mark = Color(0xFFA2781B), ink = Color(0xFF644701),
        sections = listOf(
            WebParitySection("The budget", listOf(
                WebParityRoute("The 2027 budget", "/tentative-2027/", "The Town’s 2027 budget, from the Tentative and Preliminary to the budget the Board adopted on November 17, 2026."),
                WebParityRoute("What changed from 2026", "/what-changed/", "What changes most from the 2026 budget to 2027."),
                WebParityRoute("Budget amendments", "/budget-amendments-2027/", "The amendments the Board adopted on October 20, 2026, line by line, and what they did to the levy and the tax rate."),
                WebParityRoute("Where the money goes (flow chart)", "/budget-flow/", "The 2027 adopted budget in one picture: from each kind of revenue, through the funds, to what it pays for."),
                WebParityRoute("How the budget is adopted", "/budget-adoption/", "Every budget since 2005: what the Board changed in each Tentative, and whether it voted to adopt."),
            )),
            WebParitySection("Forecasts and what-ifs", listOf(
                WebParityRoute("2027 forecast", "/predict-2027/", "This site’s September model beside the Tentative, Preliminary and adopted 2027 budget."),
                WebParityRoute("Three-year outlook, 2028 to 2030", "/three-year-outlook/", "This site’s own projection of the General Fund: what today’s services would cost, with sliders to test it."),
                WebParityRoute("Ways to cut 2027 spending", "/spending-reduction-2027/", "How the retirement incentive and sourced line trims could have closed the gap the website’s September model projected."),
                WebParityRoute("Try your own budget", "/scenarios/", "Close the gap between projected 2027 spending and the tax cap with your own mix of trims, savings and revenue."),
            )),
            WebParitySection("Neighboring towns", listOf(
                WebParityRoute("Brookhaven’s 2027 budget", "/brookhaven-2027/", "Brookhaven’s 2027 Tentative budget beside Riverhead’s, and ideas Riverhead could borrow."),
                WebParityRoute("Southold’s 2027 budget", "/southold-2027/", "Southold’s 2027 Tentative budget beside Riverhead’s: savings, the tax cap, police and garbage charges."),
            )),
        ),
    ),
    WebParityTopic(
        "Finances", "finances", "Revenue, funds, savings and debt", Icons.Filled.Payments,
        band = Color(0xFFDDF5F3), line = Color(0xFFAFDFDB), mark = Color(0xFF04938E), ink = Color(0xFF025956),
        sections = listOf(
            WebParitySection("Money in and out", listOf(
                WebParityRoute("Revenue", "/revenue/", "Every revenue stream since 2018: what each was estimated to bring in, and what it did."),
                WebParityRoute("Grants", "/grants/", "Grants and State and federal aid received since 2018, with each award and the Town’s share."),
                WebParityRoute("Budget by fund", "/funds/", "Every operating fund, down through department and category to each account line."),
                WebParityRoute("General Fund", "/general-fund/", "General Fund spending, tax levy and revenue, year by year since 2005."),
                WebParityRoute("Compare budgets", "/compare/", "What each fund was given in each adopted budget, year against year."),
            )),
            WebParitySection("Savings and debt", listOf(
                WebParityRoute("Savings and reserves", "/reserves/", "The Town’s savings, its own minimum, the rules of nearby towns, and what spending some would do."),
                WebParityRoute("How savings were used", "/fund-balance-draws/", "Every 2026 resolution that spent savings beyond what the adopted budget set aside."),
                WebParityRoute("Projects and borrowing", "/capital-debt/", "Every bond and note outstanding, the repayment schedule, and a borrowing calculator."),
                WebParityRoute("Capital spending, 2019 to 2025", "/capital-spending/", "Where \$41.5 million went, who paid for it, and how the Town’s reports to the State compare with the audits."),
                WebParityRoute("Credit rating", "/credit-rating/", "Riverhead’s Moody’s rating beside other Suffolk towns, and what moves a rating."),
            )),
            WebParitySection("Results over time", listOf(
                WebParityRoute("Financial health", "/analytics/", "Levy growth, spending, savings and other measures side by side, with the signals worth watching."),
                WebParityRoute("Fiscal history, 2007 onward", "/fiscal-history/", "The General Fund budget plan since 2007, recent actual revenues and spending, and the latest debt balance."),
                WebParityRoute("Annual financial report", "/annual-report/", "What happened with the money in 2025: plan against actual, surplus and savings, for each fund."),
            )),
        ),
    ),
    WebParityTopic(
        "Spending", "spending", "Police, roads, contracts and checks", Icons.Filled.ShoppingCart,
        band = Color(0xFFFFEBE3), line = Color(0xFFF2CABB), mark = Color(0xFFB96746), ink = Color(0xFF753A22),
        sections = listOf(
            WebParitySection("The whole Town", listOf(
                WebParityRoute("Spending by year", "/spending-by-year/", "What the Town spent each year since 2018, by service, by fund and by what it bought, before and after inflation."),
                WebParityRoute("Spending by service", "/programs/", "The budget regrouped into the services the Town performs, with pension and health costs included."),
            )),
            WebParitySection("Police, ambulance and roads", listOf(
                WebParityRoute("Police spending and crime", "/police-crime/", "What the Town budgets for police, beside the crime its department reports to the State."),
                WebParityRoute("School resource officers", "/school-resource-officers/", "Who pays for the officers in Riverhead schools, and each way of paying that has been proposed."),
                WebParityRoute("Ambulance funding", "/rvac-funding/", "The Ambulance District’s taxes, medical billing and contract with the volunteer ambulance corps."),
                WebParityRoute("Road spending", "/road-spending/", "What Riverhead spends maintaining each mile of its own roads, against every other Suffolk town."),
            )),
            WebParitySection("Against the budget", listOf(
                WebParityRoute("Budget vs. actual spending", "/budget-accuracy/", "Where budgeted amounts and actual spending drift far apart."),
                WebParityRoute("Budget changes the Board approved", "/budget-changes/", "Every budget change the Town Board has passed this year, by where the money came from."),
                WebParityRoute("Budget reconciliation", "/budget-reconciliation/", "The 2026 adopted budget beside the amended budget, fund by fund, with the resolutions that may need a second look."),
                WebParityRoute("Unusual spending patterns", "/outliers/", "Large budget swings from one year to the next that are worth a closer look."),
                WebParityRoute("Department efficiency", "/department-efficiency/", "What each department costs a day, a month and a year, and how they compare on spending, growth and budget accuracy."),
            )),
            WebParitySection("Contracts and lawyers", listOf(
                WebParityRoute("Contracts and bids", "/contracts/", "Bid awards, extensions, purchases, change orders and service agreements, with the vendor and amount."),
                WebParityRoute("Legal costs", "/legal-costs/", "What the Town spends on outside lawyers, its Town Attorney’s office and claims, by year."),
                WebParityRoute("Regional CPF counsel", "/regional-cpf-counsel/", "The regional Community Preservation Fund attorney that a 2024 State law requires."),
            )),
        ),
    ),
    WebParityTopic(
        "Pay and staff", "pay", "What employees earn and who works where", Icons.Filled.People,
        band = Color(0xFFFEE9F2), line = Color(0xFFEFC7D9), mark = Color(0xFFB3628A), ink = Color(0xFF713654),
        sections = listOf(
            WebParitySection("Pay", listOf(
                WebParityRoute("Employee pay and overtime", "/payroll/", "What employees were paid since 2018 and the job each held that year, the salaries the Board authorized, and the raises between them."),
                WebParityRoute("Top earners and overtime", "/top-earners/", "How many people the Town paid \$100,000 and \$200,000 or more, how Riverhead compares with Newsday’s 2025 count of Long Island’s towns and cities, and what makes up its police pay."),
                WebParityRoute("Pay and inflation", "/pay-and-inflation/", "Whether raises for Town jobs have kept up with prices, and with raises at private companies, since 2019 and since 2009. Look up any salary."),
                WebParityRoute("Management pay and benefits", "/management-compensation/", "Four appointed positions moved to fully employer-paid health premiums, and the 2026 raises that followed for two of them."),
                WebParityRoute("Supervisor’s office pay compared", "/supervisor-office-pay/", "The 2026 salaries of the Supervisor’s office beside Southampton, Southold, Smithtown, Huntington and Brookhaven."),
            )),
            WebParitySection("Benefits", listOf(
                WebParityRoute("Elected officials and pensions", "/officials/", "The elected officials in office now, and which of them also collect a State pension."),
                WebParityRoute("Fringe benefits", "/fringe-benefits/", "The yearly Town-paid allowance elected officials and a few managers get on top of salary."),
                WebParityRoute("2026 retirement buyout", "/buyout/", "The 2026 retirement incentive: who was eligible, how many took it, and what it saves."),
            )),
            WebParitySection("Jobs", listOf(
                WebParityRoute("Titles and promotions", "/job-history/", "Who has held which Town job since 2009, with the day each began and the vote behind it."),
                WebParityRoute("Town jobs and staffing", "/workforce-by-title/", "How many employees hold each job title and work in each department, 2022 to 2025."),
                WebParityRoute("Organization chart", "/workforce-by-title/#organization", "How the Town is organized, from the offices residents elect to every department."),
                WebParityRoute("Information and budget officers", "/information-and-budget-officers/", "What the two jobs do for residents, how East Hampton and Brookhaven fill them, and why both are open here."),
            )),
        ),
    ),
    WebParityTopic(
        "Town Board", "board", "Votes, meetings and the people in office", Icons.Filled.AccountBalance,
        band = Color(0xFFEAEFFF), line = Color(0xFFC8D3F6), mark = Color(0xFF687BC5), ink = Color(0xFF3C497E),
        sections = listOf(
            WebParitySection("Votes and meetings", listOf(
                WebParityRoute("Board votes", "/meetings/", "Each resolution’s outcome, each member’s vote, and the Town’s statement of its cost."),
                WebParityRoute("How each member votes", "/board-votes/", "How each Town Board member voted when the Board split, and who votes with whom."),
                WebParityRoute("Board attendance", "/board-attendance/", "How many meetings each Town Board member has missed, by term and by year since 2015, and what an absence changes."),
                WebParityRoute("Cost of Board decisions", "/fiscal-impact/", "The Town’s own statement of what each resolution costs, beside a realistic read of it."),
            )),
            WebParitySection("People in office", listOf(
                WebParityRoute("Elected officials and their terms", "/town-history/", "Every elected Town official in office now, when the term ends and when the seat is next on the ballot, and who has served since 2004."),
                WebParityRoute("Supervisor’s promises", "/supervisor-promises/", "What Supervisor Jerry Halpin promised and says he has done, checked against votes, budgets and resolutions."),
                WebParityRoute("State of the Town addresses", "/state-of-the-town/", "What each Supervisor since 2010 said in inaugural and State of the Town addresses, and what the law requires."),
                WebParityRoute("Following how the Town is governed", "/governance-accountability/", "The decisions, public costs, services and results residents can check."),
            )),
            WebParitySection("Keeping residents informed", listOf(
                WebParityRoute("A 90-day communications plan", "/communications-plan/", "A 90-day proposal to make Town news regular and easy to find, beside what the Town tells residents now."),
                WebParityRoute("Open Meetings Law", "/open-meetings/", "What the law requires of the Town’s boards, how the Board’s own rules compare, and what the records show."),
                WebParityRoute("Officials on social media", "/official-social-media/", "When an official’s social media account counts as government speech, and what that means for blocking residents."),
                WebParityRoute("Is the Town’s website accessible?", "/town-website/", "What a federal rule asks of the Town’s website by April 26, 2028, what a test of it found, and how to fix each problem."),
            )),
        ),
    ),
    WebParityTopic(
        "Land and projects", "land", "Downtown, Calverton, housing, farmland", Icons.Filled.Map,
        band = Color(0xFFE6F4E4), line = Color(0xFFC2DDBF), mark = Color(0xFF56914F), ink = Color(0xFF2E5929),
        sections = listOf(
            WebParitySection("Downtown", listOf(
                WebParityRoute("Town Square project", "/town-square/", "What the Town is building downtown and what it is spending: the land, the lease and the schedule."),
                WebParityRoute("Paid parking downtown", "/downtown-parking/", "What a draft plan would charge in three downtown lots, the case for and against, and how the Town could handle it."),
                WebParityRoute("Train station project", "/train-station/", "The Town’s parking lot across from the train station: what has been tried since 1997, where the 2026 request for developers stands, and what to ask before a deal is signed."),
                WebParityRoute("Downtown Pattern Book", "/pattern-book/", "The 2021 downtown design guide, why it was never written into the zoning code, and why doing that now may be a hard sell."),
                WebParityRoute("Downtown Arts District", "/arts-district/", "The 1997 arts overlay downtown, the 2003 plan to widen it, options for doing so, and why the arts matter for community life."),
            )),
            WebParitySection("Elsewhere in Town", listOf(
                WebParityRoute("EPCAL at Calverton", "/epcal/", "Where the failed sale of the Town’s Calverton land and the lawsuit stand, what the land earns and costs, and what to weigh next."),
                WebParityRoute("New Justice Court at 200 Howell", "/justice-court/", "The plan to turn the former Town Hall into the Justice Court, its \$6.5 million bond, and the grants that could help."),
                WebParityRoute("The former armory and the YMCA", "/armory/", "The State law signed in December 2026 that lets the Town lease the former armory to the YMCA, the State’s \$2 million grant for child care there, and the Town’s letter of intent."),
                WebParityRoute("WoodSpring Suites rezoning", "/woodspring-hotel/", "Why most of the Town Board resists an extended-stay hotel by Tanger, and what the record shows."),
                WebParityRoute("Roads that could flash flood", "/flash-flood-roads/", "The roads that flood in heavy rain, which of them run beside farms, and what it would cost to catch the water."),
            )),
            WebParitySection("Plans and housing", listOf(
                WebParityRoute("Comprehensive Plan tracker", "/comprehensive-plan/", "Which 2024 Comprehensive Plan recommendations the Town Board has adopted, and which show no action."),
                WebParityRoute("2003 and 2024 plans compared", "/comprehensive-plans/", "The 2003 Comprehensive Plan beside the 2024 update, subject by subject, in each plan’s own words."),
                WebParityRoute("Community Housing Plan", "/housing-plan/", "The 0.5% transfer tax for housing that four East End towns adopted, and the housing plan Riverhead would need first."),
                WebParityRoute("Vacant homes in Riverhead", "/housing-vacancy/", "How many Riverhead homes are vacant and why, beside Suffolk and the other towns, and what the Town can do."),
            )),
            WebParitySection("Open space", listOf(
                WebParityRoute("Community Preservation Fund", "/community-preservation-fund/", "What the 2% transfer tax has brought in, what the fund still owes, and whether the rate is still enough."),
                WebParityRoute("Preserved land", "/preserved-land/", "Every preserved farm parcel on a map: who holds the development rights, how many acres, and when."),
                WebParityRoute("Transfer of development rights", "/tdr/", "How farmland credits buy extra building room, what a credit costs, and the Walmart expansion."),
            )),
        ),
    ),
    WebParityTopic(
        "Elections", "elections", "Results, candidates and campaign money", Icons.Filled.HowToVote,
        band = Color(0xFFF4EBFD), line = Color(0xFFDDCCEE), mark = Color(0xFF936CB5), ink = Color(0xFF5B3E73),
        sections = listOf(
            WebParitySection("Results", listOf(
                WebParityRoute("Board election results", "/board-elections/", "The vote counts that elected each current Town Board member, and what the job legally requires."),
                WebParityRoute("Election map", "/election-map/", "How each of Riverhead’s 22 election districts voted, from Supervisor to President."),
            )),
            WebParitySection("Candidates", listOf(
                WebParityRoute("2026 candidates", "/candidate-watch/", "The candidates in the 2026 race, with their links and stated platforms."),
                WebParityRoute("Candidates’ proposals, costed", "/candidate-cost-benefit/", "Each stated plank in the 2026 race for Supervisor, weighed for cost and benefit."),
                WebParityRoute("Running for Town office", "/run-for-office/", "Who can run, the seven Town seats on the November 2027 ballot, how many petition signatures are needed, and the steps and dates."),
            )),
            WebParitySection("Money and law", listOf(
                WebParityRoute("Campaign finance", "/campaign-finance/", "What all 13 elected officials’ committees, both party committees and recent former Board members raised and owe, and which committees are open."),
                WebParityRoute("Donation map", "/donation-map/", "Where the itemized contributions to each official and party committee came from, by ZIP code."),
                WebParityRoute("Election law case", "/election-law-case/", "What the Town spent fighting New York’s even-year election law, and how the case ended."),
            )),
        ),
    ),
    WebParityTopic(
        "Help", "help", "Start here, the glossary, sources and tools", Icons.AutoMirrored.Filled.Help,
        band = Color(0xFFEBF0F4), line = Color(0xFFCCD6DD), mark = Color(0xFF6E8393), ink = Color(0xFF404F5B),
        sections = listOf(
            WebParitySection("New here", listOf(
                WebParityRoute("Start here", "/guide/", "A plain-English guide to every tool on the site, and a 30-second budget primer."),
                WebParityRoute("Guided tour", "/explore/", "A plain-English tour of where the Town’s money comes from, where it goes, and who decides."),
                WebParityRoute("Questions residents ask", "/answers/", "Plain answers to the questions residents ask, each with the figure and the page that proves it."),
                WebParityRoute("Accessibility of this site", "/accessibility/", "What the website does to work for people with disabilities, and how to report something that does not work."),
            )),
            WebParitySection("Explained", listOf(
                WebParityRoute("Glossary of terms", "/glossary/", "Plain-English meanings of the budget, tax, accounting, debt, pay and Town Board words used here."),
                WebParityRoute("How the Town’s books work", "/accounting-basics/", "How funds, the bases of accounting and the five tiers of fund balance work, using the Town’s own audit."),
                WebParityRoute("Budget best practices (GFOA)", "/gfoa/", "This site scored against the Government Finance Officers Association’s budget presentation criteria."),
            )),
            WebParitySection("Sources and records", listOf(
                WebParityRoute("Original documents", "/sources/", "Every Town document behind the figures, with a link to the original."),
                WebParityRoute("Downloads", "/downloads/", "CSV files of budgets, payroll, salaries, votes and annual-report results."),
                WebParityRoute("How to check a figure", "/evidence/", "How the site labels and sources its figures, and how to trace a number back to its record."),
                WebParityRoute("Data quality and freshness", "/data-quality/", "Which figures are official and which are calculated, and how current each source is."),
                WebParityRoute("Records the Town has not published", "/records/", "Records this site could not find published, with a ready Freedom of Information Law request for each."),
            )),
            WebParitySection("Tools and rights", listOf(
                WebParityRoute("Fiscal impact statement helper", "/fiscal-impact-helper/", "For Town staff: pick a department and up to ten journal entries, reconcile them, and print the Fiscal Impact Statement."),
                WebParityRoute("Resolution builder", "/resolution-builder/", "For Town staff: draft a Town Board resolution in the Town’s layout, with a budget table, checks and a printable copy."),
                WebParityRoute("Know your rights (ICE)", "/know-your-rights/", "Your rights if immigration agents come to your home, workplace or car, and who to call."),
                WebParityRoute("Weather and warnings", "/weather/", "What the National Weather Service says about Riverhead now: warnings first, then today, the week ahead and the water."),
            )),
        ),
    ),
)

/** Every page in the website's menu: search, and the nine topics' pages. */
internal val webParityRouteCount: Int = 1 + topics.sumOf { it.routes.size }

private fun folded(text: String): String =
    Normalizer.normalize(text.replace('’', '\''), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase(Locale.US)

/** The pages whose name, description, section or topic holds every word typed, topic by topic. */
private fun pagesMatching(query: String): List<Pair<WebParityTopic, List<WebParityRoute>>> {
    val words = folded(query).split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return emptyList()
    return topics.mapNotNull { topic ->
        val found = topic.sections.flatMap { section ->
            section.routes.filter { route ->
                val text = folded("${route.title} ${route.detail} ${section.title} ${topic.title}")
                words.all { it in text }
            }
        }
        if (found.isEmpty()) null else topic to found
    }
}

/** The nine topics, and a search across every page in them. */
@Composable
fun WebParityScreen(navController: NavController) {
    var query by rememberSaveable { mutableStateOf("") }
    val matches = pagesMatching(query)

    TopicList {
        item {
            HeroCard(
                eyebrow = "Riverhead Budget Live",
                title = "All topics",
                body = "Every page on the website, $webParityRouteCount of them, under the website’s nine topics. A page opens in your browser.",
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Find a page") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (query.isBlank()) {
            items(topics, key = { it.key }) { topic ->
                TopicCard(topic) { navController.navigate(Routes.webParityTopic(topic.key)) }
            }
            item { SearchRecordsCard(navController) }
        } else {
            matches.forEach { (topic, routes) ->
                item(key = topic.key) { SectionHeading(topic.title, topic) }
                items(routes, key = { it.path }) { PageCard(it, topic) }
            }
            if (matches.isEmpty()) {
                item {
                    Text(
                        "No page matches “${query.trim()}”. Try one word, such as taxes or police, or search the records themselves.",
                        color = MutedText,
                    )
                }
                item { SearchRecordsCard(navController) }
            }
        }
    }
}

/** One topic: its pages under the website's headings. */
@Composable
fun WebParityTopicScreen(key: String) {
    val topic = topics.firstOrNull { it.key == key } ?: return

    TopicList {
        item { TopicHeading(topic) }
        topic.sections.forEach { section ->
            item(key = section.title) { SectionHeading(section.title, topic) }
            items(section.routes, key = { it.path }) { PageCard(it, topic) }
        }
    }
}

@Composable
private fun TopicList(content: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

/** A topic in its own colour, with what is inside and how many pages. */
@Composable
private fun TopicCard(topic: WebParityTopic, onOpen: () -> Unit) {
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = topic.band, contentColor = topic.ink),
        border = BorderStroke(1.dp, topic.line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(topic.icon, contentDescription = null, tint = topic.mark)
            Column(modifier = Modifier.weight(1f)) {
                Text(topic.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(topic.hint, style = MaterialTheme.typography.bodyMedium)
            }
            Text("${topic.routes.size} pages", style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** The website's page header at phone size: the topic's colour, name and what is inside. */
@Composable
private fun TopicHeading(topic: WebParityTopic) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = topic.band, contentColor = topic.ink),
        border = BorderStroke(1.dp, topic.line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(topic.icon, contentDescription = null, tint = topic.mark)
                Text(
                    topic.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() },
                )
            }
            Text("${topic.hint}.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SectionHeading(title: String, topic: WebParityTopic) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = topic.ink,
        modifier = Modifier.padding(top = 6.dp).semantics { heading() },
    )
}

@Composable
private fun PageCard(route: WebParityRoute, topic: WebParityTopic) {
    val uriHandler = LocalUriHandler.current
    EntryCard(route.title, route.detail, Icons.AutoMirrored.Filled.OpenInNew, topic.mark) {
        uriHandler.openUri("$WEB_BASE${route.path}")
    }
}

/** The website's search page. This app has its own, over the same records. */
@Composable
private fun SearchRecordsCard(navController: NavController) {
    EntryCard(searchRoute.title, searchRoute.detail, Icons.Filled.Search, BrandNavy) {
        navController.navigate(Routes.SEARCH)
    }
}

@Composable
private fun EntryCard(title: String, detail: String, icon: ImageVector, tint: Color, onOpen: () -> Unit) {
    ElevatedCard(
        onClick = onOpen,
        colors = CardDefaults.elevatedCardColors(containerColor = CardSurface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(detail, color = MutedText, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}
