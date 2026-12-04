package com.example.monitoreossilos

import com.example.monitoreossilos.model.EstadoSilo
import com.example.monitoreossilos.model.Silo
import com.example.monitoreossilos.model.TipoMovimiento
import com.example.monitoreossilos.validation.SiloValidator
import org.junit.Assert.*
import org.junit.Test

class SiloUnitTest {

    private fun crearSilo(
        capacidad: Double = 10000.0,
        nivel: Double = 5000.0,
        consumo: Double = 500.0
    ) = Silo(
        idSilo = "SILO-01",
        granjaNombre = "Granja Norte",
        tipoAlimento = "Maiz",
        capacidadTotalKg = capacidad,
        nivelActualKg = nivel,
        consumoDiarioKg = consumo,
        fechaActualizacion = 0L
    )

    @Test
    fun `Silo calcula porcentaje, estado CRITICO y dias restantes correctamente`() {
        val silo = crearSilo(capacidad = 10000.0, nivel = 1500.0, consumo = 500.0)

        assertEquals(15.0, silo.porcentajeDisponible, 0.01)
        assertEquals(EstadoSilo.CRITICO, silo.estado)
        assertEquals(3, silo.diasRestantes)
    }

    @Test
    fun `Silo clasifica correctamente estados ADVERTENCIA y NORMAL`() {
        val siloAdvertencia = crearSilo(capacidad = 10000.0, nivel = 2500.0) // 25%
        val siloNormal = crearSilo(capacidad = 10000.0, nivel = 8000.0)      // 80%

        assertEquals(EstadoSilo.ADVERTENCIA, siloAdvertencia.estado)
        assertEquals(EstadoSilo.NORMAL, siloNormal.estado)
    }

    @Test
    fun `Silo devuelve diasRestantes null cuando el consumo diario es cero`() {
        val silo = crearSilo(consumo = 0.0)

        assertNull(silo.diasRestantes)
    }

    @Test
    fun `SiloValidator valida formato de ID correctamente`() {
        assertNull(SiloValidator.validarId("SILO-04"))
        assertNull(SiloValidator.validarId("silo-120"))
        assertNotNull(SiloValidator.validarId("ABC-1"))
        assertNotNull(SiloValidator.validarId(""))
    }

    @Test
    fun `SiloValidator rechaza nivel actual mayor a la capacidad total`() {
        val error = SiloValidator.validarNivel(valor = "12000", capacidad = "10000")

        assertNotNull(error)
        assertEquals("No puede superar la capacidad total", error)
    }

    @Test
    fun `SiloValidator rechaza carga que supera capacidad y descarga mayor al nivel actual`() {
        val silo = crearSilo(capacidad = 10000.0, nivel = 8000.0)

        val errorCarga = SiloValidator.validarCantidadMovimiento("3000", TipoMovimiento.CARGA, silo)
        val errorDescarga = SiloValidator.validarCantidadMovimiento("9000", TipoMovimiento.DESCARGA, silo)
        val cargaValida = SiloValidator.validarCantidadMovimiento("1500", TipoMovimiento.CARGA, silo)

        assertNotNull(errorCarga)
        assertNotNull(errorDescarga)
        assertNull(cargaValida)
    }

    @Test
    fun `SiloValidator parsea decimales escritos con coma`() {
        val resultado = SiloValidator.parsearNumero("1500,5")

        assertEquals(1500.5, resultado!!, 0.001)
    }
}