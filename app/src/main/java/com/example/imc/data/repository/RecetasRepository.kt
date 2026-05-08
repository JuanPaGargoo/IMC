package com.example.imc.data.repository

import com.example.imc.data.api.RetrofitClient
import com.example.imc.data.model.Receta
import com.example.imc.data.model.RecetaDetalle

class RecetasRepository {

    private val api = RetrofitClient.apiService

    suspend fun obtenerCategorias(): Result<List<String>> {
        return try {
            val response = api.obtenerCategorias()
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it.categorias)
                } ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerRecetas(categoria: String? = null): Result<List<Receta>> {
        return try {
            val response = api.obtenerRecetas(categoria)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it.recetas)
                } ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerRecetaDetalle(id: String): Result<RecetaDetalle> {
        return try {
            val response = api.obtenerRecetaDetalle(id)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerRecetaAleatoria(): Result<RecetaDetalle> {
        return try {
            val response = api.obtenerRecetaAleatoria()
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
