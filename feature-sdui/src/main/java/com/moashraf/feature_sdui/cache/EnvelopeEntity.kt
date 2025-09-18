package com.moashraf.feature_sdui.cache

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sdui_envelopes")
data class EnvelopeEntity(
    @PrimaryKey val screenId: String,
    val version: Int,
    val json: String
) 