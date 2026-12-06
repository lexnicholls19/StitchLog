package com.lexnicholls.stitchlog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.lexnicholls.stitchlog.data.local.entities.PatternEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternRoundEntity

@Database(
    entities = [
        PatternEntity::class,
        PatternPartEntity::class,
        PatternRoundEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StitchLogDatabase : RoomDatabase() {

    abstract fun stitchLogDao(): StitchLogDao

    companion object {
        @Volatile
        private var INSTANCE: StitchLogDatabase? = null

        fun getDatabase(context: Context): StitchLogDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StitchLogDatabase::class.java,
                    "stitchlog_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }

        fun getInstance(context: Context): StitchLogDatabase = getDatabase(context)
    }
}
