package com.example.imc.data.model

data class ImcHistorialItem(
    val id: Int,
    val fecha: String,
    val peso: Double,
    val altura: Double,
    val edad: Int?,
    val sexo: String,
    val imc: Double,
    val categoria: String,
    val color: String,
    val peso_ideal: Double,
    val peso_minimo_saludable: Double,
    val peso_maximo_saludable: Double,
    val diferencia_peso: Double
)
