package com.lexnicholls.stitchlog.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoundTextParserTest {

    @Test
    fun testParseSingleRoundWithStitchCount() {
        val input = "R1 5pb, aum 3pb, 4pb, aum (14)"
        val rounds = RoundTextParser.parseRounds(input, 1L)

        assertEquals(1, rounds.size)
        val round = rounds[0]

        assertEquals("R1", round.roundLabel)
        assertEquals(1, round.repeatCount)
        assertEquals("5pb, aum 3pb, 4pb, aum", round.instruction)
        assertEquals("(14)", round.stitchCount)
        assertNull(round.note)
    }

    @Test
    fun testParseRangeWithStitchCountAndNote() {
        val input = "R11-13 17pb, 11pb, 4pb (32) - Rellenar"
        val rounds = RoundTextParser.parseRounds(input, 1L)

        assertEquals(1, rounds.size)
        val round = rounds[0]

        assertEquals("R11-13", round.roundLabel)
        assertEquals(3, round.repeatCount) // 13 - 11 + 1 = 3
        assertEquals("17pb, 11pb, 4pb", round.instruction)
        assertEquals("(32)", round.stitchCount)
        assertEquals("Rellenar", round.note)
    }

    @Test
    fun testParseSimpleRangeWithColon() {
        val input = "R2-10: 6pb"
        val rounds = RoundTextParser.parseRounds(input, 1L)

        assertEquals(1, rounds.size)
        val round = rounds[0]

        assertEquals("R2-10", round.roundLabel)
        assertEquals(9, round.repeatCount) // 10 - 2 + 1 = 9
        assertEquals("6pb", round.instruction)
        assertNull(round.stitchCount)
        assertNull(round.note)
    }

    @Test
    fun testParseLinesWithoutPrefixLabels() {
        val input = """
            6 pb en anillo mágico (6)
            6 aum (12)
            12 pb (12) - Rellenar con vellón
        """.trimIndent()

        val rounds = RoundTextParser.parseRounds(input, 1L)

        assertEquals(3, rounds.size)

        assertEquals("R1", rounds[0].roundLabel)
        assertEquals(1, rounds[0].repeatCount)
        assertEquals("6 pb en anillo mágico", rounds[0].instruction)
        assertEquals("(6)", rounds[0].stitchCount)

        assertEquals("R2", rounds[1].roundLabel)
        assertEquals(1, rounds[1].repeatCount)
        assertEquals("6 aum", rounds[1].instruction)
        assertEquals("(12)", rounds[1].stitchCount)

        assertEquals("R3", rounds[2].roundLabel)
        assertEquals(1, rounds[2].repeatCount)
        assertEquals("12 pb", rounds[2].instruction)
        assertEquals("(12)", rounds[2].stitchCount)
        assertEquals("Rellenar con vellón", rounds[2].note)
    }

    @Test
    fun testRoundTripFormatting() {
        val multilineInput = """
            R1: 6 pb en anillo mágico (6)
            R2-5: 12 pb (12) - Rellenar
        """.trimIndent()

        val parsed = RoundTextParser.parseRounds(multilineInput, 1L)
        val formatted = RoundTextParser.formatRoundsToText(parsed)
        val reParsed = RoundTextParser.parseRounds(formatted, 1L)

        assertEquals(parsed.size, reParsed.size)
        assertEquals(parsed[0].roundLabel, reParsed[0].roundLabel)
        assertEquals(parsed[0].instruction, reParsed[0].instruction)
        assertEquals(parsed[0].stitchCount, reParsed[0].stitchCount)

        assertEquals(parsed[1].roundLabel, reParsed[1].roundLabel)
        assertEquals(parsed[1].repeatCount, reParsed[1].repeatCount)
        assertEquals(parsed[1].instruction, reParsed[1].instruction)
        assertEquals(parsed[1].note, reParsed[1].note)
    }
}
