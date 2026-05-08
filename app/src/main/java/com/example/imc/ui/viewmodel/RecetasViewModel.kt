package com.example.imc.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.imc.data.model.Receta
import com.example.imc.data.model.RecetaDetalle
import com.example.imc.data.repository.RecetasRepository
import kotlinx.coroutines.launch

class RecetasViewModel : ViewModel() {

    private val repository = RecetasRepository()

    var uiState by mutableStateOf(RecetasUiState())
        private set

    init {
        cargarCategorias()
        cargarRecetas()
    }

    fun cargarCategorias() {
        viewModelScope.launch {
            repository.obtenerCategorias()
                .onSuccess { categorias ->
                    uiState = uiState.copy(categorias = categorias)
                }
                .onFailure {
                    // Silencioso, no es crítico
                }
        }
    }

    fun cargarRecetas(categoria: String? = null) {
        uiState = uiState.copy(isLoading = true, error = null)
        viewModelScope.launch {
            repository.obtenerRecetas(categoria)
                .onSuccess { recetas ->
                    uiState = uiState.copy(isLoading = false, recetas = recetas)
                }
                .onFailure { error ->
                    uiState = uiState.copy(
                        isLoading = false,
                        error = error.message ?: "Error al cargar recetas"
                    )
                }
        }
    }

    fun seleccionarReceta(receta: Receta) {
        uiState = uiState.copy(recetaSeleccionada = null, isLoadingDetalle = true)
        viewModelScope.launch {
            repository.obtenerRecetaDetalle(receta.id)
                .onSuccess { detalle ->
                    uiState = uiState.copy(isLoadingDetalle = false, recetaSeleccionada = detalle)
                }
                .onFailure { error ->
                    uiState = uiState.copy(
                        isLoadingDetalle = false,
                        error = error.message ?: "Error al cargar detalle"
                    )
                }
        }
    }

    fun obtenerRecetaAleatoria() {
        uiState = uiState.copy(recetaSeleccionada = null, isLoadingDetalle = true)
        viewModelScope.launch {
            repository.obtenerRecetaAleatoria()
                .onSuccess { detalle ->
                    uiState = uiState.copy(isLoadingDetalle = false, recetaSeleccionada = detalle)
                }
                .onFailure { error ->
                    uiState = uiState.copy(
                        isLoadingDetalle = false,
                        error = error.message ?: "Error al cargar receta aleatoria"
                    )
                }
        }
    }

    fun cerrarDetalle() {
        uiState = uiState.copy(recetaSeleccionada = null)
    }

    fun limpiarError() {
        uiState = uiState.copy(error = null)
    }
}

data class RecetasUiState(
    val isLoading: Boolean = false,
    val isLoadingDetalle: Boolean = false,
    val recetas: List<Receta> = emptyList(),
    val categorias: List<String> = emptyList(),
    val recetaSeleccionada: RecetaDetalle? = null,
    val error: String? = null
)
