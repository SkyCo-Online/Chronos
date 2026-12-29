package chronos.skyco.online.data

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersonalEventRoomIntegrationTest {
    private lateinit var context: Context
    private val databaseName = "chronos-personal-events-integration-test.db"
    private var database: ChronosDatabase? = null

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(databaseName)
        database = openDatabase()
    }

    @After
    fun tearDown() {
        database?.close()
        database = null
        context.deleteDatabase(databaseName)
    }

    @Test
    fun eventsAreOrderedPersistedAcrossReopenAndDeletedFromObservedFlow() = runBlocking {
        val dao = requireNotNull(database).personalEventDao()
        val laterDate = LocalDate.of(2027, 3, 2).toEpochDay()
        val earlierDate = LocalDate.of(2027, 3, 1).toEpochDay()

        dao.insert(PersonalEventEntity(title = "Zeta", dateEpochDay = laterDate))
        dao.insert(PersonalEventEntity(title = "zulu", dateEpochDay = earlierDate))
        dao.insert(PersonalEventEntity(title = "Alpha", dateEpochDay = earlierDate))

        val orderedBeforeClose = dao.observeAll().first()
        assertEquals(
            listOf("Alpha", "zulu", "Zeta"),
            orderedBeforeClose.map { it.title }
        )

        val alphaId = orderedBeforeClose.first().id
        database?.close()
        database = null

        val reopenedDao = openDatabase().personalEventDao()
        val persisted = reopenedDao.observeAll().first()
        assertEquals(orderedBeforeClose, persisted)

        // Wait for the initial snapshot before deleting, so the next emission
        // must be delivered to this already-active Room Flow collector.
        val initialEmission = CompletableDeferred<List<PersonalEventEntity>>()
        val deletionEmission = CompletableDeferred<List<PersonalEventEntity>>()
        val observedUpdates = mutableListOf<List<PersonalEventEntity>>()
        val collector = launch(start = CoroutineStart.UNDISPATCHED) {
            reopenedDao.observeAll().collect { events ->
                observedUpdates += events
                when (observedUpdates.size) {
                    1 -> initialEmission.complete(events)
                    2 -> deletionEmission.complete(events)
                }
            }
        }

        try {
            assertEquals(
                listOf("Alpha", "zulu", "Zeta"),
                withTimeout(10_000) { initialEmission.await() }.map { it.title }
            )

            reopenedDao.deleteById(alphaId)

            assertEquals(
                listOf("zulu", "Zeta"),
                withTimeout(10_000) { deletionEmission.await() }.map { it.title }
            )
            assertEquals(2, observedUpdates.size)
        } finally {
            collector.cancel()
            collector.join()
        }
    }

    private fun openDatabase(): ChronosDatabase =
        Room.databaseBuilder(
            context,
            ChronosDatabase::class.java,
            databaseName
        ).allowMainThreadQueries().build().also { database = it }
}
