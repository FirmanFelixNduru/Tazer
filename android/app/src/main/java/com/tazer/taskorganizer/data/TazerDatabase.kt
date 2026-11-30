package com.tazer.taskorganizer.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfile::class, Task::class, FixedSchedule::class, WorkSession::class, CalendarEvent::class,
        Subtask::class, SyncEntry::class, SyncCursor::class, SyncDevice::class, Routine::class,
    ],
    version = 6,
    exportSchema = true,
)
abstract class TazerDatabase : RoomDatabase() {
    internal abstract fun tazerDao(): TazerDao
    internal abstract fun calendarDao(): CalendarDao
    internal abstract fun subtaskDao(): SubtaskDao
    internal abstract fun routineDao(): RoutineDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `CalendarEvent` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `startEpochDay` INTEGER NOT NULL,
                        `endEpochDay` INTEGER NOT NULL,
                        `startMinute` INTEGER,
                        `description` TEXT NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`ownerUid`) REFERENCES `UserProfile`(`ownerUid`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE INDEX IF NOT EXISTS `index_CalendarEvent_ownerUid_startEpochDay`
                    ON `CalendarEvent` (`ownerUid`, `startEpochDay`)
                """.trimIndent())
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE WorkSession ADD COLUMN pausedRemainingMs INTEGER")
                db.execSQL("ALTER TABLE WorkSession ADD COLUMN pausedFromState TEXT")
                db.execSQL("ALTER TABLE WorkSession ADD COLUMN workBeforeSegmentMs INTEGER")
                db.execSQL("ALTER TABLE WorkSession ADD COLUMN continuousWorkBeforeSegmentMs INTEGER")
                db.execSQL("ALTER TABLE WorkSession ADD COLUMN lastObservedAt INTEGER")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE Task ADD COLUMN analyzerBaselineMinutes INTEGER")
                db.execSQL("""
                    CREATE TABLE Subtask (
                        id TEXT NOT NULL PRIMARY KEY, ownerUid TEXT NOT NULL, taskId TEXT NOT NULL,
                        title TEXT NOT NULL, completed INTEGER NOT NULL, position INTEGER NOT NULL,
                        FOREIGN KEY(taskId, ownerUid) REFERENCES Task(id, ownerUid) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX index_Subtask_taskId_ownerUid ON Subtask(taskId, ownerUid)")
                db.execSQL("""
                    CREATE TABLE SyncEntry (
                        ownerUid TEXT NOT NULL, kind TEXT NOT NULL, rowId TEXT NOT NULL,
                        version INTEGER NOT NULL, writer TEXT NOT NULL, tombstone INTEGER NOT NULL,
                        dirty INTEGER NOT NULL, PRIMARY KEY(ownerUid, kind, rowId)
                    )
                """.trimIndent())
                db.execSQL("CREATE TABLE SyncCursor (ownerUid TEXT NOT NULL PRIMARY KEY, changeId INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE SyncDevice (id INTEGER NOT NULL PRIMARY KEY, writer TEXT NOT NULL, applying INTEGER NOT NULL)")
                SyncJournal.install(db, seed = true)
            }
        }

        /** Adds event end times and marker colours; the sync trigger is rebuilt so colour-only edits still sync. */
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE CalendarEvent ADD COLUMN endMinute INTEGER")
                db.execSQL("ALTER TABLE CalendarEvent ADD COLUMN colorIndex INTEGER")
                db.execSQL("DROP TRIGGER IF EXISTS sync_calendar_events_UPDATE")
                SyncJournal.install(db, seed = false)
            }
        }

        /** v2.0.0: adds the local Routine table (layer 3). Existing rows are untouched. */
        internal val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `Routine` (
                        `id` TEXT NOT NULL, `ownerUid` TEXT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL,
                        `durationMinutes` INTEGER NOT NULL, `daysMask` INTEGER NOT NULL, `dayPart` TEXT NOT NULL,
                        `fixedStartMinute` INTEGER, `priority` INTEGER NOT NULL, `active` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`),
                        FOREIGN KEY(`ownerUid`) REFERENCES `UserProfile`(`ownerUid`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_Routine_ownerUid` ON `Routine` (`ownerUid`)")
            }
        }

        @Volatile
        private var instance: TazerDatabase? = null

        fun getInstance(context: Context): TazerDatabase =
            instance ?: synchronized(this) {
                instance ?: open(context, "tazer.db").also { instance = it }
            }

        internal fun open(context: Context, name: String): TazerDatabase =
            Room.databaseBuilder(context.applicationContext, TazerDatabase::class.java, name)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) = SyncJournal.install(db, seed = false)
                })
                .build()
    }
}
