package com.momoit.momolife

import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.core.PrivacyLogger
import com.momoit.momolife.core.RecordBucket
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.core.RecordStatus
import com.momoit.momolife.core.ReferenceClock
import com.momoit.momolife.core.ThemePreference
import com.momoit.momolife.data.ConfirmResult
import com.momoit.momolife.data.InMemoryVaultStore
import com.momoit.momolife.data.LifeRepository
import com.momoit.momolife.data.PersistedAppPrefs
import com.momoit.momolife.intelligence.DeterministicMockIntelligenceProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.TimeZone

class MomoLifeCoreTest {

    @Test
    fun referenceClock_december9_2026_isWednesday_and_derivesOverdueAt1530() {
        val clock = ReferenceClock("2026-12-09T15:30:00+05:30")
        val snap = clock.snapshot()
        assertTrue(snap.formattedDateEn.startsWith("Wednesday, 9 Dec 2026"))
        assertEquals("Good afternoon", snap.greetingEn)

        val twoPmBucket = clock.classifyBucket(LocalDate.of(2026, 12, 9), LocalTime.of(14, 0), RecordStatus.ACTIVE, RecordKind.RENEWAL)
        val fiveThirtyBucket = clock.classifyBucket(LocalDate.of(2026, 12, 9), LocalTime.of(17, 30), RecordStatus.ACTIVE, RecordKind.TASK)
        assertEquals(RecordBucket.OVERDUE, twoPmBucket)
        assertEquals(RecordBucket.TODAY, fiveThirtyBucket)
    }

    @Test
    fun referenceClock_at0941_twoPmIsNotOverdue() {
        val clock = ReferenceClock("2026-12-09T09:41:00+05:30")
        val snap = clock.snapshot()
        assertTrue(snap.formattedDateEn.startsWith("Wednesday, 9 Dec 2026"))
        assertEquals("Good morning", snap.greetingEn)

        val twoPmBucket = clock.classifyBucket(LocalDate.of(2026, 12, 9), LocalTime.of(14, 0), RecordStatus.ACTIVE, RecordKind.RENEWAL)
        assertEquals(RecordBucket.TODAY, twoPmBucket)
    }

    @Test
    fun referenceClock_nearMidnight_generatesStrictlyFutureSlotsWithoutPastOrQuietHours() {
        val clock = ReferenceClock("2026-12-09T23:55:00+05:30")
        val snap = clock.snapshot()
        val slots = clock.suggestReplanSlots()

        assertEquals(3, slots.size)
        slots.forEach { slot ->
            assertTrue("Expected slot ${slot.zonedDateTime} strictly after 23:55", slot.zonedDateTime.isAfter(snap.zonedNow))
            assertTrue("Expected all slots on 2026-12-10 near 23:55", slot.date == LocalDate.of(2026, 12, 10))
            assertTrue("Expected slot outside quiet hours (07:00..22:00)", slot.time.hour in 7..21)
            assertFalse("Never label a slot 'free' without calendar verification", slot.labelEn.contains("free", ignoreCase = true))
            assertFalse("Never label a Telugu slot 'ఖాళీ' without calendar verification", slot.labelTe.contains("ఖాళీ"))
        }
        assertEquals(LocalTime.of(8, 30), slots[0].time)
        assertTrue(slots[0].labelEn.startsWith("Tomorrow · 8:30 AM"))
    }

    @Test
    fun referenceClock_justAfterMidnight_and_yearEndMidnight_rollOverCorrectly() {
        val postMidnight = ReferenceClock("2026-12-10T00:05:00+05:30")
        val morningSlots = postMidnight.suggestReplanSlots()
        assertEquals(LocalDate.of(2026, 12, 10), morningSlots.first().date)
        assertEquals(LocalTime.of(8, 30), morningSlots.first().time)
        assertTrue(morningSlots.first().labelEn.startsWith("Today · 8:30 AM"))

        val nyZone = ZoneId.of("America/New_York")
        val nyeInstant = Instant.parse("2027-01-01T04:50:00Z") // 23:50 EST on 2026-12-31
        val nyeClock = ReferenceClock(Clock.fixed(nyeInstant, nyZone))
        val nyeSlots = nyeClock.suggestReplanSlots()
        assertEquals(LocalDate.of(2027, 1, 1), nyeSlots.first().date)
        assertEquals(nyZone, nyeSlots.first().zonedDateTime.zone)
    }

    @Test
    fun referenceClock_defaultHonorsDeviceTimeZone() {
        val original = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
            val clock = ReferenceClock()
            assertEquals(ZoneId.of("America/Los_Angeles"), clock.zoneId)
            val slots = clock.suggestReplanSlots()
            assertEquals(3, slots.size)
            assertTrue(slots.all { it.zonedDateTime.zone == ZoneId.of("America/Los_Angeles") })
            assertTrue(slots.all { it.zonedDateTime.isAfter(clock.snapshot().zonedNow) })
        } finally {
            TimeZone.setDefault(original)
        }
    }

    @Test
    fun replan_withTwoRemindersAandB_reschedulesOnlyB_and_dismissChangesNeither() = runBlocking {
        val clock = ReferenceClock("2026-12-09T15:30:00+05:30")
        val repo = LifeRepository(clock)
        repo.load()

        val initialA = repo.findById("r1")!!
        val initialB = repo.findById("r2")!!
        val slots = clock.suggestReplanSlots()
        val chosenSlot = slots.last() // Tomorrow 8:30 AM

        // Dismiss simulation: no reschedule issued -> neither changes
        assertEquals(initialA, repo.findById("r1"))
        assertEquals(initialB, repo.findById("r2"))

        // Confirm reschedule on B -> only B changes
        val updatedB = repo.reschedule("r2", chosenSlot.date, chosenSlot.time)
        assertNotNull(updatedB)
        assertEquals(chosenSlot.date, repo.findById("r2")!!.dueDate)
        assertEquals(chosenSlot.time, repo.findById("r2")!!.dueTime)
        assertEquals(initialB.version + 1, repo.findById("r2")!!.version)

        // Reminder A remains completely untouched
        assertEquals(initialA, repo.findById("r1"))
        assertEquals(LocalDate.of(2026, 12, 9), repo.findById("r1")!!.dueDate)
        assertEquals(LocalTime.of(14, 0), repo.findById("r1")!!.dueTime)
    }

    @Test
    fun intelligence_stripsIsoTimestamps_and_parsesTeluguLoanInPaise() {
        val ai = DeterministicMockIntelligenceProvider()
        val clock = ReferenceClock("2026-12-09T15:30:00+05:30")

        val (recharge, _) = ai.interpret("Airtel prepaid recharge ₹299 on 2026-12-09T18:00:00+05:30")
        assertEquals(RecordKind.RENEWAL, recharge.kind)
        assertFalse(recharge.title.contains("2026-12-09"))
        assertEquals("299.00", recharge.amountStr)
        val summary = ai.humanSummary(recharge, clock, telugu = false)
        assertTrue(summary.contains("today at 6:00 PM"))

        val (loan, _) = ai.interpret("స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను")
        assertEquals(RecordKind.LOAN, loan.kind)
        assertEquals("2000.00", loan.amountStr)
    }

    @Test
    fun repository_blocksStaleOrAmbiguousDraft_and_preventsDuplicateConfirm() = runBlocking {
        val repo = LifeRepository(ReferenceClock("2026-12-09T15:30:00+05:30"))
        repo.load()
        val ai = DeterministicMockIntelligenceProvider()

        val (ambig, _) = ai.interpret("Remind me tomorrow evening to book gas cylinder")
        assertTrue(ambig.ambiguous)
        assertTrue(repo.confirmDraft(ambig) is ConfirmResult.ValidationFailed)

        val (valid, _) = ai.interpret("Pay water bill ₹650 on 2026-12-11T09:00:00+05:30")
        val stale = valid.copy(source = "changed text", stale = true)
        assertTrue(repo.confirmDraft(stale) is ConfirmResult.ValidationFailed)

        val before = repo.allRecords().size
        val first = repo.confirmDraft(valid)
        assertTrue(first is ConfirmResult.Saved)
        assertEquals(before + 1, repo.allRecords().size)

        val second = repo.confirmDraft(valid)
        assertTrue(second is ConfirmResult.DuplicateIgnored)
        assertEquals(before + 1, repo.allRecords().size)
    }

    @Test
    fun repository_persistsAcrossReload_includingEditDeletePrefsAndDraftIdempotency() = runBlocking {
        val sharedStore = InMemoryVaultStore(LifeRepository.sampleRecords())
        val ai = DeterministicMockIntelligenceProvider()
        val clock = ReferenceClock("2026-12-09T15:30:00+05:30")

        val repo1 = LifeRepository(clock, sharedStore)
        repo1.load()
        val (waterDraft, _) = ai.interpret("Pay water bill ₹450 on 2026-12-10T09:00:00+05:30")
        val saved = repo1.confirmDraft(waterDraft)
        assertTrue(saved is ConfirmResult.Saved)
        val savedId = (saved as ConfirmResult.Saved).record.id

        val edited = repo1.editRecord("r6", "PSK Madhapur Updated", "New notes", telugu = false)
        assertEquals(2, edited!!.version)
        assertTrue(repo1.deleteRecord("r5"))
        repo1.savePreferences(
            PersistedAppPrefs(
                userName = "Sita",
                language = AppLanguage.TE,
                themePreference = ThemePreference.DARK,
                comfortMode = true,
                onboarded = true
            )
        )

        val repo2 = LifeRepository(clock, sharedStore)
        val loadedPrefs = repo2.load()
        assertTrue(loadedPrefs.onboarded)
        assertEquals("Sita", loadedPrefs.userName)
        assertEquals(AppLanguage.TE, loadedPrefs.language)
        assertEquals(ThemePreference.DARK, loadedPrefs.themePreference)
        assertTrue(loadedPrefs.comfortMode)

        assertNotNull(repo2.findById(savedId))
        assertEquals("PSK Madhapur Updated", repo2.findById("r6")!!.titleEn)
        assertEquals(2, repo2.findById("r6")!!.version)
        assertNull(repo2.findById("r5"))

        val replay = repo2.confirmDraft(waterDraft)
        assertTrue(replay is ConfirmResult.DuplicateIgnored)
        assertEquals(savedId, (replay as ConfirmResult.DuplicateIgnored).existingRecordId)
    }

    @Test
    fun privacyLogger_stripsSensitiveFieldsAndDisallowedKeys() {
        val line = PrivacyLogger.formatSafeLine(
            event = "record_confirmed",
            metadata = mapOf(
                "recordId" to "r_1234",
                "title" to "Airtel prepaid secret",
                "source" to "MH-9021-4829",
                "amount" to "2000"
            )
        )
        assertTrue(line.contains("event=record_confirmed"))
        assertTrue(line.contains("recordId=r_1234"))
        assertFalse(line.contains("Airtel"))
        assertFalse(line.contains("4829"))
        assertFalse(line.contains("2000"))
    }
}
