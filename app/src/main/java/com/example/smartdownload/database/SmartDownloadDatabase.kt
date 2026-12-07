package com.example.smartdownload.database

import android.content.Context
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DownloadHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SmartDownloadDatabase : RoomDatabase() {

    abstract fun dao(): DownloadHistoryDao;

    companion object {
        @Volatile
        private var INSTANCE: SmartDownloadDatabase? = null;

        fun getDatabase(context: Context): SmartDownloadDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SmartDownloadDatabase::class.java,
                    "download_history"
                ).build()

                INSTANCE = instance

                instance
            }
        }

    }

}