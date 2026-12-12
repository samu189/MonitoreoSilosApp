package com.example.monitoreossilos

import com.example.monitoreossilos.data.MedicionEntity
import com.example.monitoreossilos.data.MovimientoEntity
import com.example.monitoreossilos.data.SiloDao
import com.example.monitoreossilos.data.SiloRepository
import com.example.monitoreossilos.model.Silo
import com.example.monitoreossilos.model.TipoMovimiento
import com.example.monitoreossilos.network.SiloApiService
import com.example.monitoreossilos.network.toDto
import com.example.monitoreossilos.network.toSilo
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SiloRepositoryTest {

    private lateinit var api: SiloApiService
    private lateinit var dao: SiloDao
    private lateinit var repository: SiloRepository

    private val siloA = Silo(
        idSilo = "SILO-01",
        granjaNombre = "Granja A",
        tipoAlimento = "Maíz",
        capacidadTotalKg = 10000.0,
        nivelActualKg = 7500.0,
        consumoDiarioKg = 400.0,
        fechaActualizacion = 1700000000000L
    )

    private val siloB = Silo(
        idSilo = "SILO-02",
        granjaNombre = "Granja B",
        tipoAlimento = "Trigo",
        capacidadTotalKg = 8000.0,
        nivelActualKg = 1200.0,
        consumoDiarioKg = 300.0,
        fechaActualizacion = 1700000000000L
    )

    @Before
    fun setup() {
        api = mockk(relaxed = true)
        dao = mockk(relaxed = true)
        repository = SiloRepository(api, dao)
    }

    @Test
    fun allSilosRetornaListaOrdenadaPorGranjaYId() = runTest {
        coEvery { api.obtenerSilos() } returns listOf(siloB.toDto(), siloA.toDto())

        val resultado = repository.allSilos.first()

        assertEquals(2, resultado.size)
        assertEquals("SILO-01", resultado[0].idSilo)
        assertEquals("SILO-02", resultado[1].idSilo)
    }

    @Test
    fun allSilosRetornaListaVaciaSiFallaElBackend() = runTest {
        coEvery { api.obtenerSilos() } throws RuntimeException("Backend apagado")

        val resultado = repository.allSilos.first()

        assertTrue(resultado.isEmpty())
    }

    @Test
    fun observarSiloEncuentraPorIdYRetornaNullSiNoExiste() = runTest {
        coEvery { api.obtenerSilos() } returns listOf(siloA.toDto())

        val encontrado = repository.observarSilo("SILO-01").first()
        val inexistente = repository.observarSilo("SILO-999").first()

        assertEquals("SILO-01", encontrado?.idSilo)
        assertNull(inexistente)
    }

    @Test
    fun observarMovimientosYMedicionesLeenDesdeRoom() = runTest {
        every { dao.observarMovimientos("SILO-01") } returns flowOf(
            listOf(
                MovimientoEntity(
                    idSilo = "SILO-01",
                    tipo = TipoMovimiento.CARGA.name,
                    cantidadKg = 500.0,
                    observacion = "Ingreso camión",
                    fecha = 1700000000000L
                )
            )
        )
        every { dao.observarMediciones("SILO-01") } returns flowOf(
            listOf(
                MedicionEntity(
                    idSilo = "SILO-01",
                    nivelKg = 7500.0,
                    fecha = 1700000000000L
                )
            )
        )

        val movimientos = repository.observarMovimientos("SILO-01").first()
        val mediciones = repository.observarMediciones("SILO-01").first()

        assertEquals(1, movimientos.size)
        assertEquals(1, mediciones.size)
    }

    @Test
    fun insertSiloExitosoEnviaAlBackendYGuardaMedicionEnRoom() = runTest {
        coEvery { api.obtenerSilos() } returns emptyList()

        repository.insertSilo(siloA)

        coVerify { api.crearSilo(any()) }
        coVerify { dao.insertMedicion(any()) }
    }

    @Test
    fun insertSiloSiFallaApiNoRegistraMedicionEnRoom() = runTest {
        coEvery { api.obtenerSilos() } returns emptyList()
        coEvery { api.crearSilo(any()) } throws RuntimeException("Error de red")

        repository.insertSilo(siloA)

        coVerify(exactly = 0) { dao.insertMedicion(any()) }
    }

    @Test
    fun registrarMovimientoCargaSumaNivelYPersisteEnApiYRoom() = runTest {
        val actualizado = repository.registrarMovimiento(
            silo = siloA,
            tipo = TipoMovimiento.CARGA,
            cantidadKg = 1000.0,
            observacion = "Carga semanal"
        )

        assertEquals(8500.0, actualizado.nivelActualKg, 0.01)
        coVerify { api.actualizarSilo("SILO-01", any()) }
        coVerify { dao.insertMovimiento(any()) }
        coVerify { dao.insertMedicion(any()) }
    }

    @Test
    fun registrarMovimientoDescargaRestaNivel() = runTest {
        val actualizado = repository.registrarMovimiento(
            silo = siloA,
            tipo = TipoMovimiento.DESCARGA,
            cantidadKg = 500.0,
            observacion = "Consumo diario"
        )

        assertEquals(7000.0, actualizado.nivelActualKg, 0.01)
        coVerify { api.actualizarSilo("SILO-01", any()) }
    }

    @Test
    fun registrarMovimientoSiFallaApiRetornaSiloOriginal() = runTest {
        coEvery { api.actualizarSilo(any(), any()) } throws RuntimeException("Timeout")

        val resultado = repository.registrarMovimiento(
            silo = siloA,
            tipo = TipoMovimiento.DESCARGA,
            cantidadKg = 500.0,
            observacion = "Intento sin red"
        )

        assertEquals(siloA.nivelActualKg, resultado.nivelActualKg, 0.01)
        coVerify(exactly = 0) { dao.insertMovimiento(any()) }
    }

    @Test
    fun actualizarFotoEnviaNuevaUriAlBackend() = runTest {
        coEvery { api.obtenerSilos() } returns listOf(siloA.toDto())

        repository.actualizarFoto("SILO-01", "content://silos/foto_nueva.jpg")

        coVerify {
            api.actualizarSilo(
                "SILO-01",
                match { it.toSilo().fotoUri == "content://silos/foto_nueva.jpg" }
            )
        }
    }

    @Test
    fun eliminarSiloRetornaTrueCuandoBackendRespondeExito() = runTest {
        coEvery { api.eliminarSilo("SILO-01") } returns mockk {
            every { isSuccessful } returns true
        }

        val eliminado = repository.eliminarSilo("SILO-01")

        assertTrue(eliminado)
    }

    @Test
    fun eliminarSiloRetornaFalseSiFallaORespuestaEsError() = runTest {
        coEvery { api.eliminarSilo("SILO-01") } throws RuntimeException("Sin conexión")
        assertFalse(repository.eliminarSilo("SILO-01"))

        coEvery { api.eliminarSilo("SILO-02") } returns mockk {
            every { isSuccessful } returns false
        }
        assertFalse(repository.eliminarSilo("SILO-02"))
    }

    @Test
    fun cargarDatosPruebaLimpiaRoomYCargaSilosYMediciones() = runTest {
        repository.cargarDatosPrueba()

        coVerify { dao.borrarMediciones() }
        coVerify { dao.borrarMovimientos() }
        coVerify(atLeast = 1) { api.crearSilo(any()) }
        coVerify { dao.insertAllMediciones(any()) }
    }
}