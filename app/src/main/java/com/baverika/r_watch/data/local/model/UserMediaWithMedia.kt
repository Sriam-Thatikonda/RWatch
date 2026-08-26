package com.baverika.r_watch.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.baverika.r_watch.data.local.entity.MediaEntity
import com.baverika.r_watch.data.local.entity.UserMediaEntity

data class UserMediaWithMedia(
    @Embedded val userMedia: UserMediaEntity,
    @Relation(
        parentColumn = "media_id",
        entityColumn = "id"
    )
    val media: MediaEntity
)
