package com.lexnicholls.stitchlog.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "utilities")
data class UtilityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: String? = null,
    val sourceUrl: String? = null,
    val localVideoPath: String? = null,
    val thumbnailPath: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
