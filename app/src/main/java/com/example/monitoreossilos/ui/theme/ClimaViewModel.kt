package com.example.monitoreossilos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitoreossilos.network.WeatherApiService
import com.example.monitoreossilos.network.WeatherClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClimaUiState(
    val cargando: Boolean = false,
    val temperatura: Double? = null,
    val vientoKmh: Double? = null,
    val weatherCode: Int = 0,
    val descripcion: String = "",
    val error: String? = null
)

class ClimaViewModel(
    private val api: WeatherApiService
) : ViewModel() {

    // Constructor sin argumentos para que Compose pueda crearlo con viewModel()
    constructor() : this(WeatherClient.api)

    private val _uiState = MutableStateFlow(ClimaUiState(cargando = true))
    val uiState: StateFlow<ClimaUiState> = _uiState.asStateFlow()

    init {
        cargarClima()
    }

    fun cargarClima() {
        viewModelScope.launch {
            _uiState.value = ClimaUiState(cargando = true)
            try {
                val clima = api.obtenerClimaMelipilla().current_weather
                _uiState.value = ClimaUiState(
                    cargando = false,
                    temperatura = clima.temperature,
                    vientoKmh = clima.windspeed,
                    weatherCode = clima.weathercode,
                    descripcion = traducirCodigoClima(clima.weathercode)
                )
            } catch (e: Exception) {
                _uiState.value = ClimaUiState(
                    cargando = false,
                    error = "Clima no disponible (los silos siguen operativos)"
                )
            }
        }
    }

    fun traducirCodigoClima(code: Int): String = when (code) {
        0 -> "Despejado"
        1, 2, 3 -> "Parcialmente nublado"
        45, 48 -> "Niebla"
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> "Lluvia (vigilar humedad)"
        else -> "Condición variable"
    }
}