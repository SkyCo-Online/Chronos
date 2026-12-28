package chronos.skyco.online.data

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class PersonalEventRepository(private val dao: PersonalEventDao) {
    fun observeAll(): Flow<List<PersonalEventEntity>> = dao.observeAll()

    suspend fun add(title: String, date: LocalDate) {
        val normalizedTitle = title.trim()
        require(normalizedTitle.isNotEmpty()) { "Enter an event name." }
        require(normalizedTitle.length <= MAX_TITLE_LENGTH) {
            "Event names must be ${MAX_TITLE_LENGTH} characters or fewer."
        }
        dao.insert(PersonalEventEntity(title = normalizedTitle, dateEpochDay = date.toEpochDay()))
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    companion object {
        const val MAX_TITLE_LENGTH = 80
    }
}
