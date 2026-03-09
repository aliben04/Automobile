package com.example.automobile.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.automobile.model.HistoryEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    @Query("SELECT * FROM history_table ORDER BY id DESC")
    fun getAllHistory(): Flow<List<HistoryEntry>>

    @Insert
    suspend fun insertHistory(entry: HistoryEntry)

    @Query("DELETE FROM history_table")
    suspend fun clearHistory()
}
