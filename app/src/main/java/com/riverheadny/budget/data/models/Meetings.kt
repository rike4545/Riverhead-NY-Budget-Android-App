package com.riverheadny.budget.data.models

import kotlinx.serialization.Serializable

// Matches web/public/data/meetings/index.json
@Serializable
data class MeetingsIndex(
    val source: MeetingsSource? = null,
    val totals: MeetingTotals = MeetingTotals(),
    val meetings: List<MeetingSummary> = emptyList(),
)

@Serializable
data class MeetingsSource(
    val title: String,
    val url: String,
)

@Serializable
data class MeetingTotals(
    val meetings: Int = 0,
    val votes: Int = 0,
    val contested: Int = 0,
    val failed: Int = 0,
    val tabled: Int = 0,
)

@Serializable
data class MeetingSummary(
    val slug: String,
    val date: String,
    val type: String,
    val total: Int = 0,
    val unanimous: Int = 0,
    val contested: Int = 0,
    val failed: Int = 0,
    val tabled: Int = 0,
    /** "minutes" when the votes come from the Town's published minutes; absent before they do. */
    val voteSource: String? = null,
)

// Matches web/public/data/meetings/upcoming.json: the Board's adopted meeting calendar and the
// meetings still to come. startDateTime carries the Town's posted clock time with a "Z" suffix;
// it is New York time, not UTC, so it is read as written.
@Serializable
data class MeetingSchedule(
    val scheduleSource: MeetingsSource? = null,
    val generatedAt: String? = null,
    val officialScheduleDates: List<String> = emptyList(),
    /** Meetings already held, carried here until their votes are published. */
    val recent: List<ScheduledMeeting> = emptyList(),
    val meetings: List<ScheduledMeeting> = emptyList(),
)

@Serializable
data class ScheduledMeeting(
    val slug: String = "",
    val date: String = "",
    val startDateTime: String = "",
    val type: String = "",
    val agendaPublished: Boolean = false,
    /** The resolutions on the Town's published agenda. */
    val docket: List<DocketItem> = emptyList(),
    val hearings: List<String> = emptyList(),
)

@Serializable
data class DocketItem(val seq: Int = 0, val number: String = "", val title: String = "")

// Matches web/public/data/meetings/{slug}.json
@Serializable
data class MeetingDetail(
    val date: String,
    val type: String,
    val calledToOrder: String? = null,
    val roster: List<RosterMember> = emptyList(),
    val resolutions: List<Resolution> = emptyList(),
    val slug: String,
    val stats: MeetingTotals = MeetingTotals(),
    val memberTallies: Map<String, MemberTally> = emptyMap(),
)

@Serializable
data class RosterMember(
    val last: String,
    val name: String,
    val title: String,
    val party: String? = null,
)

@Serializable
data class Resolution(
    val seq: Int,
    val number: String? = null,
    val title: String,
    val result: String? = null,
    val adopted: Boolean? = null,
    val tag: String? = null,
    val ayesCount: Int? = null,
    val naysCount: Int? = null,
    val mover: String? = null,
    val seconder: String? = null,
    val votes: Map<String, String> = emptyMap(),
)

@Serializable
data class MemberTally(
    val name: String,
    val title: String,
    val aye: Int = 0,
    val nay: Int = 0,
    val abstain: Int = 0,
    val absent: Int = 0,
    val moved: Int = 0,
    val seconded: Int = 0,
)
