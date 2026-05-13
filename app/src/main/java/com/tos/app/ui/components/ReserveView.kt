package com.tos.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ReserveView(
    title: String,
    current: Int,
    max: Int,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontSize = 10.sp, color = Color.White)
        LinearProgressIndicator(
            progress = current.toFloat() / max.toFloat(),
            modifier = Modifier.width(80.dp),
            color = color,
            trackColor = Color.DarkGray
        )
        Text("$current / $max", fontSize = 8.sp, color = Color.White)
    }
}