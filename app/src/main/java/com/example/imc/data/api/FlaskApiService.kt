package com.example.imc.data.api

import com.example.imc.data.model.CategoriasResponse
import com.example.imc.data.model.HistorialResponse
import com.example.imc.data.model.ImcRequest
import com.example.imc.data.model.ImcResponse
import com.example.imc.data.model.RecetaDetalle
import com.example.imc.data.model.RecetasResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FlaskApiService {

    @POST("api/imc")
    suspend fun calcularImc(@Body request: ImcRequest): Response<ImcResponse>

    @GET("api/imc/historial")
    suspend fun obtenerHistorial(): Response<HistorialResponse>

    @DELETE("api/imc/historial/{id}")
    suspend fun eliminarRegistro(@Path("id") id: Int): Response<Unit>

    @GET("api/categorias")
    suspend fun obtenerCategorias(): Response<CategoriasResponse>

    @GET("api/recetas")
    suspend fun obtenerRecetas(@Query("categoria") categoria: String? = null): Response<RecetasResponse>

    @GET("api/recetas/{id}")
    suspend fun obtenerRecetaDetalle(@Path("id") id: String): Response<RecetaDetalle>

    @GET("api/receta-aleatoria")
    suspend fun obtenerRecetaAleatoria(): Response<RecetaDetalle>
}
