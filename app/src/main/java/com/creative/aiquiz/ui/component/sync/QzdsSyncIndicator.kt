package com.creative.aiquiz.ui.component.sync

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.ui.theme.Green500
import com.creative.aiquiz.ui.theme.Purple500
import com.creative.aiquiz.ui.theme.RadiusMedium
import com.creative.aiquiz.ui.theme.Red500
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.typographyBody2Bold

/**
 * Sync status indicator.
 * 
 * Created by dan on 17/11/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

sealed class SyncIndicatorState {
    data object Syncing : SyncIndicatorState()
    data class Success(val message: String) : SyncIndicatorState()
    data class Error(val message: String) : SyncIndicatorState()
}

@Composable
fun QzdsSyncIndicator(
    modifier: Modifier = Modifier,
    state: SyncIndicatorState
) {
    val backgroundColor = when (state) {
        is SyncIndicatorState.Syncing -> Purple500.copy(alpha = 0.9f)
        is SyncIndicatorState.Success -> Green500.copy(alpha = 0.9f)
        is SyncIndicatorState.Error -> Red500.copy(alpha = 0.9f)
    }
    
    val text = when (state) {
        is SyncIndicatorState.Syncing -> "Syncing..."
        is SyncIndicatorState.Success -> state.message
        is SyncIndicatorState.Error -> state.message
    }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(RadiusMedium)
            )
            .padding(horizontal = SpaceMedium, vertical = SpaceSmall)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state is SyncIndicatorState.Syncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(SpaceSmall))
            }
            
            Text(
                text = text,
                style = typographyBody2Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
private fun QzdsSyncIndicatorSyncingPreview() {
    QzdsSyncIndicator(
        state = SyncIndicatorState.Syncing
    )
}

@Preview
@Composable
private fun QzdsSyncIndicatorSuccessPreview() {
    QzdsSyncIndicator(
        state = SyncIndicatorState.Success("Synced successfully!")
    )
}

@Preview
@Composable
private fun QzdsSyncIndicatorErrorPreview() {
    QzdsSyncIndicator(
        state = SyncIndicatorState.Error("Sync failed")
    )
}
