package chronos.skyco.online.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class CalendarEngineTest {
    private val fixtureYear = CalendarYear(
        bsYear = 2083,
        baisakh1Ad = LocalDate.of(2026, 4, 14),
        monthLengths = listOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        evidence = "verified",
        sources = "test-fixture",
        notes = "test fixture"
    )
    private val engine = CalendarEngine(listOf(fixtureYear))

    @Test
    fun convertsBaisakhFirstToGregorianAnchor() {
        assertEquals(
            LocalDate.of(2026, 4, 14),
            engine.toAd(bsYear = 2083, bsMonth = 1, bsDay = 1)
        )
    }

    @Test
    fun convertsGregorianDateBackToBs() {
        val mapping = engine.toBs(LocalDate.of(2026, 12, 27))
        assertEquals(BsDate(2083, 9, 12), mapping.bsDate)
    }

    @Test
    fun convertsLastDayOfYearInBothDirections() {
        val ad = engine.toAd(bsYear = 2083, bsMonth = 12, bsDay = 30)
        assertEquals(BsDate(2083, 12, 30), engine.toBs(ad).bsDate)
        assertEquals(LocalDate.of(2027, 4, 13), ad)
    }

    @Test
    fun rejectsInvalidMonthDay() {
        assertThrows(IllegalArgumentException::class.java) {
            engine.toAd(bsYear = 2083, bsMonth = 1, bsDay = 32)
        }
    }

    @Test
    fun rejectsDatesBeyondBundledRange() {
        assertThrows(IllegalArgumentException::class.java) {
            engine.toBs(LocalDate.of(2027, 4, 14))
        }
    }

    @Test
    fun preservesEvidenceLabel() {
        assertEquals("verified", engine.toBs(LocalDate.of(2026, 4, 14)).evidence)
    }

    @Test
    fun preservesSourceReferencesInBothConversionDirections() {
        val mapping = engine.toBs(LocalDate.of(2026, 12, 27))
        assertEquals("test-fixture", mapping.sources)
        assertEquals("test-fixture", engine.sourcesFor(2083))
    }

    @Test
    fun rejectsCalendarYearsWithoutSourceReferences() {
        assertThrows(IllegalArgumentException::class.java) {
            CalendarEngine(listOf(fixtureYear.copy(sources = " ")))
        }
    }
}
