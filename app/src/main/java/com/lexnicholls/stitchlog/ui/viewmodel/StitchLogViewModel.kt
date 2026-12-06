package com.lexnicholls.stitchlog.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lexnicholls.stitchlog.data.StitchLogRepository
import com.lexnicholls.stitchlog.data.local.StitchLogDatabase
import com.lexnicholls.stitchlog.data.local.entities.PatternEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.relations.PartWithRounds
import com.lexnicholls.stitchlog.data.local.relations.PatternWithParts
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StitchLogViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StitchLogRepository

    val allPatterns: StateFlow<List<PatternWithParts>>

    private val patternCache = mutableMapOf<Long, StateFlow<PatternWithParts?>>()
    private val partCache = mutableMapOf<Long, StateFlow<PartWithRounds?>>()

    init {
        val dao = StitchLogDatabase.getDatabase(application).stitchLogDao()
        repository = StitchLogRepository(dao)

        allPatterns = repository.allPatterns.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed initial data if empty
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
    }

    fun getPattern(patternId: Long): StateFlow<PatternWithParts?> {
        return patternCache.getOrPut(patternId) {
            repository.getPattern(patternId).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
        }
    }

    fun getPartWithRounds(partId: Long): StateFlow<PartWithRounds?> {
        return partCache.getOrPut(partId) {
            repository.getPartWithRounds(partId).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
        }
    }

    fun createPattern(name: String, youtubeUrl: String?) {
        viewModelScope.launch {
            repository.createPattern(name, youtubeUrl)
        }
    }

    fun updatePattern(pattern: PatternEntity) {
        viewModelScope.launch {
            repository.updatePattern(pattern)
        }
    }

    fun deletePattern(patternId: Long) {
        viewModelScope.launch {
            repository.deletePattern(patternId)
        }
    }

    fun deletePart(partId: Long) {
        viewModelScope.launch {
            repository.deletePart(partId)
        }
    }

    fun createPartForPattern(
        patternId: Long,
        orderIndex: Int,
        title: String,
        baseNote: String?,
        footerNote: String?,
        rawRoundsText: String
    ) {
        viewModelScope.launch {
            repository.createPartForPattern(
                patternId = patternId,
                orderIndex = orderIndex,
                title = title,
                baseNote = baseNote,
                footerNote = footerNote,
                rawRoundsText = rawRoundsText
            )
        }
    }

    fun savePartWithRounds(part: PatternPartEntity, rawRoundsText: String) {
        viewModelScope.launch {
            repository.savePartWithRounds(part, rawRoundsText)
        }
    }

    fun updatePartProgress(partId: Long, roundIndex: Int, subRound: Int) {
        viewModelScope.launch {
            repository.updatePartProgress(partId, roundIndex, subRound)
        }
    }

    fun incrementRound(partWithRounds: PartWithRounds) {
        val part = partWithRounds.part
        val rounds = partWithRounds.rounds.sortedBy { it.orderIndex }
        if (rounds.isEmpty()) return

        val currentRoundIndex = part.currentRoundIndex.coerceIn(0, rounds.lastIndex)
        val currentRound = rounds[currentRoundIndex]
        val currentSubRound = part.currentSubRound

        if (currentSubRound < currentRound.repeatCount) {
            // Increment sub-round
            updatePartProgress(part.id, currentRoundIndex, currentSubRound + 1)
        } else if (currentRoundIndex < rounds.lastIndex) {
            // Move to next round
            updatePartProgress(part.id, currentRoundIndex + 1, 1)
        }
    }

    fun decrementRound(partWithRounds: PartWithRounds) {
        val part = partWithRounds.part
        val rounds = partWithRounds.rounds.sortedBy { it.orderIndex }
        if (rounds.isEmpty()) return

        val currentRoundIndex = part.currentRoundIndex.coerceIn(0, rounds.lastIndex)
        val currentSubRound = part.currentSubRound

        if (currentSubRound > 1) {
            // Decrement sub-round
            updatePartProgress(part.id, currentRoundIndex, currentSubRound - 1)
        } else if (currentRoundIndex > 0) {
            // Move to previous round at its maximum repeatCount
            val prevRoundIndex = currentRoundIndex - 1
            val prevRepeatCount = rounds[prevRoundIndex].repeatCount
            updatePartProgress(part.id, prevRoundIndex, prevRepeatCount)
        }
    }
}
