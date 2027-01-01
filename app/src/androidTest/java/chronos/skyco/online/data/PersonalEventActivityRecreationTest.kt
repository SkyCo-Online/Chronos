package chronos.skyco.online.data

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import chronos.skyco.online.MainActivity
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies that the production Room-backed event survives Activity recreation.
 *
 * This intentionally does not claim OS process-death coverage: recreation keeps
 * the application process alive and validates the Activity lifecycle boundary.
 */
@RunWith(AndroidJUnit4::class)
class PersonalEventActivityRecreationTest {
    @Test
    fun personalEventRemainsAvailableAfterMainActivityRecreation() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val repository = PersonalEventRepository(
            ChronosDatabase.getInstance(context).personalEventDao()
        )
        val title = "Activity recreation persistence"
        val date = LocalDate.of(2028, 2, 29)

        // Keep this test repeatable if a prior interrupted run left its fixture.
        repository.observeAll().first()
            .filter { it.title == title }
            .forEach { repository.delete(it.id) }

        repository.add(title, date)
        val scenario = ActivityScenario.launch(MainActivity::class.java)

        try {
            scenario.recreate()

            val restored = repository.observeAll().first()
                .single { it.title == title }
            assertEquals(date.toEpochDay(), restored.dateEpochDay)
        } finally {
            scenario.close()
            repository.observeAll().first()
                .filter { it.title == title }
                .forEach { repository.delete(it.id) }
        }
    }
}
