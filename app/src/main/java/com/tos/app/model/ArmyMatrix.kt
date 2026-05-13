package com.tos.app.model

data class ArmyMatrix(
    val totalSize: Int,
    val currentCount: Int,
    val rows: Int,
    val cols: Int
) {

    constructor(totalSize: Int, currentCount: Int) : this(
        totalSize = totalSize,
        currentCount = currentCount.coerceIn(0, totalSize),
        rows = calculateRows(totalSize),
        cols = calculateCols(totalSize, calculateRows(totalSize))
    )

    fun isAlive(index: Int): Boolean {
        return index < currentCount
    }

    fun isAlive(row: Int, col: Int): Boolean {
        val index = row * cols + col
        return index < currentCount
    }

    fun getMatrix(): List<List<Boolean>> {
        val matrix = mutableListOf<List<Boolean>>()
        for (row in 0 until rows) {
            val rowList = mutableListOf<Boolean>()
            for (col in 0 until cols) {
                rowList.add(isAlive(row, col))
            }
            matrix.add(rowList)
        }
        return matrix
    }

    companion object {
        fun calculateRows(n: Int): Int {
            return when {
                n <= 6 -> 2
                n <= 12 -> 3
                n <= 16 -> 4
                n <= 20 -> 4
                n <= 25 -> 5
                n <= 30 -> 5
                n <= 36 -> 6
                n <= 40 -> 5
                n <= 49 -> 7
                n <= 60 -> 6
                else -> 8
            }
        }

        fun calculateCols(n: Int, rows: Int): Int {
            return (n + rows - 1) / rows
        }
    }
}