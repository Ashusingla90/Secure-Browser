package com.example.securebrowser.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.securebrowser.data.db.AppDatabase
import com.example.securebrowser.data.repository.HistoryRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HistoryRepository(
        AppDatabase.getDatabase(application)
    )

    // ✅ userId ka Flow — jab change ho tab history reload ho
    private val _userId = MutableStateFlow(
        FirebaseAuth.getInstance().currentUser?.uid ?: ""
    )

    // ✅ flatMapLatest — jab userId change ho, naya Flow start karo
    val historyList: StateFlow<List<com.example.securebrowser.data.db.HistoryEntity>> =
        _userId.flatMapLatest { userId ->
            if (userId.isEmpty()) {
                kotlinx.coroutines.flow.flowOf(emptyList())
            } else {
                repository.getAllHistory(userId)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ✅ Jab naya user login kare — userId update karo
    fun refreshUser() {
        _userId.value = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        android.util.Log.d("HISTORY", "User refreshed: ${_userId.value}")
    }

    fun saveToHistory(url: String, title: String) {
        viewModelScope.launch {
            val userId = _userId.value
            android.util.Log.d("HISTORY", "Saving: $url userId: $userId")
            if (userId.isNotEmpty()) {
                repository.saveToHistory(url, title, userId)
            } else {
                android.util.Log.d("HISTORY", "UserId empty!")
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            val userId = _userId.value
            android.util.Log.d("HISTORY", "Clearing for: $userId")
            repository.clearAllHistory(userId)
        }
    }
}