package com.lexnicholls.stitchlog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lexnicholls.stitchlog.data.local.entities.IdeaEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternRoundEntity
import com.lexnicholls.stitchlog.data.local.entities.ReferenceEntity
import com.lexnicholls.stitchlog.data.local.entities.UtilityEntity

@Database(
    entities = [
        PatternEntity::class,
        PatternPartEntity::class,
        PatternRoundEntity::class,
        UtilityEntity::class,
        ReferenceEntity::class,
        IdeaEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class StitchLogDatabase : RoomDatabase() {

    abstract fun stitchLogDao(): StitchLogDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE patterns ADD COLUMN hasExtras INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE pattern_parts ADD COLUMN isExtra INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `utilities` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT,
                        `sourceUrl` TEXT,
                        `localVideoPath` TEXT,
                        `thumbnailPath` TEXT,
                        `notes` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `references` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `url` TEXT NOT NULL,
                        `platform` TEXT NOT NULL,
                        `notes` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `ideas` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `imagePath` TEXT,
                        `sourceUrl` TEXT,
                        `isPaid` INTEGER NOT NULL DEFAULT 0,
                        `notes` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        @Volatile
        private var INSTANCE: StitchLogDatabase? = null

        fun getDatabase(context: Context): StitchLogDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StitchLogDatabase::class.java,
                    "stitchlog_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun getInstance(context: Context): StitchLogDatabase = getDatabase(context)
    }
}
