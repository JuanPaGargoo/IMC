package com.example.imc.data.model

data class ImcRequest(
    val peso: Double,
    val altura: Double,
    val edad: Int? = null,
    val sexo: String = "hombre"
)
