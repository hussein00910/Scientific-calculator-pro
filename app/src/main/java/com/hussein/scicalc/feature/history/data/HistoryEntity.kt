package com.hussein.scicalc.feature.history.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One finished calculation, e.g. "sin(30)" = "0.5". */
@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    /** Unit active when it was calculated ("DEG" or "RAD"); matters for trigonometry. */
    val angleMode: String,
    val createdAt: Long,
)
