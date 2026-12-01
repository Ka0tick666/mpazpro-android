package com.duoc.mpazpro.data.remote.dto

import com.duoc.mpazpro.domain.model.Rol
import com.duoc.mpazpro.domain.model.Usuario

data class LoginRequest(
    val correo: String,
    val password: String
)

data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val rol: Rol,
    val activo: Boolean
) {
    fun toDomain(): Usuario = Usuario(
        id = id,
        nombre = nombre,
        apellido = apellido,
        correo = correo,
        rol = rol,
        activo = activo
    )
}

data class LoginResponse(
    val token: String,
    val tipo: String,
    val usuario: UsuarioDto
)