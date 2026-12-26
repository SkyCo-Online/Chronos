package chronos.skyco.online.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarRepositoryTest {
    @Test
    fun readsSourceIdentifierFromCsvColumn() {
        val row = "2083,2026-04-14,31,31,32,31,31,31,30,29,30,29,30,30,verified,npns-panchang-2083 open-datasets,checked against the national panchang; 8/20 open datasets agree"
        val parsed = parseCalendarRow(row)

        assertEquals("npns-panchang-2083 open-datasets", parsed.sources)
        assertEquals("checked against the national panchang; 8/20 open datasets agree", parsed.notes)
        assertEquals(2083, parsed.bsYear)
    }
}
