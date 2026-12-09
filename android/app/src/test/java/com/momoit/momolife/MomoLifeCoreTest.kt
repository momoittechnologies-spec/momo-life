package com.momoit.momolife

import com.momoit.momolife.core.RecordBucket
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.core.RecordStatus
import com.momoit.momolife.core.ReferenceClock
import com.momoit.momolife.data.ConfirmResult
import com.momoit.momolife.data.LifeRepository
import com.momoit.momolife.intelligence.DeterministicMockIntelligenceProvider
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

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
    fun repository_blocksStaleOrAmbiguousDraft_and_preventsDuplicateConfirm() {
        val repo = LifeRepository(ReferenceClock("2026-12-09T15:30:00+05:30"))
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
    fun repository_edit_complete_and_deleteWorkCorrectly() {
        val repo = LifeRepository()
        val edited = repo.editRecord("r6", "PSK Madhapur Updated", "New notes", telugu = false)
        assertNotNull(edited)
        assertEquals(2, edited!!.version)
        assertEquals("PSK Madhapur Updated", repo.findById("r6")!!.titleEn)

        val completed = repo.markCompleted("r2")
        assertEquals(RecordStatus.COMPLETED, completed!!.status)

        assertTrue(repo.deleteRecord("r6"))
        assertNull(repo.findById("r6"))
    }
}
