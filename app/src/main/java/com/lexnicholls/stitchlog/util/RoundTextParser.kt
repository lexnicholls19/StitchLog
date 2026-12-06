package com.lexnicholls.stitchlog.util

import com.lexnicholls.stitchlog.data.local.entities.PatternRoundEntity

object RoundTextParser {

    private val labelRegex = Regex("""^(?:([RVrv]\d+(?:\s*-\s*\d+)?)|(\d+\s*-\s*\d+)|(\d+):)\s*""")
    private val stitchCountRegex = Regex("""\(([^)]+)\)""")
    private val noteRegex = Regex("""(?:\s*(?://|\||\s+-\s+))\s*(.+)$""")

    fun parseRounds(rawText: String, partId: Long): List<PatternRoundEntity> {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val result = mutableListOf<PatternRoundEntity>()

        lines.forEachIndexed { index, line ->
            var workingLine = line
            var roundLabel = "R${index + 1}"
            var repeatCount = 1

            // 1. Extract Label & Repeat Count
            val labelMatch = labelRegex.find(workingLine)
            if (labelMatch != null) {
                val fullMatch = labelMatch.value
                val matchedText = labelMatch.groupValues[1].ifBlank {
                    labelMatch.groupValues[2].ifBlank { labelMatch.groupValues[3] }
                }

                // Extract prefix (R or V) and numbers
                val prefix = matchedText.takeWhile { !it.isDigit() }
                    .ifBlank { "R" }
                    .uppercase()

                val numbers = Regex("""\d+""").findAll(matchedText).map { it.value.toInt() }.toList()

                if (numbers.size >= 2) {
                    val startNum = numbers[0]
                    val endNum = numbers[1]
                    repeatCount = (endNum - startNum + 1).coerceAtLeast(1)
                    roundLabel = "$prefix$startNum-$endNum"
                } else if (numbers.isNotEmpty()) {
                    repeatCount = 1
                    roundLabel = "$prefix${numbers[0]}"
                }

                workingLine = workingLine.substring(fullMatch.length).trim()
            }

            // 2. Extract Note
            var note: String? = null
            val noteMatch = noteRegex.find(workingLine)
            if (noteMatch != null) {
                note = noteMatch.groupValues[1].trim()
                workingLine = workingLine.substring(0, noteMatch.range.first).trim()
            }

            // 3. Extract Stitch Count
            var stitchCount: String? = null
            val stitchMatch = stitchCountRegex.find(workingLine)
            if (stitchMatch != null) {
                stitchCount = "(${stitchMatch.groupValues[1].trim()})"
                workingLine = workingLine.removeRange(stitchMatch.range).trim()
            }

            // Clean up instruction (trailing/leading colons, hyphens or commas)
            var instruction = workingLine.trim()
                .removePrefix(":")
                .removePrefix("-")
                .trim()

            if (instruction.isBlank()) {
                instruction = "Sin instrucción"
            }

            result.add(
                PatternRoundEntity(
                    partId = partId,
                    orderIndex = index,
                    roundLabel = roundLabel,
                    repeatCount = repeatCount,
                    instruction = instruction,
                    stitchCount = stitchCount,
                    note = note
                )
            )
        }

        return result
    }

    fun formatRoundsToText(rounds: List<PatternRoundEntity>): String {
        return rounds.sortedBy { it.orderIndex }.joinToString("\n") { round ->
            buildString {
                append("${round.roundLabel}: ${round.instruction}")
                if (!round.stitchCount.isNullOrBlank()) {
                    append(" ${round.stitchCount}")
                }
                if (!round.note.isNullOrBlank()) {
                    append(" - ${round.note}")
                }
            }
        }
    }
}
