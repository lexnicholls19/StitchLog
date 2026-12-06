package com.lexnicholls.stitchlog.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pattern_rounds",
    foreignKeys = [
        ForeignKey(
            entity = PatternPartEntity::class,
            parentColumns = ["id"],
            childColumns = ["partId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["partId"])]
)
data class PatternRoundEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val partId: Long,
    val orderIndex: Int,
    val roundLabel: String,
    val repeatCount: Int = 1,
    val instruction: String,
    val stitchCount: String? = null,
    val note: String? = null
)
