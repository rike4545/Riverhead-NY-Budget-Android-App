package com.riverheadny.budget.data

import com.riverheadny.budget.data.models.MeetingDetail
import com.riverheadny.budget.data.models.MeetingSchedule
import com.riverheadny.budget.data.models.MeetingsIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

/**
 * The Town Board's list of meetings, its schedule and each meeting's votes.
 *
 * The website's copies change after every meeting, and the copies inside the app only with a
 * release. So a screen shows the app's copy at once and then the website's, as the iPhone app does
 * (RBMeetingsData in MeetingsStore.swift). With no connection, or when an answer cannot be read, the
 * app's copy stays.
 *
 * [inApp] gives the app's own file by name; [download] gets a web address and throws when it cannot.
 */
internal class MeetingFiles(
    private val inApp: (String) -> String,
    private val download: (String) -> String = ::httpsGet,
    private val clock: () -> Long = System::nanoTime,
) {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private val files = ConcurrentHashMap<String, Any>()
    private val _updates = MutableStateFlow(0)

    /** Goes up when the website's list or schedule replaces the one in hand, so a screen reads them again. */
    val updates: StateFlow<Int> = _updates.asStateFlow()

    @Volatile
    private var refreshedAt: Long? = null

    suspend fun index(): MeetingsIndex = withContext(Dispatchers.IO) { file("index") }

    suspend fun schedule(): MeetingSchedule = withContext(Dispatchers.IO) { file("upcoming") }

    suspend fun meeting(slug: String): MeetingDetail = withContext(Dispatchers.IO) { file(slug) }

    /** Reads the website's list and schedule, unless both were read in the last ten minutes. */
    suspend fun refresh(): Unit = withContext(Dispatchers.IO) {
        if (refreshedAt?.let { clock() - it < TEN_MINUTES } == true) return@withContext
        val index = async { fetch<MeetingsIndex>("index") { it.meetings.isNotEmpty() } }
        val schedule = async { fetch<MeetingSchedule>("upcoming") { it.officialScheduleDates.isNotEmpty() } }
        val read = listOf(index.await(), schedule.await())
        if (read.all { it }) refreshedAt = clock()
        if (read.any { it }) _updates.update { it + 1 }
    }

    /** Reads the website's copy of one meeting, which the app may not have yet. False when it cannot. */
    suspend fun refreshMeeting(slug: String): Boolean =
        withContext(Dispatchers.IO) { fetch<MeetingDetail>(slug) { it.slug == slug } }

    private inline fun <reified T : Any> file(name: String): T =
        files.getOrPut(name) { json.decodeFromString<T>(inApp(name)) } as T

    /**
     * Keeps the website's copy of a file. An answer that decodes but [makesSense] rejects is dropped:
     * the models have defaults, so an unrelated "{}" would otherwise read as a Town with no meetings.
     */
    private inline fun <reified T : Any> fetch(name: String, makesSense: (T) -> Boolean): Boolean {
        val fresh = WEBSITE.firstNotNullOfOrNull { address ->
            runCatching { json.decodeFromString<T>(download("$address$name.json")) }.getOrNull()?.takeIf { makesSense(it) }
        } ?: return false
        files[name] = fresh
        return true
    }

    private companion object {
        const val TEN_MINUTES = 10 * 60 * 1_000_000_000L

        /** The live site, then its repository for when the site does not answer: the iPhone app's two sources. */
        val WEBSITE = listOf(
            "https://rike4545.github.io/Riverhead-NY-Budget-Web-App/data/meetings/",
            "https://raw.githubusercontent.com/rike4545/Riverhead-NY-Budget-Web-App/main/web/public/data/meetings/",
        )
    }
}

private val client by lazy { OkHttpClient() }

private fun httpsGet(url: String): String =
    client.newCall(Request.Builder().url(url).build()).execute().use { response ->
        if (!response.isSuccessful) throw IOException("HTTP ${response.code} from $url")
        response.body?.string().orEmpty()
    }
