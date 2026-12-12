package com.example.monitoreossilos

import com.example.monitoreossilos.network.CurrentWeather
import com.example.monitoreossilos.network.WeatherApiService
import com.example.monitoreossilos.network.WeatherResponse
import com.example.monitoreossilos.ui.ClimaViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClimaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaExitosaDeApiExternaActualizaEstado() = runTest {
        val api = mockk<WeatherApiService>()
        coEvery { api.obtenerClimaMelipilla(any(), any(), any()) } returns WeatherResponse(
            current_weather = CurrentWeather(
                temperature = 23.5,
                windspeed = 12.4,
                weathercode = 0
            )
        )

        val vm = ClimaViewModel(api)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.cargando)
        assertEquals(23.5, state.temperatura)
        assertEquals(12.4, state.vientoKmh)
        assertEquals("Despejado", state.descripcion)
        assertNull(state.error)
    }

    @Test
    fun errorDeRedNoCrasheaYMuestraMensajeSeguro() = runTest {
        val api = mockk<WeatherApiService>()
        coEvery { api.obtenerClimaMelipilla(any(), any(), any()) } throws RuntimeException("Sin conexión")

        val vm = ClimaViewModel(api)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.cargando)
        assertNotNull(state.error)
    }

    @Test
    fun traducirCodigoClimaDevuelveDescripcionesEsperadas() = runTest {
        val api = mockk<WeatherApiService>(relaxed = true)
        val vm = ClimaViewModel(api)

        assertEquals("Despejado", vm.traducirCodigoClima(0))
        assertEquals("Parcialmente nublado", vm.traducirCodigoClima(2))
        assertEquals("Niebla", vm.traducirCodigoClima(45))
        assertEquals("Lluvia (vigilar humedad)", vm.traducirCodigoClima(61))
        assertEquals("Condición variable", vm.traducirCodigoClima(99))
    }
}