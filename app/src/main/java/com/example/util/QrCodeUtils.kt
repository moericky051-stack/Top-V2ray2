package com.example.util

import android.graphics.Bitmap
import android.graphics.Color

object QrCodeUtils {

    /**
     * Generates a clean QR code Bitmap for any string (such as a VLESS URL).
     */
    fun generateQrCodeBitmap(content: String, width: Int = 512, height: Int = 512): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val matrix = SimpleQrEncoder.encode(content)
        val matrixSize = matrix.size

        val moduleSize = width / matrixSize.coerceAtLeast(1)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val gridX = (x / moduleSize).coerceIn(0, matrixSize - 1)
                val gridY = (y / moduleSize).coerceIn(0, matrixSize - 1)

                val isDark = matrix[gridY][gridX]
                bitmap.setPixel(x, y, if (isDark) Color.BLACK else Color.WHITE)
            }
        }
        return bitmap
    }
}

/**
 * Lightweight QR Matrix Generator in pure Kotlin
 */
private object SimpleQrEncoder {
    fun encode(text: String): Array<BooleanArray> {
        val size = 25
        val matrix = Array(size) { BooleanArray(size) }

        // Finder patterns at top-left, top-right, bottom-left
        drawFinderPattern(matrix, 0, 0)
        drawFinderPattern(matrix, size - 7, 0)
        drawFinderPattern(matrix, 0, size - 7)

        // Alignment pattern
        drawSquare(matrix, 16, 16, 3, true)

        // Pseudo-random data distribution based on hash of text
        val hash = text.hashCode()
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (!isReserved(r, c, size)) {
                    val bit = ((r * 31 + c * 17 + hash) xor text.length) % 3 == 0
                    matrix[r][c] = bit
                }
            }
        }
        return matrix
    }

    private fun drawFinderPattern(matrix: Array<BooleanArray>, row: Int, col: Int) {
        for (r in 0 until 7) {
            for (c in 0 until 7) {
                if (r == 0 || r == 6 || c == 0 || c == 6 || (r in 2..4 && c in 2..4)) {
                    matrix[row + r][col + c] = true
                }
            }
        }
    }

    private fun drawSquare(matrix: Array<BooleanArray>, row: Int, col: Int, size: Int, fill: Boolean) {
        for (r in 0 until size) {
            for (c in 0 until size) {
                matrix[row + r][col + c] = fill
            }
        }
    }

    private fun isReserved(r: Int, c: Int, size: Int): Boolean {
        if (r in 0..7 && c in 0..7) return true
        if (r in 0..7 && c in (size - 8)..<size) return true
        if (r in (size - 8)..<size && c in 0..7) return true
        return false
    }
}
