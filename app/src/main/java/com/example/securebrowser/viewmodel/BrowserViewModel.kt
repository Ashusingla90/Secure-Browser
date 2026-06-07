package com.example.securebrowser.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BrowserViewModel: ViewModel(){

    private val _homeUrl = MutableStateFlow("")
    val homeUrl: StateFlow<String> = _homeUrl.asStateFlow()

    private val _currentUrl = MutableStateFlow("")
    val currentUrl: StateFlow<String> = _currentUrl.asStateFlow()

    private val _pageTitle = MutableStateFlow("")
    val pageTitle: StateFlow<String> = _pageTitle.asStateFlow()

    fun updateHomeUrl(url: String){
        _homeUrl.value = url
    }

    fun updateCurrentUrl(url: String){
        _currentUrl.value = url
    }

    fun updatePageTitle(title: String){
        _pageTitle.value = title
    }

    fun clearHomeUrl(){
        _homeUrl.value = ""
    }
}