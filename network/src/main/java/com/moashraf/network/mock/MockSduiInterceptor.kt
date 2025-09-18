package com.moashraf.network.mock

import android.content.Context
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import javax.inject.Inject

class MockSduiInterceptor @Inject constructor(
    private val context: Context,
    private val json: Json
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url
        // Match /sdui/screens/{screenId}
        if (url.pathSegments.size >= 3 && url.pathSegments[0] == "sdui" && url.pathSegments[1] == "screens") {
            val screenId = url.pathSegments[2]
            val assetPath = "sdui/$screenId.json"
            val body = runCatching { context.assets.open(assetPath).bufferedReader().use { it.readText() } }.getOrNull()
            if (body != null) {
                return Response.Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
        }
        return chain.proceed(request)
    }
} 