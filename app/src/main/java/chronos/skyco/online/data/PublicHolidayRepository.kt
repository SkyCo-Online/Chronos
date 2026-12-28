package chronos.skyco.online.data

import android.content.res.AssetManager
import chronos.skyco.online.core.calendar.BsDate
import java.time.LocalDate

enum class PublicHolidayDateStatus {
    FIXED,
    TO_BE_ANNOUNCED
}

enum class PublicHolidayCoverage {
    NATIONAL,
    REGIONAL,
    LIMITED
}

data class PublicHoliday(
    val id: String,
    val name: String,
    val bsStart: BsDate?,
    val bsEnd: BsDate?,
    val adStart: LocalDate?,
    val adEnd: LocalDate?,
    val dateStatus: PublicHolidayDateStatus,
    val coverage: PublicHolidayCoverage,
    val remark: String,
    val sourceId: String
)

/**
 * Loads an offline, source-labelled snapshot of Nepal's 2083 BS public-holiday notice.
 * Dates announced later by the authority remain undated until a reviewed dataset update.
 */
object PublicHolidayRepository {
    private const val ASSET_PATH = "calendar/public_holidays_2083.txt"
    private const val EXPECTED_HEADER =
        "id|name|bs_start|bs_end|ad_start|ad_end|date_status|coverage|remark|source_id"

    fun load(assets: AssetManager): List<PublicHoliday> =
        assets.open(ASSET_PATH).bufferedReader().use { reader ->
            parse(reader.readLines(), CalendarRepository.load(assets))
        }

    internal fun parse(lines: List<String>, calendarEngine: chronos.skyco.online.core.calendar.CalendarEngine): List<PublicHoliday> {
        require(lines.firstOrNull() == EXPECTED_HEADER) {
            "Public-holiday data has an unexpected or missing header."
        }

        val records = lines.drop(1)
            .filter(String::isNotBlank)
            .mapIndexed { index, line ->
                val columns = line.split('|')
                require(columns.size == 10) {
                    "Malformed public-holiday row ${index + 2}: expected 10 fields."
                }

                val dateStatus = PublicHolidayDateStatus.valueOf(columns[6])
                val bsStart = columns[2].toBsDateOrNull()
                val bsEnd = columns[3].toBsDateOrNull()
                val adStart = columns[4].toLocalDateOrNull()
                val adEnd = columns[5].toLocalDateOrNull()

                if (dateStatus == PublicHolidayDateStatus.FIXED) {
                    require(bsStart != null && bsEnd != null && adStart != null && adEnd != null) {
                        "Fixed public-holiday row ${index + 2} must include BS and AD start/end dates."
                    }
                    require(compareValuesBy(bsEnd, bsStart, BsDate::year, BsDate::month, BsDate::day) >= 0) {
                        "Public-holiday row ${index + 2} ends before its BS start date."
                    }
                    try {
                        require(calendarEngine.toAd(bsStart.year, bsStart.month, bsStart.day) == adStart) {
                            "Public-holiday row ${index + 2} BS start does not match its Gregorian date."
                        }
                        require(calendarEngine.toAd(bsEnd.year, bsEnd.month, bsEnd.day) == adEnd) {
                            "Public-holiday row ${index + 2} BS end does not match its Gregorian date."
                        }
                    } catch (error: IllegalArgumentException) {
                        throw IllegalArgumentException(
                            "Public-holiday row ${index + 2} contains a BS date outside the supported calendar or month length.",
                            error
                        )
                    }
                    require(!adEnd.isBefore(adStart)) {
                        "Public-holiday row ${index + 2} ends before its Gregorian start date."
                    }
                } else {
                    require(bsStart == null && bsEnd == null && adStart == null && adEnd == null) {
                        "Undated public-holiday row ${index + 2} must not contain guessed dates."
                    }
                }

                PublicHoliday(
                    id = columns[0].also { require(it.isNotBlank()) { "Public-holiday id is blank." } },
                    name = columns[1].also { require(it.isNotBlank()) { "Public-holiday name is blank." } },
                    bsStart = bsStart,
                    bsEnd = bsEnd,
                    adStart = adStart,
                    adEnd = adEnd,
                    dateStatus = dateStatus,
                    coverage = PublicHolidayCoverage.valueOf(columns[7]),
                    remark = columns[8].also { require(it.isNotBlank()) { "Public-holiday remark is blank." } },
                    sourceId = columns[9].also { require(it.isNotBlank()) { "Public-holiday source id is blank." } }
                )
            }

        require(records.isNotEmpty()) { "Public-holiday catalogue is empty." }
        require(records.map(PublicHoliday::id).distinct().size == records.size) {
            "Public-holiday catalogue contains duplicate ids."
        }
        return records
    }

    private fun String.toBsDateOrNull(): BsDate? {
        if (isBlank()) return null
        require(matches(Regex("""\d{4}-\d{2}-\d{2}"""))) {
            "BS date must use the canonical YYYY-MM-DD format."
        }
        val parts = split('-').map(String::toInt)
        val date = BsDate(parts[0], parts[1], parts[2])
        require(date.year > 0 && date.month in 1..12 && date.day in 1..32) {
            "BS date contains an invalid year, month or day."
        }
        return date
    }

    private fun String.toLocalDateOrNull(): LocalDate? =
        takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }
}
