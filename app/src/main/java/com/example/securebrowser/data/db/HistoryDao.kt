package com.example.securebrowser.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    @Query("SELECT * FROM history WHERE userId = :userId ORDER BY lastVisitedTime DESC")
    fun getAllHistory(userId: String): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history WHERE url = :url AND userId = :userId LIMIT 1")
    suspend fun getHistoryByUrl(url: String, userId: String): HistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: HistoryEntity)

    @Query("""
        UPDATE history 
        SET visitCount = visitCount + 1,
            lastVisitedTime = :time,
            title = :title
        WHERE url = :url AND userId = :userId
    """)
    suspend fun updateVisitCount(url: String, title: String, time: Long, userId: String)


    @Query("DELETE FROM history WHERE userId = :userId")
    suspend fun clearAllHistory(userId: String)
}