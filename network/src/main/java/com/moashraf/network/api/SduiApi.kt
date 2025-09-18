package com.moashraf.network.api

import com.moashraf.core.model.SduiEnvelope
import retrofit2.http.GET
import retrofit2.http.Path

interface SduiApi {
    @GET("sdui/screens/{screenId}")
    suspend fun getScreen(@Path("screenId") screenId: String): SduiEnvelope
} 