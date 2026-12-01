package com.duoc.mpazpro.data.remote.dto

data class AsignaturaDto(
    val id: Long,
    val nombre: String,
    val descripcion: String?,
    val nivel: String?,
    val color: String?,
    val icono: String?,
    val activa: Boolean
)

data class UnidadDto(
    val id: Long,
    val asignaturaId: Long,
    val titulo: String,
    val descripcion: String?,
    val orden: Int,
    val estado: String
)

data class ObjetivoDto(
    val id: Long,
    val unidadId: Long,
    val codigo: String?,
    val titulo: String,
    val descripcion: String?,
    val eje: String?,
    val referenciaCurricular: String?,
    val versionCurricular: String?,
    val activo: Boolean
)

data class MaterialRequestDto(
    val objetivoId: Long,
    val titulo: String,
    val contenido: String,
    val imagenUrl: String? = null,
    val audioUrl: String? = null,
    val ejemploGuiado: String? = null,
    val instrucciones: String? = null,
    val origenRecurso: String? = null,
    val orden: Int = 1
)

data class ArchivoDto(
    val nombreOriginal: String,
    val nombreArchivo: String,
    val url: String,
    val tipo: String,
    val tamano: Long
)

data class AsignacionRequestDto(
    val estudianteId: Long,
    val objetivoId: Long,
    val disponibleDesde: String? = null,
    val disponibleHasta: String? = null,
    val maxIntentos: Int = 3
)

data class InformeDto(
    val id: Long,
    val asignacionId: Long,
    val intentoId: Long?,
    val estudiante: String,
    val docente: String,
    val asignatura: String,
    val objetivo: String,
    val respuestasCorrectas: Int,
    val respuestasIncorrectas: Int,
    val rendimiento: Double,
    val fortalezas: String?,
    val contenidosPorReforzar: String?,
    val observacionDocente: String?,
    val estado: String,
    val fechaGeneracion: String?,
    val fechaValidacion: String?
)

data class ValidarInformeDto(
    val observacion: String
)