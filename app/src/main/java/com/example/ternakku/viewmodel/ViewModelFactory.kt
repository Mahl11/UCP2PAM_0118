package com.example.ternakku.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

class ViewModelFactory(context: Context) : ViewModelProvider.Factory {

    private val tokenManager = TokenManager(context.applicationContext)
    private val apiService = RetrofitClient.getApiService(tokenManager)
    private val authRepository = AuthRepository(apiService, tokenManager)
    private val hewanRepository = HewanRepository(apiService)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(authRepository) as T
            modelClass.isAssignableFrom(HewanViewModel::class.java) ->
                HewanViewModel(hewanRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
