package com.lexnicholls.stitchlog.data.local.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.lexnicholls.stitchlog.data.local.entities.PatternPartEntity
import com.lexnicholls.stitchlog.data.local.entities.PatternRoundEntity

data class PartWithRounds(
    @Embedded val part: PatternPartEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "partId"
    )
    val rounds: List<PatternRoundEntity>
)
