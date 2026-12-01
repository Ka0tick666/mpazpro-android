package com.duoc.mpazpro.data.remote.api

import com.duoc.mpazpro.data.remote.dto.LoginRequest
import com.duoc.mpazpro.data.remote.dto.LoginResponse
import com.duoc.mpazpro.data.remote.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @GET("api/auth/me")
    suspend fun obtenerPerfil(): UsuarioDto
}