package com.hussein.scicalc

import android.app.Application
import com.hussein.scicalc.core.data.AppDatabase
import com.hussein.scicalc.feature.history.data.HistoryRepository

/** Holds the app-wide objects (simple manual dependency injection). */
class SciCalcApp : Application() {
    private val database by lazy { AppDatabase.create(this) }
    val historyRepository by lazy { HistoryRepository(database.historyDao()) }
}
