package com.bodysync.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MetricsChip(
    text: String,
    color: Color = Color(0xFFE0F7EF)
) {
    Text(
        text = text,
        modifier = Modifier
            .background(color)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}
