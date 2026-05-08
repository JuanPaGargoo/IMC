package com.example.imc.data.model

data class RecetaDetalle(
    val id: String,
    val nombre: String,
    val imagen: String,
    val categoria: String,
    val area: String,
    val instrucciones: String,
    val ingredientes: List<Ingrediente>,
    val youtube: String
)
