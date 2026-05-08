package com.example.imc.data.model

data class ImcResponse(
    val imc: Double,
    val categoria: String,
    val color: String,
    val recomendacion: String,
    val peso_ideal: Double,
    val peso_minimo_saludable: Double,
    val peso_maximo_saludable: Double,
    val diferencia_peso: Double,
    val edad: Int?,
    val sexo: String
)
