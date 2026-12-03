package com.example.monitoreossilos.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface SiloApiService {
    @GET("api/silos")
    suspend fun obtenerSilos(): List<SiloDto>

    @POST("api/silos")
    suspend fun crearSilo(@Body silo: SiloDto): SiloDto

    @PUT("api/silos/{id}")
    suspend fun actualizarSilo(@Path("id") id: String, @Body silo: SiloDto): SiloDto

    @DELETE("api/silos/{id}")
    suspend fun eliminarSilo(@Path("id") id: String): Response<Unit>
}