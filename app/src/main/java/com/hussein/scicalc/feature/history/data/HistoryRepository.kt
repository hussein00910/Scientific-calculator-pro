package com.hussein.scicalc.feature.history.data

import kotlinx.coroutines.flow.Flow

/** Single source of truth for the calculation history. */
class HistoryRepository(private val dao: HistoryDao) {

    val entries: Flow<List<HistoryEntity>> = dao.observeAll()

    suspend fun add(expression: String, result: String, angleMode: String) {
        dao.insert(
            HistoryEntity(
                expression = expression,
                result = result,
                angleMode = angleMode,
                createdAt = System.currentTimeMillis(),
            ),
        )
        dao.trim(MAX_ENTRIES)
    }

    suspend fun delete(id: Long) = dao.delete(id)

    suspend fun clear() = dao.clear()

    companion object {
        const val MAX_ENTRIES = 500
    }
}
