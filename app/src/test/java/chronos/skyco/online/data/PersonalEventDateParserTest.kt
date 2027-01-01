package chronos.skyco.online.data

import chronos.skyco.online.core.calendar.CalendarEngine
import java.io.File
import java.time.DateTimeException
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalEventDateParserTest {
    @Test
    fun parsesGregorianIsoDate() {
        assertEquals(
            LocalDate.of(2027, 3, 1),
            parsePersonalEventDate("2027-03-01", PersonalEventCalendar.AD, engine = null)
        )
    }

    @Test
    fun convertsBikramDateThroughBundledCalendarEngine() {
        val engine = loadBundledEngine()
        assertEquals(
            engine.toAd(2083, 1, 1),
            parsePersonalEventDate("2083-01-01", PersonalEventCalendar.BS, engine)
        )
    }

    @Test
    fun rejectsNonCanonicalDateInput() {
        assertThrows(IllegalArgumentException::class.java) {
            parsePersonalEventDate("2027-3-01", PersonalEventCalendar.AD, engine = null)
        }
    }

    @Test
    fun rejectsImpossibleGregorianDate() {
        assertThrows(DateTimeException::class.java) {
            parsePersonalEventDate("2027-02-29", PersonalEventCalendar.AD, engine = null)
        }
    }

    @Test
    fun rejectsBikramDateOutsideBundledSupportedRange() {
        val engine = loadBundledEngine()
        assertThrows(IllegalArgumentException::class.java) {
            parsePersonalEventDate("2084-01-01", PersonalEventCalendar.BS, engine)
        }
    }

    @Test
    fun rejectsBikramDateWhenCalendarDataIsUnavailable() {
        assertThrows(IllegalArgumentException::class.java) {
            parsePersonalEventDate("2083-01-01", PersonalEventCalendar.BS, engine = null)
        }
    }

    private fun loadBundledEngine(): CalendarEngine {
        val csv = File("src/main/assets/calendar/calendar.csv")
        assertTrue("Calendar CSV was not found at ${csv.absolutePath}", csv.isFile)
        val years = csv.readLines().drop(1).filter(String::isNotBlank).map(::parseCalendarRow)
        return CalendarEngine(years)
    }

    @Test
    fun trimsSurroundingWhitespaceFromGregorianDate() {
        assertEquals(
            LocalDate.of(2027, 3, 1),
            parsePersonalEventDate(" 2027-03-01 ", PersonalEventCalendar.AD, engine = null)
        )
    }

    @Test
    fun rejectsBikramDayBeyondMaximumPossibleMonthLength() {
        val engine = loadBundledEngine()
        assertThrows(IllegalArgumentException::class.java) {
            parsePersonalEventDate("2083-01-33", PersonalEventCalendar.BS, engine)
        }
    }
}
