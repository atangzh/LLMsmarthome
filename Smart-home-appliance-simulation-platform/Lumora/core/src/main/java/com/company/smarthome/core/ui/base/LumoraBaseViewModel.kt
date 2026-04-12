package com.company.smarthome.core.ui.base

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Base ViewModel providing common error handling functionality
 * 
 * Requirements: 2.4, 20.1, 20.2
 */
abstract class LumoraBaseViewModel : ViewModel() {
    
    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    /**
     * Show error message to user
     */
    protected fun showError(message: String) {
        _errorState.value = message
    }
    
    /**
     * Clear current error message
     */
    fun clearError() {
        _errorState.value = null
    }
    
    /**
     * Set loading state
     */
    protected fun setLoading(loading: Boolean) {
        _isLoading.value = loading
    }
}
