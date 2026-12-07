package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.parseApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val tokenFlow: Flow<String?> = tokenManager.token
    val usernameFlow: Flow<String?> = tokenManager.username

    suspend fun hasToken(): Boolean = !tokenManager.token.firstOrNull().isNullOrBlank()

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email = email.trim().lowercase(), password = password))
            val body = response.body()
            if (response.isSuccessful && body != null && !body.token.isNullOrBlank() && body.user != null) {
                tokenManager.saveSession(
                    token = body.token,
                    userId = body.user.id,
                    username = body.user.username
                )
                Result.success(body)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Login gagal (${response.code()})")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Jaringan bermasalah"}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Registrasi gagal (${response.code()})")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage ?: "Jaringan bermasalah"}"))
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
