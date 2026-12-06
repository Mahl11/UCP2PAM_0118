package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor OkHttp untuk menyisipkan header Bearer JWT pada endpoint terproteksi
 * serta membersihkan sesi lokal bila server menolak otorisasi (401/403).
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    companion object {
        private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublicAuth = path.contains("auth/login") || path.contains("auth/register")

        val token = if (!isPublicAuth) {
            runBlocking { tokenManager.token.firstOrNull() }
        } else {
            null
        }

        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")

        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())

        if (!isPublicAuth && (response.code == 401 || response.code == 403)) {
            runBlocking { tokenManager.clearSession() }
            _sessionExpired.tryEmit(Unit)
        }

        return response
    }
}
