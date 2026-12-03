package com.example.monitoreossilos.network

import com.example.monitoreossilos.model.Silo

data class SiloDto(
    val idSilo: String,
    val granjaNombre: String,
    val tipoAlimento: String,
    val capacidadTotalKg: Double,
    val nivelActualKg: Double,
    val consumoDiarioKg: Double,
    val fechaActualizacion: Long,
    val fotoUri: String? = null
)

fun SiloDto.toSilo() = Silo(
    idSilo = idSilo,
    granjaNombre = granjaNombre,
    tipoAlimento = tipoAlimento,
    capacidadTotalKg = capacidadTotalKg,
    nivelActualKg = nivelActualKg,
    consumoDiarioKg = consumoDiarioKg,
    fechaActualizacion = fechaActualizacion,
    fotoUri = fotoUri
)

fun Silo.toDto() = SiloDto(
    idSilo = idSilo,
    granjaNombre = granjaNombre,
    tipoAlimento = tipoAlimento,
    capacidadTotalKg = capacidadTotalKg,
    nivelActualKg = nivelActualKg,
    consumoDiarioKg = consumoDiarioKg,
    fechaActualizacion = fechaActualizacion,
    fotoUri = fotoUri
)