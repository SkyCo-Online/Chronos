package chronos.skyco.online.data

import java.time.LocalDate
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PersonalEventRepositoryTest {
    private class RecordingDao : PersonalEventDao {
        val inserted = mutableListOf<PersonalEventEntity>()
        val deleted = mutableListOf<Long>()
        val events = MutableStateFlow<List<PersonalEventEntity>>(emptyList())

        override fun observeAll(): Flow<List<PersonalEventEntity>> = events

        suspend fun publish(events: List<PersonalEventEntity>) {
            this.events.emit(events)
        }

        override suspend fun insert(event: PersonalEventEntity) {
            inserted += event
        }

        override suspend fun deleteById(id: Long) {
            deleted += id
        }
    }

    @Test
    fun trimsEventTitleAndStoresTimezoneIndependentEpochDay() = runBlocking {
        val dao = RecordingDao()
        val repository = PersonalEventRepository(dao)
        val date = LocalDate.of(2027, 3, 1)

        repository.add("  Family appointment  ", date)

        assertEquals(
            listOf(PersonalEventEntity(title = "Family appointment", dateEpochDay = date.toEpochDay())),
            dao.inserted
        )
    }

    @Test
    fun rejectsBlankTitleWithoutWritingToDao() = runBlocking {
        val dao = RecordingDao()
        val repository = PersonalEventRepository(dao)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.add("   ", LocalDate.of(2027, 3, 1)) }
        }
        assertEquals(emptyList<PersonalEventEntity>(), dao.inserted)
    }

    @Test
    fun rejectsTitleLongerThanMaximumWithoutWritingToDao() = runBlocking {
        val dao = RecordingDao()
        val repository = PersonalEventRepository(dao)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                repository.add("x".repeat(PersonalEventRepository.MAX_TITLE_LENGTH + 1), LocalDate.of(2027, 3, 1))
            }
        }
        assertEquals(emptyList<PersonalEventEntity>(), dao.inserted)
    }

    @Test
    fun acceptsTitleAtMaximumLength() = runBlocking {
        val dao = RecordingDao()
        val repository = PersonalEventRepository(dao)
        val title = "x".repeat(PersonalEventRepository.MAX_TITLE_LENGTH)

        repository.add(title, LocalDate.of(2027, 3, 1))

        assertEquals(title, dao.inserted.single().title)
    }

    @Test
    fun delegatesDeletionByStableDatabaseId() = runBlocking {
        val dao = RecordingDao()
        val repository = PersonalEventRepository(dao)

        repository.delete(42L)

        assertEquals(listOf(42L), dao.deleted)
    }

    @Test
    fun exposesLivePersonalEventUpdatesFromDao() = runBlocking {
        val dao = RecordingDao()
        val repository = PersonalEventRepository(dao)
        val initial = repository.observeAll().first()
        val updated = listOf(
            PersonalEventEntity(id = 7L, title = "Family appointment", dateEpochDay = LocalDate.of(2027, 3, 1).toEpochDay())
        )
        val existingSubscriber = async(start = CoroutineStart.UNDISPATCHED) {
            repository.observeAll().first { it == updated }
        }

        dao.publish(updated)

        assertEquals(emptyList<PersonalEventEntity>(), initial)
        assertEquals(updated, existingSubscriber.await())
    }
}
