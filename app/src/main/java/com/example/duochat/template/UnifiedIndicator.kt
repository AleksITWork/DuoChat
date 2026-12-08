package com.example.duochat.template

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.duochat.ui.theme.circularIndicatorSize
import com.example.duochat.ui.theme.strokeWidth

@Composable
fun UnifiedIndicator() {
    CircularProgressIndicator(
        modifier = Modifier
            .size(circularIndicatorSize),
        color = MaterialTheme.colorScheme.onPrimary,
        strokeWidth = strokeWidth
    )
}