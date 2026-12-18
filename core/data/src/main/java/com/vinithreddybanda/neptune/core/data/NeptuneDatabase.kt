package com.vinithreddybanda.neptune.core.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TrackEntity::class, ListeningEventEntity::class, CachedLyricsEntity::class],
    version = 2,
    exportSchema = true
)
abstract class NeptuneDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun lyricsDao(): LyricsDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS lyrics_cache (" +
                        "trackId TEXT NOT NULL PRIMARY KEY, " +
                        "provider TEXT NOT NULL, " +
                        "format TEXT NOT NULL, " +
                        "rawLyrics TEXT NOT NULL, " +
                        "cachedAtEpochMs INTEGER NOT NULL)"
                )
            }
        }

        @Volatile private var instance: NeptuneDatabase? = null

        fun getInstance(context: Context): NeptuneDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NeptuneDatabase::class.java,
                    "neptunes-library.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
                    .build()
                    .also { instance = it }
            }
    }
}
