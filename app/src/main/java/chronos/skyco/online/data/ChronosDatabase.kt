package chronos.skyco.online.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PersonalEventEntity::class], version = 1, exportSchema = false)
abstract class ChronosDatabase : RoomDatabase() {
    abstract fun personalEventDao(): PersonalEventDao

    companion object {
        @Volatile
        private var instance: ChronosDatabase? = null

        fun getInstance(context: Context): ChronosDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChronosDatabase::class.java,
                    "chronos-local.db"
                ).build().also { instance = it }
            }
    }
}
