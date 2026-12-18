package com.vinithreddybanda.neptune.core.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TrackEntity::class, ListeningEventEntity::class],
    version = 1,
    exportSchema = true
)
abstract class NeptuneDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao

    companion object {
        @Volatile private var instance: NeptuneDatabase? = null

        fun getInstance(context: Context): NeptuneDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NeptuneDatabase::class.java,
                    "neptunes-library.db"
                ).setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .build()
                    .also { instance = it }
            }
    }
}
