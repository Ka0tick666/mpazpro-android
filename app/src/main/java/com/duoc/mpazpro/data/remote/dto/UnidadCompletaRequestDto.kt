package com.duoc.mpazpro.data.remote.dto

data class UnidadCompletaRequestDto(
    val asignaturaId: Long,
    val titulo: String,
    val descripcion: String,
    val orden: Int,
    val codigoObjetivo: String,
    val tituloObjetivo: String,
    val descripcionObjetivo: String,
    val tituloMaterial: String,
    val contenido: String,
    val imagenUrl: String?,
    val audioUrl: String?,
    val ejemploGuiado: String,
    val instrucciones: String,
    val origenRecurso: String,
    val estudianteId: Long,
    val maxIntentos: Int
)