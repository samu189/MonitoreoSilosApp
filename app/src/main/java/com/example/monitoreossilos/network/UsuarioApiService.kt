package com.example.monitoreossilos.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UsuarioApiService {

    @GET("api/usuarios")
    suspend fun listarUsuarios(): Response<List<UsuarioDto>>

    @GET("api/usuarios/{id}")
    suspend fun obtenerPorId(@Path("id") id: Long): Response<UsuarioDto>

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequestDto): Response<UsuarioDto>

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body request: RegistroRequestDto): Response<UsuarioDto>

    @PUT("api/usuarios/recuperar")
    suspend fun recuperarPassword(
        @Body request: RecuperarPasswordRequestDto
    ): Response<MensajeResponseDto>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(
        @Path("id") id: Long,
        @Body request: ActualizarPerfilRequestDto
    ): Response<UsuarioDto>

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long): Response<Unit>
}