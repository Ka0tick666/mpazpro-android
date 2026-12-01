package com.duoc.mpazpro.data.repository

import com.duoc.mpazpro.data.remote.api.AuthApi
import com.duoc.mpazpro.data.remote.api.RetrofitClient
import com.duoc.mpazpro.data.remote.dto.LoginRequest
import com.duoc.mpazpro.data.remote.interceptor.SessionManager
import com.duoc.mpazpro.domain.model.Usuario

class AuthRepository(
    private val api: AuthApi = RetrofitClient.authApi
) {

    suspend fun login(
        correo: String,
        password: String
    ): Usuario {

        SessionManager.limpiarSesion()

        val response = api.login(
            LoginRequest(
                correo = correo.trim(),
                password = password
            )
        )

        val usuario = response.usuario.toDomain()

        check(usuario.activo) {
            "La cuenta se encuentra desactivada."
        }

        check(response.token.isNotBlank()) {
            "El servidor no entrego un token valido."
        }

        SessionManager.guardarToken(response.token)

        return usuario
    }

    suspend fun obtenerPerfil(): Usuario {
        return api.obtenerPerfil().toDomain()
    }

    fun logout() {
        SessionManager.limpiarSesion()
    }
}