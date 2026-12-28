package chronos.skyco.online.data

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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

        reopenedDao.deleteById(alphaId)
        assertEquals(
            listOf("zulu", "Zeta"),
            reopenedDao.observeAll().first().map { it.title }
        )
    }

    private fun openDatabase(): ChronosDatabase =
        Room.databaseBuilder(
            context,
            ChronosDatabase::class.java,
            databaseName
        ).allowMainThreadQueries().build().also { database = it }
}
