package com.lexidaily.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LexiDailyDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao

    companion object {
        private const val DB_NAME = "lexidaily.db"

        fun create(context: Context): LexiDailyDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                LexiDailyDatabase::class.java,
                DB_NAME
            ).fallbackToDestructiveMigration().build()
    }
}
