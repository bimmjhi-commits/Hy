package com.example.domain

import java.util.Locale

enum class RepeatSeparator(val token: String) {
    ENTER("\n"),
    SPACE(" "),
    DOT(". "),
}

enum class RepeatShape(val label: String) {
    NORMAL("Normal"),
    WAVE("Wave"),
    CIRCULAR("Circular"),
    TRIANGLE("Triangle"),
    ZIGZAG("Zigzag"),
    SQUARE("Square"),
    ALTERNATE("Alternate"),
}

data class WordRepeaterResult(
    val output: String,
    val actualCount: Int,
    val charCount: Int,
    val byteSize: Int = 0,
)

object WordRepeaterEngine {
    const val MAX_REPEAT_COUNT = 5000
    const val DEFAULT_LIMIT = 100

    fun formatByteSize(bytes: Int): String {
        val kb = bytes.coerceAtLeast(0) / 1024.0
        val number = String.format(Locale.forLanguageTag("id-ID"), "%.2f", kb)
        return "${number}KB"
    }

    fun repeat(
        word: String,
        count: Int,
        separator: RepeatSeparator,
        useNumbering: Boolean,
    ): WordRepeaterResult {
        if (word.isEmpty() || count <= 0) {
            return WordRepeaterResult(output = "", actualCount = 0, charCount = 0, byteSize = 0)
        }
        val clampedCount = count.coerceAtMost(MAX_REPEAT_COUNT)
        val estimatedLength = clampedCount * (word.length + separator.token.length + if (useNumbering) 6 else 0)
        val sb = StringBuilder(estimatedLength.coerceAtMost(250_000))

        for (index in 1..clampedCount) {
            if (index > 1) {
                sb.append(separator.token)
            }
            if (useNumbering) {
                sb.append(index).append(". ")
            }
            sb.append(word)
        }

        val result = sb.toString()
        return WordRepeaterResult(
            output = result,
            actualCount = clampedCount,
            charCount = result.length,
            byteSize = result.toByteArray(Charsets.UTF_8).size,
        )
    }

    fun repeatWithShape(
        text: String,
        limit: Int,
        shape: RepeatShape,
        newLine: Boolean,
    ): WordRepeaterResult {
        if (text.isEmpty() || limit <= 0) {
            return WordRepeaterResult(output = "", actualCount = 0, charCount = 0, byteSize = 0)
        }

        val clampedCount = limit.coerceIn(1, MAX_REPEAT_COUNT)
        val lines = when (shape) {
            RepeatShape.NORMAL -> buildNormalLines(text, clampedCount)
            RepeatShape.WAVE -> buildWaveLines(text, clampedCount)
            RepeatShape.CIRCULAR -> buildCircularLines(text, clampedCount)
            RepeatShape.TRIANGLE -> buildTriangleLines(text, clampedCount)
            RepeatShape.ZIGZAG -> buildZigzagLines(text, clampedCount)
            RepeatShape.SQUARE -> buildSquareLines(text, clampedCount, newLine)
            RepeatShape.ALTERNATE -> buildAlternateLines(text, clampedCount)
        }

        val output = if (newLine) {
            lines.joinToString(separator = "\n")
        } else {
            lines.filter { it.isNotEmpty() }
                .joinToString(separator = " ") { it.trim() }
        }

        return WordRepeaterResult(
            output = output,
            actualCount = clampedCount,
            charCount = output.length,
            byteSize = output.toByteArray(Charsets.UTF_8).size,
        )
    }

    private fun buildNormalLines(text: String, count: Int): List<String> {
        return List(count) { text }
    }

    private fun buildWaveLines(text: String, count: Int): List<String> {
        // Smooth sine-like indent steps
        val indents = intArrayOf(0, 1, 3, 5, 6, 5, 3, 1)
        return List(count) { index ->
            val spaces = indents[index % indents.size]
            if (spaces == 0) text else " ".repeat(spaces) + text
        }
    }

    private fun buildZigzagLines(text: String, count: Int): List<String> {
        // Sharp linear diagonal zig-zag steps
        val indents = intArrayOf(0, 4, 8, 12, 8, 4)
        return List(count) { index ->
            val spaces = indents[index % indents.size]
            if (spaces == 0) text else " ".repeat(spaces) + text
        }
    }

    private fun buildCircularLines(text: String, count: Int): List<String> {
        // (leftIndent, innerGap) where innerGap == -1 means single item
        val ringSlots = listOf(
            6 to -1,
            3 to 3,
            1 to 7,
            0 to 9,
            1 to 7,
            3 to 3,
            6 to -1,
        )
        val result = ArrayList<String>((count / 2) + 8)
        var remaining = count
        var slotIndex = 0
        while (remaining > 0) {
            val (leftPad, gap) = ringSlots[slotIndex % ringSlots.size]
            val prefix = if (leftPad > 0) " ".repeat(leftPad) else ""
            if (gap < 0 || remaining == 1) {
                result.add("$prefix$text")
                remaining -= 1
            } else {
                result.add("$prefix$text${" ".repeat(gap)}$text")
                remaining -= 2
            }
            slotIndex++
        }
        return result
    }

    private fun buildTriangleLines(text: String, count: Int): List<String> {
        val maxRowItems = 5
        val result = ArrayList<String>((count / 2) + 4)
        var remaining = count
        var rowItems = 1
        while (remaining > 0) {
            val take = minOf(rowItems, remaining)
            val leftSpaces = (maxRowItems - take) * 2
            val prefix = if (leftSpaces > 0) " ".repeat(leftSpaces) else ""
            val rowText = buildString {
                append(prefix)
                for (i in 0 until take) {
                    if (i > 0) append(' ')
                    append(text)
                }
            }
            result.add(rowText)
            remaining -= take
            rowItems = if (rowItems >= maxRowItems) 1 else rowItems + 1
        }
        return result
    }

    private fun buildSquareLines(text: String, count: Int, includeBlockGap: Boolean): List<String> {
        val side = if (text.length > 8) 3 else 4
        val result = ArrayList<String>((count / side) + 8)
        var remaining = count
        var rowInSquare = 0
        while (remaining > 0) {
            val take = minOf(side, remaining)
            val rowText = buildString {
                for (i in 0 until take) {
                    if (i > 0) append(' ')
                    append(text)
                }
            }
            result.add(rowText)
            remaining -= take
            rowInSquare++
            if (rowInSquare >= side && remaining > 0) {
                rowInSquare = 0
                if (includeBlockGap) {
                    result.add("")
                }
            }
        }
        return result
    }

    private fun buildAlternateLines(text: String, count: Int): List<String> {
        val hasLetters = text.any { it.isLetter() }
        val upper = if (hasLetters) text.uppercase(Locale.getDefault()) else text
        val lower = if (hasLetters) text.lowercase(Locale.getDefault()) else "  $text"
        val oddVariant = if (upper == lower) "  $text" else lower
        return List(count) { index ->
            if (index % 2 == 0) upper else oddVariant
        }
    }
}
