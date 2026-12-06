package com.example.ternakku.data.repository

import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.parseApiError

class HewanRepository(private val apiService: ApiService) {

    suspend fun getAllHewan(): Result<List<HewanDto>> {
        return try {
            val response = apiService.getHewanList()
            val body = response.body()
            if (response.isSuccessful && body != null && body.success) {
                Result.success(body.data)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Gagal mengambil data ternak (${response.code()})")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi server bermasalah: ${e.localizedMessage ?: "Coba lagi"}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<HewanDto> {
        return try {
            val response = apiService.getHewanById(id)
            val body = response.body()
            if (response.isSuccessful && body != null && body.success && body.data != null) {
                Result.success(body.data)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Data ternak tidak ditemukan")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi server bermasalah: ${e.localizedMessage ?: "Coba lagi"}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<HewanDto> {
        return try {
            val response = apiService.createHewan(request)
            val body = response.body()
            if (response.isSuccessful && body != null && body.success && body.data != null) {
                Result.success(body.data)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Gagal menambah data ternak")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi server bermasalah: ${e.localizedMessage ?: "Coba lagi"}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<HewanDto> {
        return try {
            val response = apiService.updateHewan(id, request)
            val body = response.body()
            if (response.isSuccessful && body != null && body.success && body.data != null) {
                Result.success(body.data)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Gagal memperbarui data ternak")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi server bermasalah: ${e.localizedMessage ?: "Coba lagi"}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            val body = response.body()
            if (response.isSuccessful && body != null && body.success) {
                Result.success(body.message ?: "Data hewan berhasil dihapus")
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Gagal menghapus data ternak")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi server bermasalah: ${e.localizedMessage ?: "Coba lagi"}"))
        }
    }
}
