package com.lexnicholls.stitchlog.data

import com.lexnicholls.stitchlog.data.local.StitchLogDao
import com.lexnicholls.stitchlog.data.local.entities.PatternEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternRoundEntity
import com.lexnicholls.stitchlog.data.local.relations.PartWithRounds
import com.lexnicholls.stitchlog.data.local.relations.PatternWithParts
import com.lexnicholls.stitchlog.util.RoundTextParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class StitchLogRepository(private val dao: StitchLogDao) {

    val allPatterns: Flow<List<PatternWithParts>> = dao.getAllPatternsWithParts()

    fun getPattern(patternId: Long): Flow<PatternWithParts?> {
        return dao.getPatternWithParts(patternId)
    }

    fun getPartWithRounds(partId: Long): Flow<PartWithRounds?> {
        return dao.getPartWithRounds(partId)
    }

    suspend fun updatePartProgress(partId: Long, roundIndex: Int, subRound: Int) {
        withContext(Dispatchers.IO) {
            dao.updatePartProgress(partId, roundIndex, subRound)
        }
    }

    suspend fun updatePattern(pattern: PatternEntity) {
        withContext(Dispatchers.IO) {
            dao.updatePattern(pattern)
        }
    }

    suspend fun deletePattern(patternId: Long) {
        withContext(Dispatchers.IO) {
            dao.deletePattern(patternId)
        }
    }

    suspend fun deletePart(partId: Long) {
        withContext(Dispatchers.IO) {
            dao.deletePart(partId)
        }
    }

    suspend fun createPartForPattern(
        patternId: Long,
        orderIndex: Int,
        title: String,
        baseNote: String?,
        footerNote: String?,
        rawRoundsText: String
    ) {
        withContext(Dispatchers.IO) {
            val partId = dao.insertPart(
                PatternPartEntity(
                    patternId = patternId,
                    orderIndex = orderIndex,
                    title = title,
                    baseNote = baseNote?.takeIf { it.isNotBlank() },
                    footerNote = footerNote?.takeIf { it.isNotBlank() }
                )
            )
            val parsedRounds = RoundTextParser.parseRounds(rawRoundsText, partId)
            if (parsedRounds.isNotEmpty()) {
                dao.insertRounds(parsedRounds)
            }
        }
    }

    suspend fun savePartWithRounds(part: PatternPartEntity, rawRoundsText: String) {
        withContext(Dispatchers.IO) {
            val parsedRounds = RoundTextParser.parseRounds(rawRoundsText, part.id)
            val validIndex = part.currentRoundIndex.coerceIn(0, (parsedRounds.size - 1).coerceAtLeast(0))
            val currentRoundRepeat = parsedRounds.getOrNull(validIndex)?.repeatCount ?: 1
            val validSubRound = part.currentSubRound.coerceIn(1, currentRoundRepeat)

            val updatedPart = part.copy(
                currentRoundIndex = validIndex,
                currentSubRound = validSubRound
            )
            dao.replacePartWithRounds(updatedPart, parsedRounds)
        }
    }

    suspend fun createPattern(name: String, youtubeUrl: String?): Long {
        return withContext(Dispatchers.IO) {
            val patternId = dao.insertPattern(
                PatternEntity(
                    name = name,
                    youtubeUrl = youtubeUrl?.takeIf { it.isNotBlank() }
                )
            )
            // Create a default first part
            val partId = dao.insertPart(
                PatternPartEntity(
                    patternId = patternId,
                    orderIndex = 0,
                    title = "P1: Parte inicial",
                    baseNote = "Comenzar tejido"
                )
            )
            // Create a default first round
            dao.insertRounds(
                listOf(
                    PatternRoundEntity(
                        partId = partId,
                        orderIndex = 0,
                        roundLabel = "R1",
                        repeatCount = 1,
                        instruction = "6 pb en anillo mágico",
                        stitchCount = "(6)"
                    )
                )
            )
            patternId
        }
    }

    suspend fun checkAndSeedDatabase() {
        withContext(Dispatchers.IO) {
            if (dao.getPatternCount() == 0) {
                seedRanitaPattern()
            }
        }
    }

    private suspend fun seedRanitaPattern() {
        val ranitaId = dao.insertPattern(
            PatternEntity(
                name = "Ranita",
                notes = "Patrón amigurumi de ranita verde. Usar aguja de 2.5 mm e hilo de algodón verde y blanco.",
                youtubeUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
            )
        )

        // Part 1: Cuerpo
        val part1Id = dao.insertPart(
            PatternPartEntity(
                patternId = ranitaId,
                orderIndex = 0,
                title = "P1: Cuerpo",
                baseNote = "Anillo mágico de 6 pb",
                footerNote = "Rematar y dejar hebra larga para coser"
            )
        )
        dao.insertRounds(
            listOf(
                PatternRoundEntity(
                    partId = part1Id,
                    orderIndex = 0,
                    roundLabel = "R1",
                    repeatCount = 1,
                    instruction = "6 pb en anillo mágico",
                    stitchCount = "(6)",
                    note = "Usar marcador de puntos"
                ),
                PatternRoundEntity(
                    partId = part1Id,
                    orderIndex = 1,
                    roundLabel = "R2",
                    repeatCount = 1,
                    instruction = "6 aum",
                    stitchCount = "(12)"
                ),
                PatternRoundEntity(
                    partId = part1Id,
                    orderIndex = 2,
                    roundLabel = "R3",
                    repeatCount = 1,
                    instruction = "[1 pb, 1 aum] x 6",
                    stitchCount = "(18)"
                ),
                PatternRoundEntity(
                    partId = part1Id,
                    orderIndex = 3,
                    roundLabel = "R4-6",
                    repeatCount = 3,
                    instruction = "1 pb en cada pto",
                    stitchCount = "(18)",
                    note = "3 vueltas rectas sin aumentos"
                ),
                PatternRoundEntity(
                    partId = part1Id,
                    orderIndex = 4,
                    roundLabel = "R7",
                    repeatCount = 1,
                    instruction = "[1 pb, 1 dism] x 6",
                    stitchCount = "(12)",
                    note = "Rellenar firmemente con vellón siliconado"
                ),
                PatternRoundEntity(
                    partId = part1Id,
                    orderIndex = 5,
                    roundLabel = "R8",
                    repeatCount = 1,
                    instruction = "6 dism",
                    stitchCount = "(6)",
                    note = "Cerrar con aguja lanera"
                )
            )
        )

        // Part 2: Piernas A
        val part2Id = dao.insertPart(
            PatternPartEntity(
                patternId = ranitaId,
                orderIndex = 1,
                title = "P2: Piernas A",
                baseNote = "Tejer 2 piezas iguales",
                footerNote = "No rellenar"
            )
        )
        dao.insertRounds(
            listOf(
                PatternRoundEntity(
                    partId = part2Id,
                    orderIndex = 0,
                    roundLabel = "R1",
                    repeatCount = 1,
                    instruction = "5 pb en anillo mágico",
                    stitchCount = "(5)"
                ),
                PatternRoundEntity(
                    partId = part2Id,
                    orderIndex = 1,
                    roundLabel = "R2-4",
                    repeatCount = 3,
                    instruction = "1 pb en cada pto",
                    stitchCount = "(5)"
                )
            )
        )

        // Part 3: Piernas B
        val part3Id = dao.insertPart(
            PatternPartEntity(
                patternId = ranitaId,
                orderIndex = 2,
                title = "P3: Piernas B",
                baseNote = "BASE 7 Chains",
                footerNote = "Rematar"
            )
        )
        dao.insertRounds(
            listOf(
                PatternRoundEntity(
                    partId = part3Id,
                    orderIndex = 0,
                    roundLabel = "R1",
                    repeatCount = 1,
                    instruction = "Empieza en 2da cad desde aguja: 5 pb, 3 pb en el último pto, tejer del otro lado: 4 pb, 1 aum",
                    stitchCount = "(14)"
                ),
                PatternRoundEntity(
                    partId = part3Id,
                    orderIndex = 1,
                    roundLabel = "R2",
                    repeatCount = 1,
                    instruction = "1 aum, 4 pb, 3 aum, 4 pb, 2 aum",
                    stitchCount = "(20)"
                )
            )
        )
    }
}
