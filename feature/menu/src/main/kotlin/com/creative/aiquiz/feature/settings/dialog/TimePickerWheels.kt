package com.creative.aiquiz.feature.settings.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.creative.aiquiz.feature.settings.screen.WheelPicker
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import kotlinx.collections.immutable.toPersistentList

@Composable
internal fun TimePickerWheels(
    currentHour: Int,
    currentMinute: Int,
    onHourChanged: (Int) -> Unit,
    onMinuteChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hourItems = remember { (0..23).map { "%02d".format(it) }.toPersistentList() }
    val minuteItems = remember { (0..59).map { "%02d".format(it) }.toPersistentList() }

    Row(
        modifier
            .fillMaxWidth()
            .padding(vertical = QzdsPrimitiveSpacing.Sm),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        WheelPicker(
            items = hourItems,
            initialIndex = currentHour,
            onSelectedChanged = onHourChanged,
            modifier = Modifier.width(QzdsPrimitiveSpacing.Giant)
        )

        Text(
            ":",
            style = QzdsTheme.typography.h4,
            color = QzdsPrimitiveColors.Purple600,
            modifier = Modifier.padding(horizontal = QzdsPrimitiveSpacing.Sm)
        )

        WheelPicker(
            items = minuteItems,
            initialIndex = currentMinute,
            onSelectedChanged = onMinuteChanged,
            modifier = Modifier.width(QzdsPrimitiveSpacing.Giant)
        )
    }
}
