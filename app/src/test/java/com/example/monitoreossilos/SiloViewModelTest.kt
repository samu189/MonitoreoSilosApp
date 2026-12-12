package com.example.monitoreossilos

import com.example.monitoreossilos.data.SiloRepository
import com.example.monitoreossilos.model.EstadoSilo
import com.example.monitoreossilos.model.Silo
import com.example.monitoreossilos.model.TipoMovimiento
import com.example.monitoreossilos.ui.SiloFormState
import com.example.monitoreossilos.ui.SiloViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SiloViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val siloNormal = Silo(
        idSilo = "SILO-01",
        granjaNombre = "Granja Norte",
        tipoAlimento = "Maíz",
        capacidadTotalKg = 10000.0,
        nivelActualKg = 7500.0,
        consumoDiarioKg = 400.0,
        fechaActualizacion = 1700000000000L
    )

    private val siloCritico = Silo(
        idSilo = "SILO-02",
        granjaNombre = "Granja Sur",
        tipoAlimento = "Trigo",
        capacidadTotalKg = 10000.0,
        nivelActualKg = 1000.0,
        consumoDiarioKg = 500.0,
        fechaActualizacion = 1700000000000L
    )

    private lateinit var repository: SiloRepository
    private lateinit var viewModel: SiloViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        every { repository.allSilos } returns flowOf(listOf(siloNormal, siloCritico))
        every { repository.observarSilo("SILO-01") } returns flowOf(siloNormal)
        every { repository.observarMovimientos(any()) } returns flowOf(emptyList())
        every { repository.observarMediciones(any()) } returns flowOf(emptyList())
        viewModel = SiloViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun guardarSiloConCamposVaciosRetornaFalseYMarcaErrores() {
        val guardado = viewModel.guardarSilo()

        assertFalse(guardado)
        val form = viewModel.formState.value
        assertFalse(form.esValido)
        assertNotNull(form.errorId)
        assertNotNull(form.errorGranja)
        assertNotNull(form.errorTipo)
        assertNotNull(form.errorCapacidad)
        assertNotNull(form.errorNivel)
        assertNotNull(form.errorConsumo)
    }

    @Test
    fun guardarSiloConNivelMayorQueCapacidadRetornaFalse() {
        viewModel.onIdChange("SILO-10")
        viewModel.onGranjaChange("Granja Norte")
        viewModel.onTipoChange("Maíz")
        viewModel.onCapacidadChange("5000")
        viewModel.onNivelChange("6000")
        viewModel.onConsumoChange("300")

        val guardado = viewModel.guardarSilo()

        assertFalse(guardado)
        assertNotNull(viewModel.formState.value.errorNivel)
    }

    @Test
    fun guardarSiloConDatosValidosInsertaEnRepositorio() = runTest {
        viewModel.onIdChange("SILO-15")
        viewModel.onGranjaChange("Granja Central")
        viewModel.onTipoChange("Pellet")
        viewModel.onCapacidadChange("10000")
        viewModel.onNivelChange("8000")
        viewModel.onConsumoChange("400")

        val guardado = viewModel.guardarSilo()
        advanceUntilIdle()

        assertTrue(guardado)
        coVerify { repository.insertSilo(any()) }
    }

    @Test
    fun guardarSiloCriticoEmiteAlerta() = runTest {
        val alertasRecibidas = mutableListOf<Silo>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.alertas.collect { alertasRecibidas.add(it) }
        }

        viewModel.onIdChange("SILO-99")
        viewModel.onGranjaChange("Granja Sur")
        viewModel.onTipoChange("Maíz")
        viewModel.onCapacidadChange("10000")
        viewModel.onNivelChange("1000")
        viewModel.onConsumoChange("400")

        val guardado = viewModel.guardarSilo()
        advanceUntilIdle()

        assertTrue(guardado)
        assertEquals(1, alertasRecibidas.size)
        assertEquals("SILO-99", alertasRecibidas.first().idSilo)
    }

    @Test
    fun limpiarFormularioRestauraEstadoInicial() {
        viewModel.onIdChange("SILO-15")
        viewModel.onGranjaChange("Granja Central")

        viewModel.limpiarFormulario()

        assertEquals(SiloFormState(), viewModel.formState.value)
    }

    @Test
    fun filtroPorEstadoFiltraListaDeSilos() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.silosFiltrados.collect {}
        }

        advanceUntilIdle()
        assertEquals(2, viewModel.silosFiltrados.value.size)

        viewModel.onFiltroChange(EstadoSilo.CRITICO)
        advanceUntilIdle()
        assertEquals(1, viewModel.silosFiltrados.value.size)
        assertEquals("SILO-02", viewModel.silosFiltrados.value.first().idSilo)

        viewModel.onFiltroChange(null)
        advanceUntilIdle()
        assertEquals(2, viewModel.silosFiltrados.value.size)
    }

    @Test
    fun registrarMovimientoValidoActualizaRepositorioYEmiteAlertaSiQuedaCritico() = runTest {
        coEvery {
            repository.registrarMovimiento(any(), any(), any(), any())
        } returns siloCritico

        val alertasRecibidas = mutableListOf<Silo>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.siloSeleccionado.collect {}
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.alertas.collect { alertasRecibidas.add(it) }
        }

        viewModel.seleccionarSilo("SILO-01")
        advanceUntilIdle()

        viewModel.onTipoMovimientoChange(TipoMovimiento.DESCARGA)
        viewModel.onCantidadChange("500")
        viewModel.onObservacionChange("Consumo turno mañana")

        val ok = viewModel.registrarMovimiento()
        advanceUntilIdle()

        assertTrue(ok)
        coVerify {
            repository.registrarMovimiento(
                siloNormal,
                TipoMovimiento.DESCARGA,
                500.0,
                "Consumo turno mañana"
            )
        }
        assertEquals(1, alertasRecibidas.size)
    }

    @Test
    fun guardarFotoLlamaAlRepositorio() = runTest {
        viewModel.guardarFoto("SILO-01", "content://silos/foto1.jpg")
        advanceUntilIdle()

        coVerify { repository.actualizarFoto("SILO-01", "content://silos/foto1.jpg") }
    }

    @Test
    fun eliminarSiloInvocaRepositorioYRetornaResultado() = runTest {
        coEvery { repository.eliminarSilo("SILO-01") } returns true
        var resultado = false

        viewModel.eliminarSilo("SILO-01") { resultado = it }
        advanceUntilIdle()

        assertTrue(resultado)
        coVerify { repository.eliminarSilo("SILO-01") }
    }

    @Test
    fun cargarDatosPruebaEmiteAlertasDeSilosCriticos() = runTest {
        val alertasRecibidas = mutableListOf<Silo>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.alertas.collect { alertasRecibidas.add(it) }
        }

        viewModel.cargarDatosPrueba()
        advanceUntilIdle()

        coVerify { repository.cargarDatosPrueba() }
        assertEquals(1, alertasRecibidas.size)
        assertEquals("SILO-02", alertasRecibidas.first().idSilo)
    }
}