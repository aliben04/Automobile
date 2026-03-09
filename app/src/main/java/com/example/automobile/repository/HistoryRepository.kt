package com.example.automobile.repository

import com.example.automobile.data.HistoryDao
import com.example.automobile.model.HistoryEntry
import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val historyDao: HistoryDao) {

    val allHistory: Flow<List<HistoryEntry>> = historyDao.getAllHistory()

    suspend fun insertHistory(action: String, carName: String, date: String) {
        val entry = HistoryEntry(carName = carName, reservationDate = date, action = action)
        historyDao.insertHistory(entry)
    }

    suspend fun clearHistory() {
        historyDao.clearHistory()
    }
}
