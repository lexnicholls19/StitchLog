package com.lexnicholls.stitchlog.data.local.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.lexnicholls.stitchlog.data.local.entities.PatternEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity

data class PatternWithParts(
    @Embedded val pattern: PatternEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "patternId"
    )
    val parts: List<PatternPartEntity>
)
