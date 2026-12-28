package chronos.skyco.online.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class DateCalculationsTest {
    private val bs2083 = CalendarYear(
        bsYear = 2083,
        baisakh1Ad = LocalDate.of(2026, 4, 14),
        monthLengths = listOf(31, 31, 32, 31, 31, 31, 30, 29, 30, 29, 30, 30),
        evidence = "verified",
        sources = "test-fixture",
        notes = "test fixture"
    )

    @Test
    fun calculatesGregorianAgeAndUpcomingBirthday() {
        val result = calculateAge(
            birthDate = LocalDate.of(2000, 5, 15),
            today = LocalDate.of(2026, 6, 20)
        )

        assertEquals(26, result.years)
        assertEquals(1, result.months)
        assertEquals(5, result.days)
        assertEquals(9_532L, result.totalDaysLived)
        assertEquals(LocalDate.of(2027, 5, 15), result.nextBirthday)
        assertEquals(329L, result.daysUntilNextBirthday)
    }

    @Test
    fun calculatesZeroDaysUntilBirthdayOnTheBirthday() {
        val birthday = LocalDate.of(2000, 5, 15)
        val result = calculateAge(birthday, birthday)

        assertEquals(0, result.years)
        assertEquals(0L, result.totalDaysLived)
        assertEquals(birthday, result.nextBirthday)
        assertEquals(0L, result.daysUntilNextBirthday)
    }

    @Test
    fun rejectsFutureBirthDates() {
        assertThrows(IllegalArgumentException::class.java) {
            calculateAge(LocalDate.of(2027, 1, 1), LocalDate.of(2026, 12, 31))
        }
    }

    @Test
    fun calculatesNextBsBirthdayFromBundledYearTable() {
        val bs2084 = bs2083.copy(
            bsYear = 2084,
            baisakh1Ad = LocalDate.of(2027, 4, 14)
        )
        val engine = CalendarEngine(listOf(bs2083, bs2084))

        val result = calculateAge(
            birthDate = BsDate(2083, 1, 1),
            engine = engine,
            today = LocalDate.of(2026, 4, 15)
        )

        assertEquals(0, result.years)
        assertEquals(0, result.months)
        assertEquals(1, result.days)
        assertEquals(LocalDate.of(2027, 4, 14), result.nextBirthday)
        assertEquals(364L, result.daysUntilNextBirthday)
    }

    @Test
    fun leavesBsBirthdayUnavailableWhenNextYearIsOutsideBundledRange() {
        val engine = CalendarEngine(listOf(bs2083))
        val result = calculateAge(
            birthDate = BsDate(2083, 1, 1),
            engine = engine,
            today = LocalDate.of(2026, 4, 15)
        )

        assertNull(result.nextBirthday)
        assertNull(result.daysUntilNextBirthday)
    }

    @Test
    fun calculatesDateDifferenceForReversedInputs() {
        val result = calculateDateDifference(
            firstDate = LocalDate.of(2024, 3, 1),
            secondDate = LocalDate.of(2024, 1, 31)
        )

        assertEquals(30L, result.totalDays)
        assertEquals(4L, result.fullWeeks)
        assertEquals(2L, result.remainingDays)
        assertEquals(0, result.years)
        assertEquals(1, result.months)
        assertEquals(1, result.days)
    }
}
