package com.company.smarthome.core.ui.base

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.company.smarthome.core.ui.theme.LumoraTheme
import kotlinx.coroutines.launch

/**
 * Base Activity providing common functionality for all screens
 * 
 * Features:
 * - Automatic error handling with Snackbar display
 * - Compose theme configuration (Material Design 3)
 * - Common UI setup
 * 
 * Requirements: 2.4, 20.1, 20.2
 */
abstract class LumoraBaseActivity : ComponentActivity() {
    
    protected abstract val viewModel: LumoraBaseViewModel
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupContent()
        setupObservers()
    }
    
    /**
     * Setup Compose content with theme
     */
    private fun setupContent() {
        setContent {
            LumoraTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val snackbarHostState = remember { SnackbarHostState() }
                    
                    Scaffold(
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(snackbarData = data)
                            }
                        }
                    ) { paddingValues ->
                        Box(modifier = Modifier.padding(paddingValues)) {
                            Content(snackbarHostState)
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Setup observers for error state
     */
    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.errorState.collect { error ->
                error?.let { 
                    showError(it)
                    viewModel.clearError()
                }
            }
        }
    }
    
    /**
     * Show error message to user
     */
    protected open fun showError(message: String) {
        // Error will be shown via Snackbar in Compose content
    }
    
    /**
     * Abstract method to provide the main content
     * Subclasses must implement this to provide their UI
     */
    @Composable
    protected abstract fun Content(snackbarHostState: SnackbarHostState)
}
