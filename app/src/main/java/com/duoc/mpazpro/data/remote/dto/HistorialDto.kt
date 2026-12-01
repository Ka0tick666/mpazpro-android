package com.duoc.mpazpro.data.remote.dto

data class HistorialDto(
    val id: Long,
    val materialId: Long,
    val material: String,
    val usuarioId: Long,
    val usuario: String,
    val rol: String,
    val estadoAnterior: String?,
    val estadoNuevo: String,
    val observacion: String?,
    val fecha: String?
)