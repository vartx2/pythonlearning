package com.pythonlearning.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds daily learning aggregates without deleting previously saved lesson progress. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS study_days (
                dateKey TEXT NOT NULL,
                studyMinutes INTEGER NOT NULL DEFAULT 0,
                lastActivityAtEpochMillis INTEGER NOT NULL,
                PRIMARY KEY(dateKey)
            )
            """.trimIndent()
        )
    }
}
