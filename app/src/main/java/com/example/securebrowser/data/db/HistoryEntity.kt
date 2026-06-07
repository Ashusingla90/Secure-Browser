package com.example.securebrowser.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String = "",
    val url: String,
    val title: String,
    val visitCount: Int = 1,
    val lastVisitedTime: Long = System.currentTimeMillis()
)