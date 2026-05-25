package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Child::class, PosyanduLog::class], version = 1, exportSchema = false)
abstract class PosyanduDatabase : RoomDatabase() {
    abstract fun posyanduDao(): PosyanduDao

    companion object {
        @Volatile
        private var INSTANCE: PosyanduDatabase? = null

        fun getDatabase(context: Context): PosyanduDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PosyanduDatabase::class.java,
                    "posyandu_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
