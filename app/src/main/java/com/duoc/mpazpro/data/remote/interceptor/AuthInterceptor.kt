package com.duoc.mpazpro.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Response

object SessionManager {

    @Volatile
    private var token: String? = null

    fun guardarToken(nuevoToken: String) {
        token = nuevoToken
    }

    fun obtenerToken(): String? = token

    fun limpiarSesion() {
        token = null
    }
}

class AuthInterceptor : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val request = chain.request()
        val token = SessionManager.obtenerToken()

        val nuevaRequest =
            if (
                !token.isNullOrBlank() &&
                request.url.encodedPath != "/api/auth/login"
            ) {
                request.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                request
            }

        return chain.proceed(nuevaRequest)
    }
}