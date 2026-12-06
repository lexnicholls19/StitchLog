package com.lexnicholls.stitchlog.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ideas")
data class IdeaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val imagePath: String? = null,
    val sourceUrl: String? = null,
    val isPaid: Boolean = false,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
