package chronos.skyco.online.core.calendar

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class BsDate(val year: Int, val month: Int, val day: Int)

data class CalendarYear(
    val bsYear: Int,
    val baisakh1Ad: LocalDate,
    val monthLengths: List<Int>,
    val evidence: String,
    val sources: String,
    val notes: String
) {
    val daysInYear: Int get() = monthLengths.sum()
}

data class DateMapping(
    val bsDate: BsDate,
    val adDate: LocalDate,
    val evidence: String,
    val sources: String,
    val notes: String
)

/**
 * Converts BS and Gregorian dates using a year-by-year data table.
 * Dates outside the bundled table are rejected instead of being estimated.
 */
class CalendarEngine(yearData: List<CalendarYear>) {
    private val years = yearData.sortedBy(CalendarYear::bsYear)
    private val yearsByNumber = years.associateBy(CalendarYear::bsYear)

    val firstYear: Int get() = years.first().bsYear
    val lastYear: Int get() = years.last().bsYear

    init {
        require(years.isNotEmpty()) { "Calendar data is empty." }
        require(yearsByNumber.size == years.size) { "Duplicate BS year found." }

        years.forEach { year ->
            require(year.monthLengths.size == 12) {
                "BS ${year.bsYear} must contain 12 month lengths."
            }
            require(year.monthLengths.all { it in 29..32 }) {
                "BS ${year.bsYear} contains an invalid month length."
            }
            require(year.daysInYear in 365..366) {
                "BS ${year.bsYear} must contain 365 or 366 days."
            }
            require(year.evidence in setOf("verified", "consensus", "disputed")) {
                "Unknown evidence level for BS ${year.bsYear}."
            }
            require(year.sources.isNotBlank()) {
                "BS ${year.bsYear} must include source references."
            }
        }

        years.zipWithNext().forEach { (current, next) ->
            require(next.bsYear == current.bsYear + 1) {
                "Calendar data has a missing BS year between ${current.bsYear} and ${next.bsYear}."
            }
            require(next.baisakh1Ad == current.baisakh1Ad.plusDays(current.daysInYear.toLong())) {
                "Gregorian year anchors are not contiguous after BS ${current.bsYear}."
            }
        }
    }

    fun evidenceFor(bsYear: Int): String =
        yearsByNumber[bsYear]?.evidence
            ?: throw IllegalArgumentException("BS year $bsYear is outside the bundled range.")

    fun sourcesFor(bsYear: Int): String =
        yearsByNumber[bsYear]?.sources
            ?: throw IllegalArgumentException("BS year $bsYear is outside the bundled range.")

    fun toAd(bsYear: Int, bsMonth: Int, bsDay: Int): LocalDate {
        val year = yearsByNumber[bsYear]
            ?: throw IllegalArgumentException("BS year $bsYear is outside the bundled range.")

        require(bsMonth in 1..12) { "BS month must be between 1 and 12." }
        val monthLength = year.monthLengths[bsMonth - 1]
        require(bsDay in 1..monthLength) {
            "BS day must be between 1 and $monthLength for this month."
        }

        val precedingDays = year.monthLengths.take(bsMonth - 1).sum()
        return year.baisakh1Ad.plusDays((precedingDays + bsDay - 1).toLong())
    }

    fun toBs(adDate: LocalDate): DateMapping {
        val year = years.lastOrNull { !it.baisakh1Ad.isAfter(adDate) }
            ?: throw IllegalArgumentException("Date is earlier than the bundled calendar range.")

        val dayOfYear = ChronoUnit.DAYS.between(year.baisakh1Ad, adDate).toInt()
        require(dayOfYear in 0 until year.daysInYear) {
            "Date is later than the bundled calendar range."
        }

        var remaining = dayOfYear
        for ((index, monthLength) in year.monthLengths.withIndex()) {
            if (remaining < monthLength) {
                val bsDate = BsDate(year.bsYear, index + 1, remaining + 1)
                return DateMapping(
                    bsDate = bsDate,
                    adDate = adDate,
                    evidence = year.evidence,
                    sources = year.sources,
                    notes = year.notes
                )
            }
            remaining -= monthLength
        }

        error("Calendar month lengths did not cover the requested date.")
    }

    fun datesInMonth(bsYear: Int, bsMonth: Int): List<DateMapping> {
        val year = yearsByNumber[bsYear]
            ?: throw IllegalArgumentException("BS year $bsYear is outside the bundled range.")
        require(bsMonth in 1..12) { "BS month must be between 1 and 12." }

        return (1..year.monthLengths[bsMonth - 1]).map { day ->
            DateMapping(
                bsDate = BsDate(bsYear, bsMonth, day),
                adDate = toAd(bsYear, bsMonth, day),
                evidence = year.evidence,
                sources = year.sources,
                notes = year.notes
            )
        }
    }
}
