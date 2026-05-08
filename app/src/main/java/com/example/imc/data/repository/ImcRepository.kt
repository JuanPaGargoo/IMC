package com.example.imc.data.repository

import com.example.imc.data.api.RetrofitClient
import com.example.imc.data.model.ImcHistorialItem
import com.example.imc.data.model.ImcRequest
import com.example.imc.data.model.ImcResponse

class ImcRepository {

    private val api = RetrofitClient.apiService

    suspend fun calcularImc(request: ImcRequest): Result<ImcResponse> {
        return try {
            val response = api.calcularImc(request)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Respuesta vacía del servidor"))
            } else {
                Result.failure(Exception("Error ${response.code()}: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerHistorial(): Result<List<ImcHistorialItem>> {
        return try {
            val response = api.obtenerHistorial()
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it.historial)
                } ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarRegistro(id: Int): Result<Unit> {
        return try {
            val response = api.eliminarRegistro(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
