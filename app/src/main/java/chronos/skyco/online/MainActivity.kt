package chronos.skyco.online

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import chronos.skyco.online.data.CalendarRepository
import chronos.skyco.online.data.PublicHolidayRepository
import chronos.skyco.online.ui.ChronosApp
import chronos.skyco.online.ui.ChronosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val calendarEngine = remember {
                runCatching { CalendarRepository.load(assets) }.getOrNull()
            }
            val publicHolidays = remember {
                runCatching { PublicHolidayRepository.load(assets) }.getOrDefault(emptyList())
            }
            ChronosTheme {
                ChronosApp(engine = calendarEngine, publicHolidays = publicHolidays)
            }
        }
    }
}
