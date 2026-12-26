package chronos.skyco.online.data

import android.content.res.AssetManager
import chronos.skyco.online.core.calendar.CalendarEngine
import chronos.skyco.online.core.calendar.CalendarYear
import java.time.LocalDate

object CalendarRepository {
    fun load(assets: AssetManager): CalendarEngine {
        val yearRows = assets.open("calendar/calendar.csv").bufferedReader().use { reader ->
            reader.readLines()
                .drop(1)
                .filter(String::isNotBlank)
                .map(::parseCalendarRow)
        }
        return CalendarEngine(yearRows)
    }
}

internal fun parseCalendarRow(line: String): CalendarYear {
        val columns = line.split(',')
        require(columns.size >= 17) { "Malformed calendar CSV row: $line" }

        return CalendarYear(
            bsYear = columns[0].toInt(),
            baisakh1Ad = LocalDate.parse(columns[1]),
            monthLengths = columns.subList(2, 14).map(String::toInt),
            evidence = columns[14],
            sources = columns[15],
            notes = columns.drop(16).joinToString(",")
        )
}
