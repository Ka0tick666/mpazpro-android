package com.duoc.mpazpro.data.remote.dto

data class AsignaturaRequestDto(
    val nombre: String,
    val descripcion: String?,
    val color: String?,
    val icono: String?,
    val activa: Boolean = true
)

data class UnidadRequestDto(
    val asignaturaId: Long,
    val titulo: String,
    val descripcion: String?,
    val orden: Int = 1
)

data class ObjetivoRequestDto(
    val unidadId: Long,
    val codigo: String,
    val titulo: String,
    val descripcion: String?,
    val eje: String?,
    val referenciaCurricular: String?,
    val versionCurricular: String?,
    val activo: Boolean = true
)

data class RevisionMaterialRequestDto(
    val estado: String,
    val observacion: String? = null
)

data class AlternativaRequestDto(
    val texto: String,
    val imagenUrl: String? = null,
    val correcta: Boolean
)

data class PreguntaRequestDto(
    val enunciado: String,
    val imagenUrl: String? = null,
    val audioUrl: String? = null,
    val explicacion: String? = null,
    val puntaje: Int = 1,
    val alternativas: List<AlternativaRequestDto>
)

data class ActividadRequestDto(
    val objetivoId: Long,
    val titulo: String,
    val instrucciones: String?,
    val tipo: String,
    val dificultad: Int = 1,
    val orden: Int = 1,
    val preguntas: List<PreguntaRequestDto>
)

data class EvaluacionRequestDto(
    val objetivoId: Long,
    val titulo: String,
    val instrucciones: String?,
    val maxIntentos: Int = 3,
    val preguntas: List<PreguntaRequestDto>
)