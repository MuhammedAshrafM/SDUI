package com.moashraf.network.repository

import android.content.Context
import com.moashraf.core.model.SduiEnvelope
import com.moashraf.network.api.SduiApi
import com.moashraf.network.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SduiRepository @Inject constructor(
    private val api: SduiApi,
    private val json: Json,
    private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    /** Load from backend; on failure fall back to bundled assets mock. */
    fun getScreen(screenId: String): Flow<Result<SduiEnvelope>> = flow {
        try {
            val remote = api.getScreen(screenId)
            emit(Result.success(remote))
        } catch (t: Throwable) {
            val local = loadFromAssetsOrNull(screenId)
            if (local != null) emit(Result.success(local)) else emit(Result.failure(t))
        }
    }

    private suspend fun loadFromAssetsOrNull(screenId: String): SduiEnvelope? = withContext(ioDispatcher) {
        runCatching {
            val fileName = "sdui/$screenId.json"
            context.assets.open(fileName).use { input ->
                val text = input.bufferedReader().readText()
                json.decodeFromString<SduiEnvelope>(text)
            }
        }.getOrNull()
    }
} 