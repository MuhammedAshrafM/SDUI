package com.moashraf.feature_sdui

import com.moashraf.core.model.SduiEnvelope
import com.moashraf.feature_sdui.cache.EnvelopeDao
import com.moashraf.feature_sdui.cache.EnvelopeEntity
import com.moashraf.network.repository.SduiRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

/** Extension wrapper to combine remote and cached data. */
class SduiRepositoryExt @Inject constructor(
    private val base: SduiRepository,
    private val dao: EnvelopeDao,
    private val json: Json
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    fun getScreen(screenId: String): Flow<Result<SduiEnvelope>> =
        combine(base.getScreen(screenId), dao.observe(screenId)) { remoteResult, cached ->
            remoteResult.onSuccess { env ->
                scope.launch { dao.upsert(EnvelopeEntity(env.screenId, env.version, json.encodeToString(env))) }
            }
            remoteResult.recoverCatching {
                cached?.let { json.decodeFromString(SduiEnvelope.serializer(), it.json) } ?: throw it
            }
        }
} 