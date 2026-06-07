package com.example.securebrowser.data.repository

import com.example.securebrowser.data.db.AppDatabase
import com.example.securebrowser.data.db.HistoryEntity
import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val db: AppDatabase) {

    // Saari history lao
    fun getAllHistory(userId: String): Flow<List<HistoryEntity>> {
        return db.historyDao().getAllHistory(userId)
    }

    // Save karo — duplicate check ke saath
    suspend fun saveToHistory(url: String, title: String, userId: String) {
        val existing = db.historyDao().getHistoryByUrl(url, userId)

        if (existing != null) {
            db.historyDao().updateVisitCount(
                url = url,
                title = title,
                time = System.currentTimeMillis(),
                userId = userId
            )
        } else {
            db.historyDao().insertHistory(
                HistoryEntity(
                    userId = userId,
                    url = url,
                    title = title,
                    visitCount = 1,
                    lastVisitedTime = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun clearAllHistory(userId: String) {
        db.historyDao().clearAllHistory(userId)
    }
}