package chronos.skyco.online.data

import chronos.skyco.online.core.calendar.CalendarEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class PublicHolidayRepositoryTest {
    private fun loadBundledEngine(): CalendarEngine {
        val csv = File("src/main/assets/calendar/calendar.csv")
        assertTrue("Bundled calendar CSV was not found at ${csv.absolutePath}", csv.isFile)
        val years = csv.readLines()
            .drop(1)
            .filter(String::isNotBlank)
            .map(::parseCalendarRow)
        return CalendarEngine(years)
    }

    private fun loadBundledHolidays(): List<PublicHoliday> {
        val file = File("src/main/assets/calendar/public_holidays_2083.txt")
        assertTrue("2083 public-holiday asset was not found at ${file.absolutePath}", file.isFile)
        return PublicHolidayRepository.parse(file.readLines(), loadBundledEngine())
    }

    @Test
    fun loadsAllThirtySevenRowsAndKeepsPendingDatesUnassigned() {
        val holidays = loadBundledHolidays()
        assertEquals(39, holidays.size)
        assertEquals(37, holidays.count { it.dateStatus == PublicHolidayDateStatus.FIXED })
        assertEquals(2, holidays.count { it.dateStatus == PublicHolidayDateStatus.TO_BE_ANNOUNCED })

        holidays.filter { it.dateStatus == PublicHolidayDateStatus.TO_BE_ANNOUNCED }.forEach {
            assertNull(it.bsStart)
            assertNull(it.bsEnd)
            assertNull(it.adStart)
            assertNull(it.adEnd)
        }
    }

    @Test
    fun everyFixedHolidayGregorianDateMatchesTheBundledBsCalendarEngine() {
        val engine = loadBundledEngine()
        val fixed = loadBundledHolidays().filter { it.dateStatus == PublicHolidayDateStatus.FIXED }

        fixed.forEach { holiday ->
            val bsStart = requireNotNull(holiday.bsStart)
            val bsEnd = requireNotNull(holiday.bsEnd)
            val adStart = requireNotNull(holiday.adStart)
            val adEnd = requireNotNull(holiday.adEnd)

            assertEquals("${holiday.id} BS start does not match its published AD date",
                adStart, engine.toAd(bsStart.year, bsStart.month, bsStart.day))
            assertEquals("${holiday.id} BS end does not match its published AD date",
                adEnd, engine.toAd(bsEnd.year, bsEnd.month, bsEnd.day))
        }
    }

    @Test
    fun keepsDashainAndTiharAsTheirPublishedMultiDayRanges() {
        val holidays = loadBundledHolidays().associateBy(PublicHoliday::id)
        val dashain = requireNotNull(holidays["dashain-holiday"])
        val tihar = requireNotNull(holidays["tihar-holiday"])

        assertEquals(LocalDate.of(2026, 10, 17), dashain.adStart)
        assertEquals(LocalDate.of(2026, 10, 23), dashain.adEnd)
        assertEquals(7, ChronoUnit.DAYS.between(requireNotNull(dashain.adStart), requireNotNull(dashain.adEnd)).toInt() + 1)

        assertEquals(LocalDate.of(2026, 11, 8), tihar.adStart)
        assertEquals(LocalDate.of(2026, 11, 12), tihar.adEnd)
        assertEquals(5, ChronoUnit.DAYS.between(requireNotNull(tihar.adStart), requireNotNull(tihar.adEnd)).toInt() + 1)
    }

    @Test
    fun includesLaterAnnouncementsAndKeepsFederalSiruwaDatePending() {
        val holidays = loadBundledHolidays().associateBy(PublicHoliday::id)

        assertEquals(LocalDate.of(2026, 5, 28), holidays["eid-al-adha"]?.adStart)
        assertEquals(LocalDate.of(2026, 6, 20), holidays["bhoto-jatra"]?.adStart)
        assertEquals(LocalDate.of(2026, 8, 26), holidays["muhammad-jayanti"]?.adStart)
        assertEquals(LocalDate.of(2026, 11, 24), holidays["guru-nanak-jayanti"]?.adStart)

        val federalSiruwa = requireNotNull(holidays["saruwa-pawani"])
        assertEquals(PublicHolidayDateStatus.TO_BE_ANNOUNCED, federalSiruwa.dateStatus)
        assertNull(federalSiruwa.adStart)

        assertEquals(LocalDate.of(2026, 4, 15), holidays["saruwa-pawani-koshi"]?.adStart)
        assertEquals(LocalDate.of(2026, 4, 15), holidays["saruwa-pawani-madhesh"]?.adStart)
    }

    @Test
    fun retainsLimitedAndRegionalAudienceNotes() {
        val holidays = loadBundledHolidays().associateBy(PublicHoliday::id)

        assertEquals(PublicHolidayCoverage.LIMITED, holidays["indra-jatra"]?.coverage)
        assertTrue(holidays["indra-jatra"]?.remark.orEmpty().contains("Kathmandu Valley"))
        assertEquals(PublicHolidayCoverage.REGIONAL, holidays["fagu-purnima"]?.coverage)
        assertEquals(PublicHolidayCoverage.REGIONAL, holidays["terai-holi"]?.coverage)
        assertEquals(PublicHolidayCoverage.REGIONAL, holidays["saruwa-pawani-koshi"]?.coverage)
        assertEquals(PublicHolidayCoverage.REGIONAL, holidays["saruwa-pawani-madhesh"]?.coverage)
    }

    @Test
    fun rejectsRowsThatAssignAGuessedDateToAnUnannouncedHoliday() {
        val lines = File("src/main/assets/calendar/public_holidays_2083.txt").readLines().toMutableList()
        val row = lines.indexOfFirst { it.startsWith("eid-al-fitr|") }
        assertTrue(row > 0)
        lines[row] = lines[row].replace("Eid al-Fitr|||||TO_BE_ANNOUNCED", "Eid al-Fitr|2083-12-01|2083-12-01|2027-03-15|2027-03-15|TO_BE_ANNOUNCED")

        assertThrows(IllegalArgumentException::class.java) {
            PublicHolidayRepository.parse(lines, loadBundledEngine())
        }
    }

    @Test
    fun rejectsNonCanonicalBsDateStrings() {
        val lines = File("src/main/assets/calendar/public_holidays_2083.txt").readLines().toMutableList()
        val row = lines.indexOfFirst { it.startsWith("new-year|") }
        assertTrue(row > 0)
        val columns = lines[row].split('|').toMutableList()
        columns[2] = "2083-1-1"
        lines[row] = columns.joinToString("|")

        assertThrows(IllegalArgumentException::class.java) {
            PublicHolidayRepository.parse(lines, loadBundledEngine())
        }
    }

    @Test
    fun rejectsImpossibleBsMonthNumbers() {
        val lines = File("src/main/assets/calendar/public_holidays_2083.txt").readLines().toMutableList()
        val row = lines.indexOfFirst { it.startsWith("new-year|") }
        assertTrue(row > 0)
        val columns = lines[row].split('|').toMutableList()
        columns[2] = "2083-13-01"
        lines[row] = columns.joinToString("|")

        assertThrows(IllegalArgumentException::class.java) {
            PublicHolidayRepository.parse(lines, loadBundledEngine())
        }
    }

    @Test
    fun rejectsHolidayRangesWhoseBsEndPrecedesTheirStart() {
        val lines = File("src/main/assets/calendar/public_holidays_2083.txt").readLines().toMutableList()
        val row = lines.indexOfFirst { it.startsWith("dashain-holiday|") }
        assertTrue(row > 0)
        val columns = lines[row].split('|').toMutableList()
        columns[2] = "2083-07-07"
        columns[3] = "2083-07-01"
        lines[row] = columns.joinToString("|")

        assertThrows(IllegalArgumentException::class.java) {
            PublicHolidayRepository.parse(lines, loadBundledEngine())
        }
    }
    @Test
    fun rejectsBsDayBeyondTheActualBundledMonthLength() {
        val lines = File("src/main/assets/calendar/public_holidays_2083.txt").readLines().toMutableList()
        val row = lines.indexOfFirst { it.startsWith("new-year|") }
        assertTrue(row > 0)
        val engine = loadBundledEngine()
        val month = (1..12).first { candidate ->
            runCatching { engine.toAd(2083, candidate, 32) }.isFailure
        }
        val maxDay = (1..32).last { day ->
            runCatching { engine.toAd(2083, month, day) }.isSuccess
        }
        val columns = lines[row].split('|').toMutableList()
        columns[2] = "2083-" + month.toString().padStart(2, '0') + "-" + (maxDay + 1).toString().padStart(2, '0')
        lines[row] = columns.joinToString("|")

        assertThrows(IllegalArgumentException::class.java) {
            PublicHolidayRepository.parse(lines, engine)
        }
    }
}
