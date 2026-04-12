package com.company.smarthome.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Lumora Loading Indicator Component
 * 
 * Material Design 3 circular progress indicator
 * 
 * Requirements: 2.4, 20.1, 20.2
 */
@Composable
fun LumoraLoadingIndicator(
    modifier: Modifier = Modifier,
    size: LoadingSize = LoadingSize.MEDIUM
) {
    val indicatorSize = when (size) {
        LoadingSize.SMALL -> 24.dp
        LoadingSize.MEDIUM -> 48.dp
        LoadingSize.LARGE -> 64.dp
    }
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(indicatorSize),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

enum class LoadingSize {
    SMALL, MEDIUM, LARGE
}
