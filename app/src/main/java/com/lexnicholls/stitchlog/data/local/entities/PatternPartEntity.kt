package com.lexnicholls.stitchlog.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pattern_parts",
    foreignKeys = [
        ForeignKey(
            entity = PatternEntity::class,
            parentColumns = ["id"],
            childColumns = ["patternId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["patternId"])]
)
data class PatternPartEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patternId: Long,
    val orderIndex: Int,
    val title: String,
    val baseNote: String? = null,
    val footerNote: String? = null,
    val currentRoundIndex: Int = 0,
    val currentSubRound: Int = 1,
    val isExtra: Boolean = false
)
