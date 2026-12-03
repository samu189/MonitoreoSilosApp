package com.example.monitoreossilos.data

import com.example.monitoreossilos.model.Medicion
import com.example.monitoreossilos.model.Movimiento
import com.example.monitoreossilos.model.Silo
import com.example.monitoreossilos.model.TipoMovimiento
import com.example.monitoreossilos.network.SiloApiService
import com.example.monitoreossilos.network.toDto
import com.example.monitoreossilos.network.toSilo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class SiloRepository(
    private val api: SiloApiService,
    private val dao: SiloDao
) {
    // Al cambiar este contador, la lista de silos se vuelve a pedir al backend
    private val refresco = MutableStateFlow(0)

    val allSilos: Flow<List<Silo>> = refresco.map { cargarSilos() }

    fun refrescar() = refresco.update { it + 1 }

    // Ejecuta una llamada de red; si falla (backend apagado, sin red) devuelve null
    private suspend fun <T> intentar(bloque: suspend () -> T): T? =
        try {
            bloque()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    private suspend fun cargarSilos(): List<Silo> =
        intentar { api.obtenerSilos() }
            ?.map { it.toSilo() }
            ?.sortedWith(compareBy({ it.granjaNombre }, { it.idSilo }))
            ?: emptyList()

    fun observarSilo(id: String): Flow<Silo?> =
        allSilos.map { lista -> lista.firstOrNull { it.idSilo == id } }

    fun observarMovimientos(id: String): Flow<List<Movimiento>> =
        dao.observarMovimientos(id).map { lista -> lista.map { it.toDomain() } }

    fun observarMediciones(id: String): Flow<List<Medicion>> =
        dao.observarMediciones(id).map { lista -> lista.map { it.toDomain() } }

    // CREATE / UPDATE desde el formulario (POST: si el ID existe, lo reemplaza)
    suspend fun insertSilo(silo: Silo) {
        val existente = cargarSilos().firstOrNull { it.idSilo == silo.idSilo }
        val conFoto = silo.copy(fotoUri = silo.fotoUri ?: existente?.fotoUri)
        intentar { api.crearSilo(conFoto.toDto()) } ?: return
        dao.insertMedicion(
            MedicionEntity(
                idSilo = silo.idSilo,
                nivelKg = silo.nivelActualKg,
                fecha = silo.fechaActualizacion
            )
        )
        refrescar()
    }

    // UPDATE (PUT): carga o descarga que cambia el nivel del silo
    suspend fun registrarMovimiento(
        silo: Silo,
        tipo: TipoMovimiento,
        cantidadKg: Double,
        observacion: String
    ): Silo {
        val ahora = System.currentTimeMillis()
        val nuevoNivel = when (tipo) {
            TipoMovimiento.CARGA -> silo.nivelActualKg + cantidadKg
            TipoMovimiento.DESCARGA -> silo.nivelActualKg - cantidadKg
        }
        val actualizado = silo.copy(nivelActualKg = nuevoNivel, fechaActualizacion = ahora)
        intentar { api.actualizarSilo(silo.idSilo, actualizado.toDto()) } ?: return silo
        dao.insertMovimiento(
            MovimientoEntity(
                idSilo = silo.idSilo,
                tipo = tipo.name,
                cantidadKg = cantidadKg,
                observacion = observacion,
                fecha = ahora
            )
        )
        dao.insertMedicion(MedicionEntity(idSilo = silo.idSilo, nivelKg = nuevoNivel, fecha = ahora))
        refrescar()
        return actualizado
    }

    // UPDATE (PUT): guarda la foto del silo
    suspend fun actualizarFoto(idSilo: String, uri: String) {
        val silo = cargarSilos().firstOrNull { it.idSilo == idSilo } ?: return
        intentar { api.actualizarSilo(idSilo, silo.copy(fotoUri = uri).toDto()) } ?: return
        refrescar()
    }

    // DELETE: devuelve true si el backend confirmó la eliminación
    suspend fun eliminarSilo(idSilo: String): Boolean {
        val respuesta = intentar { api.eliminarSilo(idSilo) }
        if (respuesta?.isSuccessful == true) {
            refrescar()
            return true
        }
        return false
    }

    suspend fun cargarDatosPrueba() {
        val ahora = System.currentTimeMillis()
        val silos = DatosPrueba.generarSilos(ahora)
        dao.borrarMediciones()
        dao.borrarMovimientos()
        silos.forEach { entidad -> intentar { api.crearSilo(entidad.toDomain().toDto()) } }
        dao.insertAllMediciones(DatosPrueba.generarMediciones(silos, ahora))
        refrescar()
    }
}