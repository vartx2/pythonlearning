package com.pythonlearning.app.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile private var instance: ProgressDatabase? = null

    fun get(context: Context): ProgressDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                ProgressDatabase::class.java,
                "pythonlearning.db"
            )
                .fallbackToDestructiveMigration()
                .build()
                .also { instance = it }
        }
}