package com.riverheadny.budget.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.FileNotFoundException
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList

/** The app's own copy first, the website's when it answers, and nothing lost when it does not. */
class MeetingFilesTest {
    private val inApp = mapOf(
        "index" to """{"meetings": [{"slug": "2026-12-15", "date": "December 15, 2026", "type": "Regular Meeting", "total": 58}]}""",
        "upcoming" to """{"officialScheduleDates": ["2026-12-15"], "meetings": []}""",
        "2026-12-15" to """{"date": "December 15, 2026", "type": "Regular Meeting", "slug": "2026-12-15"}""",
    )

    // Unknown keys and nulls are as the website writes them.
    private val website = mapOf(
        "index" to """{"meetings": [{"slug": "2027-01-05", "date": "January 5, 2027", "type": "Regular Meeting", "total": 40, "voteSource": "minutes"}]}""",
        "upcoming" to """{"scheduleSource": {"title": "Resolution 2026-1063", "url": "https://example.com"}, "officialSchedules": [],
            "officialScheduleDates": ["2027-01-05", "2027-01-20"], "meetings": [{"slug": "2027-01-20", "date": "2027-01-20",
            "startDateTime": "2027-01-20T18:00:00Z", "type": "Town Board Meeting", "agendaPublished": true, "itemsSource": null,
            "docket": [{"seq": 1, "number": "2027-51", "title": "Awards a bid"}], "hearings": ["A hearing"]}]}""",
        "2027-01-05" to """{"date": "January 5, 2027", "type": "Regular Meeting", "slug": "2027-01-05"}""",
    )

    private val asked = CopyOnWriteArrayList<String>()
    private var now = 0L

    private fun files(answer: (String) -> String) = MeetingFiles(
        inApp = { inApp[it] ?: throw FileNotFoundException(it) },
        download = { asked += it; answer(it) },
        clock = { now },
    )

    private fun published(url: String) = website.getValue(url.substringAfterLast("/").removeSuffix(".json"))

    @Test
    fun offlineKeepsTheAppsOwnCopy() = runBlocking {
        val files = files { throw IOException("no connection") }
        files.refresh()
        assertEquals("2026-12-15", files.index().meetings.single().slug)
        assertEquals(listOf("2026-12-15"), files.schedule().officialScheduleDates)
        assertEquals("nothing changed, so no screen redraws", 0, files.updates.value)
    }

    @Test
    fun onlineTheWebsitesCopyReplacesIt() = runBlocking {
        val files = files(::published)
        assertEquals("the app's copy shows first", "2026-12-15", files.index().meetings.single().slug)
        files.refresh()
        assertEquals(1, files.updates.value)
        assertEquals("2027-01-05", files.index().meetings.single().slug)
        val next = files.schedule().meetings.single()
        assertEquals("2027-01-20T18:00:00Z", next.startDateTime)
        assertEquals("Awards a bid", next.docket.single().title)
        assertEquals(listOf("A hearing"), next.hearings)
    }

    @Test
    fun theSecondAddressAnswersWhenTheFirstDoesNot() = runBlocking {
        val files = files { if ("github.io" in it) throw IOException("HTTP 503") else published(it) }
        files.refresh()
        assertEquals("2027-01-05", files.index().meetings.single().slug)
    }

    @Test
    fun anAnswerThatIsNotTheFileIsIgnored() = runBlocking {
        for (wrong in listOf("{}", "<html>Sign in to this network</html>", "", """{"meetings": []}""")) {
            val files = files { wrong }
            files.refresh()
            assertEquals(wrong, "2026-12-15", files.index().meetings.single().slug)
            assertEquals(wrong, listOf("2026-12-15"), files.schedule().officialScheduleDates)
            assertEquals(wrong, 0, files.updates.value)
        }
    }

    @Test
    fun itIsReadAgainAfterTenMinutesOrAfterAFailure() = runBlocking {
        var online = false
        val files = files { if (online) published(it) else throw IOException("no connection") }
        files.refresh()
        online = true
        asked.clear()
        files.refresh()
        assertEquals("a failure is tried again at once", 2, asked.size)
        files.refresh()
        assertEquals("a success holds for ten minutes", 2, asked.size)
        now += 11 * 60 * 1_000_000_000L
        files.refresh()
        assertEquals(4, asked.size)
    }

    @Test
    fun aMeetingTheAppDoesNotHaveComesFromTheWebsite() = runBlocking {
        val files = files(::published)
        assertTrue(files.refreshMeeting("2027-01-05"))
        assertEquals("January 5, 2027", files.meeting("2027-01-05").date)
        assertFalse("another meeting's file is not this one's", files { website.getValue("2027-01-05") }.refreshMeeting("2026-12-15"))

        val offline = files { throw IOException("no connection") }
        assertFalse(offline.refreshMeeting("2027-01-05"))
        assertThrows(FileNotFoundException::class.java) { runBlocking { offline.meeting("2027-01-05") } }
        assertEquals("December 15, 2026", offline.meeting("2026-12-15").date)
    }
}
