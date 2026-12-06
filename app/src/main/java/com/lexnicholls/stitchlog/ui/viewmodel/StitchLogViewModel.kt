package com.lexnicholls.stitchlog.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lexnicholls.stitchlog.data.StitchLogRepository
import com.lexnicholls.stitchlog.data.local.StitchLogDatabase
import com.lexnicholls.stitchlog.data.local.entities.IdeaEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.entities.ReferenceEntity
import com.lexnicholls.stitchlog.data.local.entities.UtilityEntity
import com.lexnicholls.stitchlog.data.local.relations.PartWithRounds
import com.lexnicholls.stitchlog.data.local.relations.PatternWithParts
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StitchLogViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StitchLogRepository

    val allPatterns: StateFlow<List<PatternWithParts>>
    val allUtilities: StateFlow<List<UtilityEntity>>
    val allReferences: StateFlow<List<ReferenceEntity>>
    val allIdeas: StateFlow<List<IdeaEntity>>

    private val patternCache = mutableMapOf<Long, StateFlow<PatternWithParts?>>()
    private val partCache = mutableMapOf<Long, StateFlow<PartWithRounds?>>()
    private val utilityCache = mutableMapOf<Long, StateFlow<UtilityEntity?>>()

    init {
        val dao = StitchLogDatabase.getDatabase(application).stitchLogDao()
        repository = StitchLogRepository(dao)

        allPatterns = repository.allPatterns.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allUtilities = repository.allUtilities.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allReferences = repository.allReferences.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allIdeas = repository.allIdeas.stateIn(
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

    fun getUtility(utilityId: Long): StateFlow<UtilityEntity?> {
        return utilityCache.getOrPut(utilityId) {
            repository.getUtility(utilityId).stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
        }
    }

    fun createPattern(name: String, youtubeUrl: String?, hasExtras: Boolean = false) {
        viewModelScope.launch {
            repository.createPattern(name, youtubeUrl, hasExtras)
        }
    }

    suspend fun createPatternWithDetails(
        name: String,
        youtubeUrl: String?,
        notes: String?,
        referencePhotoUri: String?,
        hasExtras: Boolean
    ): Long {
        return repository.createPatternWithDetails(
            name = name,
            youtubeUrl = youtubeUrl,
            notes = notes,
            referencePhotoUri = referencePhotoUri,
            hasExtras = hasExtras
        )
    }

    suspend fun insertUtility(utility: UtilityEntity): Long {
        return repository.insertUtility(utility)
    }

    fun updateUtility(utility: UtilityEntity) {
        viewModelScope.launch {
            repository.updateUtility(utility)
        }
    }

    fun deleteUtility(utility: UtilityEntity) {
        viewModelScope.launch {
            repository.deleteUtility(utility)
        }
    }

    // References
    fun insertReference(name: String, url: String, notes: String?) {
        viewModelScope.launch {
            val urlLower = url.lowercase()
            val platform = when {
                urlLower.contains("youtube.com") || urlLower.contains("youtu.be") -> "YOUTUBE"
                urlLower.contains("instagram.com") || urlLower.contains("instagr.am") -> "INSTAGRAM"
                else -> "OTHER"
            }
            repository.insertReference(
                ReferenceEntity(
                    name = name,
                    url = url,
                    platform = platform,
                    notes = notes?.takeIf { it.isNotBlank() }
                )
            )
        }
    }

    fun updateReference(reference: ReferenceEntity) {
        viewModelScope.launch {
            repository.updateReference(reference)
        }
    }

    fun deleteReference(referenceId: Long) {
        viewModelScope.launch {
            repository.deleteReference(referenceId)
        }
    }

    // Ideas
    fun insertIdea(title: String, imagePath: String?, sourceUrl: String?, isPaid: Boolean, notes: String?) {
        viewModelScope.launch {
            repository.insertIdea(
                IdeaEntity(
                    title = title,
                    imagePath = imagePath,
                    sourceUrl = sourceUrl?.takeIf { it.isNotBlank() },
                    isPaid = isPaid,
                    notes = notes?.takeIf { it.isNotBlank() }
                )
            )
        }
    }

    fun updateIdea(idea: IdeaEntity) {
        viewModelScope.launch {
            repository.updateIdea(idea)
        }
    }

    fun deleteIdea(idea: IdeaEntity) {
        viewModelScope.launch {
            repository.deleteIdea(idea)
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
        rawRoundsText: String,
        isExtra: Boolean = false
    ) {
        viewModelScope.launch {
            repository.createPartForPattern(
                patternId = patternId,
                orderIndex = orderIndex,
                title = title,
                baseNote = baseNote,
                footerNote = footerNote,
                rawRoundsText = rawRoundsText,
                isExtra = isExtra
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
