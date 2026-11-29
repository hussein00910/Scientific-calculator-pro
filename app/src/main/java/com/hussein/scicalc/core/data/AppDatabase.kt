package com.hussein.scicalc.core.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hussein.scicalc.feature.history.data.HistoryDao
import com.hussein.scicalc.feature.history.data.HistoryEntity

/** The app's only local database, stored privately inside the app (no permission needed). */
@Database(entities = [HistoryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "scicalc.db").build()
    }
}
