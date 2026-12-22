package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ChoirData
import com.example.data.ConcertStatus
import com.example.data.ItalyClock
import com.example.data.LeggioPreferences
import com.example.data.VoiceSection
import com.example.ui.LeggioUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LeggioQaTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("leggio_voci_di_ponente_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun test01_april7_2027_countdown45Days_and_nextRehearsalApril13() {
        val fakeNow = ItalyClock.toEpochMillis(2027, 4, 7, 18, 0)
        val state = LeggioUiState(
            selectedSection = VoiceSection.SOPRANI,
            fakeDateEnabled = true,
            fakeDateMillis = fakeNow
        )

        val status = state.concertStatus
        assertTrue("Expected CountingDown status on April 7, 2027", status is ConcertStatus.CountingDown)
        val parts = (status as ConcertStatus.CountingDown).parts
        assertEquals("Expected 45 days remaining from April 7 18:00 to May 22 21:00", 45L, parts.days)
        assertEquals(3L, parts.hours)
        assertEquals(0L, parts.minutes)
        assertEquals("Mancano 45 giorni", context.getString(R.string.countdown_summary_plural, parts.days.toInt()))

        val next = state.nextRehearsalOrEvent
        assertNotNull(next)
        assertEquals("reh_2027_04_13", next!!.id)
        assertEquals("martedì 13 aprile 2027", next.formattedFullDate)
        println("TEST 1 RESULT: summary=${context.getString(R.string.countdown_summary_plural, parts.days.toInt())}, days=${parts.days}, hours=${parts.hours}, next=${next.formattedFullDate}")
    }

    @Test
    fun test01b_april7_2027_lateEvening_2200_checkEdgeCase() {
        val fakeNow = ItalyClock.toEpochMillis(2027, 4, 7, 22, 0)
        val state = LeggioUiState(
            selectedSection = VoiceSection.SOPRANI,
            fakeDateEnabled = true,
            fakeDateMillis = fakeNow
        )
        val parts = (state.concertStatus as ConcertStatus.CountingDown).parts
        println("TEST 1 EDGE (22:00): days=${parts.days}, hours=${parts.hours}")
        assertTrue("Days must never be negative", parts.days >= 0L)
    }

    @Test
    fun test02_may12_2027_nextRehearsalIsMay15ExtraordinaryNotMay18() {
        val fakeNow = ItalyClock.toEpochMillis(2027, 5, 12, 18, 0)
        val state = LeggioUiState(
            selectedSection = VoiceSection.SOPRANI,
            fakeDateEnabled = true,
            fakeDateMillis = fakeNow
        )

        val next = state.nextRehearsalOrEvent
        assertNotNull(next)
        assertEquals("reh_2027_05_15", next!!.id)
        assertEquals("Prova straordinaria", next.title)
        assertEquals("sabato 15 maggio 2027", next.formattedFullDate)
        assertEquals("15:00–18:00", next.formattedTimeRange)
        println("TEST 2 RESULT: nextId=${next.id}, date=${next.formattedFullDate}, title=${next.title}")
    }

    @Test
    fun test03_maSeGhePenso_visibleForTenori_hiddenForSoprani() {
        val tenoriState = LeggioUiState(selectedSection = VoiceSection.TENORI)
        val sopraniState = LeggioUiState(selectedSection = VoiceSection.SOPRANI)

        val tenoriTitles = tenoriState.filteredRepertoire.map { it.title }
        val sopraniTitles = sopraniState.filteredRepertoire.map { it.title }

        assertTrue("Tenori must see Ma se ghe penso", "Ma se ghe penso" in tenoriTitles)
        assertFalse("Soprani must NOT see Ma se ghe penso", "Ma se ghe penso" in sopraniTitles)
        assertEquals(9, tenoriTitles.size)
        assertEquals(8, sopraniTitles.size)
        println("TEST 3 RESULT: tenori=${tenoriTitles.size}, soprani=${sopraniTitles.size}")
    }

    @Test
    fun test04_studiedCheckboxes_persistAcrossAppRestart() {
        val prefsFirstSession = LeggioPreferences(context)
        prefsFirstSession.saveSelectedSection(VoiceSection.CONTRALTI)
        prefsFirstSession.saveStudiedPieceIds(
            VoiceSection.CONTRALTI,
            setOf("ave_verum", "locus_iste")
        )

        // Simulate closing and reopening the app with a brand-new Preferences reader
        val prefsSecondSession = LeggioPreferences(context)
        val reloadedSection = prefsSecondSession.loadSelectedSection()
        val reloadedStudied = prefsSecondSession.loadStudiedPieceIds(VoiceSection.CONTRALTI)

        assertEquals(VoiceSection.CONTRALTI, reloadedSection)
        assertEquals(setOf("ave_verum", "locus_iste"), reloadedStudied)
        println("TEST 4 RESULT: section=$reloadedSection, studied=$reloadedStudied")
    }

    @Test
    fun test05_may22_2027_2200_concertInProgress_neverNegativeCountdown() {
        val fakeNow = ItalyClock.toEpochMillis(2027, 5, 22, 22, 0)
        val state = LeggioUiState(
            selectedSection = VoiceSection.BASSI,
            fakeDateEnabled = true,
            fakeDateMillis = fakeNow
        )

        assertEquals(ConcertStatus.InProgress, state.concertStatus)
        assertEquals("Il concerto è in corso", context.getString(R.string.concert_live_title))
        assertNull(state.nextRehearsalOrEvent)
        assertNull(state.nextAbsenceTarget)
        val clamped = ItalyClock.computeCountdown(ChoirData.concertStartMillis, fakeNow)
        assertEquals(0L, clamped.days)
        assertEquals(0L, clamped.hours)
        assertEquals(0L, clamped.minutes)
        assertEquals(0L, clamped.seconds)
        println("TEST 5 RESULT: status=${state.concertStatus}, title=${context.getString(R.string.concert_live_title)}")
    }

    @Test
    fun test06_may23_2027_thankYouMessage_noNextRehearsal() {
        val fakeNow = ItalyClock.toEpochMillis(2027, 5, 23, 10, 0)
        val state = LeggioUiState(
            selectedSection = VoiceSection.SOPRANI,
            fakeDateEnabled = true,
            fakeDateMillis = fakeNow
        )

        assertEquals(ConcertStatus.Finished, state.concertStatus)
        assertNull("There must be no next rehearsal after the concert", state.nextRehearsalOrEvent)
        assertNull("There must be no absence target after the concert", state.nextAbsenceTarget)
        assertEquals("Grazie per aver cantato insieme", context.getString(R.string.concert_over_title))
        assertEquals(
            "Non ci sono prossime prove in calendario.",
            context.getString(R.string.concert_over_no_rehearsal)
        )
        println("TEST 6 RESULT: status=${state.concertStatus}, next=${state.nextRehearsalOrEvent}")
    }

    @Test
    fun test07_april30_2027_absenceMessageMentionsMay4() {
        val fakeNow = ItalyClock.toEpochMillis(2027, 4, 30, 18, 0)
        val state = LeggioUiState(
            selectedSection = VoiceSection.SOPRANI,
            fakeDateEnabled = true,
            fakeDateMillis = fakeNow
        )

        val target = state.nextAbsenceTarget
        assertNotNull(target)
        assertEquals("reh_2027_05_04", target!!.id)
        val msg = context.getString(
            R.string.absence_message_template,
            target.formattedFullDate,
            target.formattedTimeRange,
            target.location,
            VoiceSection.SOPRANI.displayName
        )
        assertTrue("Message must address Elena", msg.contains("Elena"))
        assertTrue("Message must mention martedì 4 maggio 2027, got: $msg", msg.contains("martedì 4 maggio 2027"))
        println("TEST 7 RESULT: $msg")
    }
}
