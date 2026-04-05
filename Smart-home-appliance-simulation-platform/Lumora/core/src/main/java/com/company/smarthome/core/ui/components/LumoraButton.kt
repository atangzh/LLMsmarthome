package com.company.smarthome.core.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Lumora Button Component
 * 
 * Material Design 3 button with three variants:
 * - Primary: Filled button for primary actions
 * - Secondary: Text button for secondary actions
 * - Outlined: Outlined button for medium emphasis actions
 * 
 * Requirements: 2.4, 20.1, 20.2
 */

enum class LumoraButtonType {
    PRIMARY, SECONDARY, OUTLINED
}

@Composable
fun LumoraButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: LumoraButtonType = LumoraButtonType.PRIMARY,
    enabled: Boolean = true
) {
    when (type) {
        LumoraButtonType.PRIMARY -> {
            Button(
                onClick = onClick,
                modifier = modifier.height(48.dp),
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(text = text)
            }
        }
        LumoraButtonType.SECONDARY -> {
            TextButton(
                onClick = onClick,
                modifier = modifier.height(48.dp),
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(text = text)
            }
        }
        LumoraButtonType.OUTLINED -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier.height(48.dp),
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(text = text)
            }
        }
    }
}
