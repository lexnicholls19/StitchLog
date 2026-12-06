package com.lexnicholls.stitchlog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.lexnicholls.stitchlog.data.local.entities.PatternEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternRoundEntity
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
}
