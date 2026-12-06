package com.lexnicholls.stitchlog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.lexnicholls.stitchlog.data.local.entities.IdeaEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternRoundEntity
import com.lexnicholls.stitchlog.data.local.entities.ReferenceEntity
import com.lexnicholls.stitchlog.data.local.entities.UtilityEntity
import com.lexnicholls.stitchlog.data.local.relations.PartWithRounds
import com.lexnicholls.stitchlog.data.local.relations.PatternWithParts
import kotlinx.coroutines.flow.Flow

@Dao
interface StitchLogDao {

    @Transaction
    @Query("SELECT * FROM patterns ORDER BY createdAt DESC")
    fun getAllPatternsWithParts(): Flow<List<PatternWithParts>>

    @Transaction
    @Query("SELECT * FROM patterns WHERE id = :patternId")
    fun getPatternWithParts(patternId: Long): Flow<PatternWithParts?>

    @Transaction
    @Query("SELECT * FROM pattern_parts WHERE id = :partId")
    fun getPartWithRounds(partId: Long): Flow<PartWithRounds?>

    @Query("SELECT COUNT(*) FROM patterns")
    suspend fun getPatternCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPattern(pattern: PatternEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPart(part: PatternPartEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParts(parts: List<PatternPartEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRounds(rounds: List<PatternRoundEntity>): List<Long>

    @Query("UPDATE pattern_parts SET currentRoundIndex = :roundIndex, currentSubRound = :subRound WHERE id = :partId")
    suspend fun updatePartProgress(partId: Long, roundIndex: Int, subRound: Int): Int

    @Update
    suspend fun updatePart(part: PatternPartEntity): Int

    @Update
    suspend fun updatePattern(pattern: PatternEntity): Int

    @Query("DELETE FROM patterns WHERE id = :patternId")
    suspend fun deletePattern(patternId: Long): Int

    @Query("DELETE FROM pattern_parts WHERE id = :partId")
    suspend fun deletePart(partId: Long): Int

    @Query("DELETE FROM pattern_rounds WHERE partId = :partId")
    suspend fun deleteRoundsForPart(partId: Long): Int

    @Transaction
    suspend fun replacePartWithRounds(part: PatternPartEntity, newRounds: List<PatternRoundEntity>): Int {
        deleteRoundsForPart(part.id)
        updatePart(part)
        insertRounds(newRounds.map { it.copy(partId = part.id) })
        return newRounds.size
    }

    // Utilities CRUD
    @Query("SELECT * FROM utilities ORDER BY createdAt DESC")
    fun getAllUtilities(): Flow<List<UtilityEntity>>

    @Query("SELECT * FROM utilities WHERE id = :utilityId")
    fun getUtilityById(utilityId: Long): Flow<UtilityEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUtility(utility: UtilityEntity): Long

    @Update
    suspend fun updateUtility(utility: UtilityEntity): Int

    @Query("DELETE FROM utilities WHERE id = :utilityId")
    suspend fun deleteUtility(utilityId: Long): Int

    // References CRUD
    @Query("SELECT * FROM `references` ORDER BY createdAt DESC")
    fun getAllReferences(): Flow<List<ReferenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReference(reference: ReferenceEntity): Long

    @Update
    suspend fun updateReference(reference: ReferenceEntity): Int

    @Query("DELETE FROM `references` WHERE id = :referenceId")
    suspend fun deleteReference(referenceId: Long): Int

    // Ideas CRUD
    @Query("SELECT * FROM ideas ORDER BY createdAt DESC")
    fun getAllIdeas(): Flow<List<IdeaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: IdeaEntity): Long

    @Update
    suspend fun updateIdea(idea: IdeaEntity): Int

    @Query("DELETE FROM ideas WHERE id = :ideaId")
    suspend fun deleteIdea(ideaId: Long): Int
}
