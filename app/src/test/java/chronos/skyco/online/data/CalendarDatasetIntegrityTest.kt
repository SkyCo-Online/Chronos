package chronos.skyco.online.data

import chronos.skyco.online.core.calendar.CalendarEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Exercises the production calendar engine against the actual bundled CSV,
 * not a hand-written fixture. Every supported BS date must round-trip in both
 * directions and map to the next contiguous Gregorian day.
 */
class CalendarDatasetIntegrityTest {
    private fun loadBundledEngine(): CalendarEngine {
        // Gradle's :app:testDebugUnitTest task runs with the app module as its working directory.
        val csv = File("src/main/assets/calendar/calendar.csv")
        assertTrue("Bundled calendar CSV was not found at ${csv.absolutePath}", csv.isFile)

        val years = csv.readLines()
            .drop(1)
            .filter(String::isNotBlank)
            .map(::parseCalendarRow)

        return CalendarEngine(years)
    }

    @Test
    fun everyBundledDateRoundTripsInBothDirectionsAndIsContiguous() {
        val engine = loadBundledEngine()
        var previousAdDate: java.time.LocalDate? = null
        var datesChecked = 0

        for (year in engine.firstYear..engine.lastYear) {
            for (month in 1..12) {
                val monthDates = engine.datesInMonth(year, month)
                assertTrue("BS $year month $month must not be empty", monthDates.isNotEmpty())

                monthDates.forEach { mapping ->
                    val bs = mapping.bsDate

                    assertEquals(
                        "BS date failed AD conversion: $bs",
                        mapping.adDate,
                        engine.toAd(bs.year, bs.month, bs.day)
                    )
                    assertEquals(
                        "AD date failed BS conversion: ${mapping.adDate}",
                        bs,
                        engine.toBs(mapping.adDate).bsDate
                    )

                    previousAdDate?.let { previous ->
                        assertEquals(
                            "Gregorian mapping is not contiguous after $previous",
                            previous.plusDays(1),
                            mapping.adDate
                        )
                    }
                    previousAdDate = mapping.adDate
                    datesChecked++
                }
            }
        }

        assertEquals(
            "Every date from BS ${engine.firstYear} through ${engine.lastYear} must be present",
            (engine.firstYear..engine.lastYear).sumOf { year ->
                (1..12).sumOf { month -> engine.datesInMonth(year, month).size }
            },
            datesChecked
        )
        assertTrue("The bundled test must exercise more than 30,000 dates", datesChecked > 30_000)
    }

    @Test
    fun matchesIndependentPublishedConversionExamples() {
        val engine = loadBundledEngine()
        val referenceDates = listOf(
            Triple(2013, 2, 8) to java.time.LocalDate.of(1956, 5, 21),
            Triple(2051, 10, 1) to java.time.LocalDate.of(1995, 1, 15),
            Triple(2076, 6, 27) to java.time.LocalDate.of(2019, 10, 14),
            Triple(2077, 4, 4) to java.time.LocalDate.of(2020, 7, 19),
            Triple(2081, 3, 31) to java.time.LocalDate.of(2024, 7, 15)
        )

        referenceDates.forEach { (bsParts, expectedAd) ->
            val (year, month, day) = bsParts
            assertEquals(expectedAd, engine.toAd(year, month, day))
            assertEquals(
                chronos.skyco.online.core.calendar.BsDate(year, month, day),
                engine.toBs(expectedAd).bsDate
            )
        }
    }

    @Test
    fun rejectsTheGregorianDayImmediatelyAfterTheBundledRange() {
        val engine = loadBundledEngine()
        val lastDate = engine.datesInMonth(engine.lastYear, 12).last()

        assertThrows(IllegalArgumentException::class.java) {
            engine.toBs(lastDate.adDate.plusDays(1))
        }
    }

    @Test
    fun rejectsTheDayAfterTheLastBundledBsMonth() {
        val engine = loadBundledEngine()
        val lastDate = engine.datesInMonth(engine.lastYear, 12).last()

        assertThrows(IllegalArgumentException::class.java) {
            engine.toAd(lastDate.bsDate.year, lastDate.bsDate.month, lastDate.bsDate.day + 1)
        }
    }
}
