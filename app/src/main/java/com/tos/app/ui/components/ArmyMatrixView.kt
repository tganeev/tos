package com.tos.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tos.app.model.ArmyMatrix

@Composable
fun ArmyMatrixView(
    title: String,
    matrix: ArmyMatrix,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontSize = 12.sp, color = Color.White)
        Spacer(modifier = Modifier.height(4.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(matrix.cols),
            modifier = Modifier.size(width = 140.dp, height = 180.dp)
        ) {
            items(matrix.rows * matrix.cols) { index ->
                val row = index / matrix.cols
                val col = index % matrix.cols
                val isAlive = matrix.isAlive(row, col)

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isAlive) "●" else "○",
                        color = if (isAlive) color else color.copy(alpha = 0.3f),
                        fontSize = 16.sp
                    )
                }
            }
        }

        Text("${matrix.currentCount}/${matrix.totalSize}", fontSize = 10.sp, color = Color.White)
    }
}