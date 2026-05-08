package com.example.imc.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.imc.data.model.ImcHistorialItem
import com.example.imc.data.model.ImcRequest
import com.example.imc.data.model.ImcResponse
import com.example.imc.data.repository.ImcRepository
import kotlinx.coroutines.launch

class ImcViewModel : ViewModel() {

    private val repository = ImcRepository()

    var uiState by mutableStateOf(ImcUiState())
        private set

    init {
        cargarHistorial()
    }

    fun cargarHistorial() {
        uiState = uiState.copy(isLoadingHistorial = true)
        viewModelScope.launch {
            repository.obtenerHistorial()
                .onSuccess { historial ->
                    uiState = uiState.copy(isLoadingHistorial = false, historial = historial)
                }
                .onFailure { error ->
                    uiState = uiState.copy(
                        isLoadingHistorial = false,
                        error = error.message ?: "Error al cargar historial"
                    )
                }
        }
    }

    fun calcularImc(peso: String, altura: String, edad: String, sexo: String) {
        val pesoVal = peso.toDoubleOrNull()
        val alturaVal = altura.toDoubleOrNull()
        val edadVal = edad.toIntOrNull()

        if (pesoVal == null || alturaVal == null || pesoVal <= 0 || alturaVal <= 0) {
            uiState = uiState.copy(error = "Ingresa valores válidos para peso y altura")
            return
        }

        uiState = uiState.copy(isLoading = true, error = null, resultado = null)

        viewModelScope.launch {
            val request = ImcRequest(
                peso = pesoVal,
                altura = alturaVal,
                edad = edadVal,
                sexo = sexo
            )
            repository.calcularImc(request)
                .onSuccess { response ->
                    uiState = uiState.copy(isLoading = false, resultado = response)
                    cargarHistorial()
                }
                .onFailure { error ->
                    uiState = uiState.copy(
                        isLoading = false,
                        error = error.message ?: "Error al calcular IMC"
                    )
                }
        }
    }

    fun eliminarRegistro(id: Int) {
        viewModelScope.launch {
            repository.eliminarRegistro(id)
                .onSuccess {
                    cargarHistorial()
                }
                .onFailure { error ->
                    uiState = uiState.copy(error = error.message ?: "Error al eliminar")
                }
        }
    }

    fun limpiarError() {
        uiState = uiState.copy(error = null)
    }
}

data class ImcUiState(
    val isLoading: Boolean = false,
    val isLoadingHistorial: Boolean = false,
    val resultado: ImcResponse? = null,
    val historial: List<ImcHistorialItem> = emptyList(),
    val error: String? = null
)
