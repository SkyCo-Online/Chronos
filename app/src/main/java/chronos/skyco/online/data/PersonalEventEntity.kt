package chronos.skyco.online.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "personal_events", indices = [Index(value = ["date_epoch_day"])])
data class PersonalEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "date_epoch_day") val dateEpochDay: Long
)

@Dao
interface PersonalEventDao {
    @Query("SELECT * FROM personal_events ORDER BY date_epoch_day ASC, title COLLATE NOCASE ASC, id ASC")
    fun observeAll(): Flow<List<PersonalEventEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(event: PersonalEventEntity)

    @Query("DELETE FROM personal_events WHERE id = :id")
    suspend fun deleteById(id: Long)
}
