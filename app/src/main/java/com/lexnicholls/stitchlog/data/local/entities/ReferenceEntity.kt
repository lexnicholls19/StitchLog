package com.lexnicholls.stitchlog.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "references")
data class ReferenceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val url: String,
    val platform: String,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
