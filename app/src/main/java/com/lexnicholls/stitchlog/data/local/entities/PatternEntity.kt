package com.lexnicholls.stitchlog.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patterns")
data class PatternEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val referencePhotoUri: String? = null,
    val myResultPhotoUri: String? = null,
    val youtubeUrl: String? = null,
    val pdfUri: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val hasExtras: Boolean = false
)
