package chronos.skyco.online.data

import chronos.skyco.online.core.calendar.CalendarEngine
import java.time.LocalDate

enum class PersonalEventCalendar { BS, AD }

fun parsePersonalEventDate(
    input: String,
    calendar: PersonalEventCalendar,
    engine: CalendarEngine?
): LocalDate {
    val value = input.trim()
    require(value.matches(Regex("""\d{4}-\d{2}-\d{2}"""))) {
        "Date must use the YYYY-MM-DD format."
    }
    val parts = value.split('-').map(String::toInt)
    return when (calendar) {
        PersonalEventCalendar.AD -> LocalDate.of(parts[0], parts[1], parts[2])
        PersonalEventCalendar.BS -> {
            val calendarEngine = engine
                ?: throw IllegalArgumentException("Calendar data is unavailable.")
            calendarEngine.toAd(parts[0], parts[1], parts[2])
        }
    }
}
