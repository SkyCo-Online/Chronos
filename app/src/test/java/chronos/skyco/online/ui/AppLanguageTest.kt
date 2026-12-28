package chronos.skyco.online.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {
    @Test
    fun translatesUiLabelsAndDateMonths() {
        assertEquals("पात्रो", AppLanguage.NEPALI.localize("Calendar"))
        assertEquals("वैशाख", AppLanguage.NEPALI.localize("Baisakh"))
        assertEquals("January", AppLanguage.ENGLISH.localize("January"))
    }

    @Test
    fun rendersNepaliNumeralsAndCalendarLabels() {
        assertEquals("वि.सं. २०८३-०९-१२", AppLanguage.NEPALI.localize("BS 2083-09-12"))
        assertEquals("2083-09-12", "२०८३-०९-१२".toWesternDigits())
    }

    @Test
    fun supportsStoredLanguageFallback() {
        assertEquals(AppLanguage.NEPALI, AppLanguage.fromStorage("ne"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromStorage("unknown"))
    }
}
