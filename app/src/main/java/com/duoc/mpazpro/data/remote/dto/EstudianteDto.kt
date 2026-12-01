package com.duoc.mpazpro.data.remote.dto

data class AsignacionDto(
    val id: Long,
    val docenteId: Long,
    val docente: String,
    val estudianteId: Long,
    val estudiante: String,
    val objetivoId: Long,
    val objetivo: String,
    val asignaturaId: Long,
    val asignatura: String,
    val unidadId: Long,
    val unidad: String,
    val fechaAsignacion: String,
    val disponibleDesde: String?,
    val disponibleHasta: String?,
    val maxIntentos: Int,
    val progreso: Double,
    val activa: Boolean
)

data class MaterialDto(
    val id: Long,
    val objetivoId: Long,
    val autorId: Long,
    val autor: String,
    val titulo: String,
    val contenido: String,
    val imagenUrl: String?,
    val audioUrl: String?,
    val ejemploGuiado: String?,
    val instrucciones: String?,
    val origenRecurso: String?,
    val orden: Int,
    val estado: String,
    val observacionRevision: String?,
    val fechaCreacion: String?,
    val fechaRevision: String?,
    val fechaPublicacion: String?
)

data class ProgresoDto(
    val asignacionId: Long,
    val materialesRevisados: Int,
    val totalMateriales: Int,
    val actividadesCompletadas: Int,
    val totalActividades: Int,
    val desafiosCompletados: Int,
    val totalDesafios: Int,
    val evaluacionCompletada: Boolean,
    val totalEvaluaciones: Int,
    val porcentaje: Double,
    val ultimaActualizacion: String?
)

data class AlternativaDto(
    val id: Long,
    val texto: String,
    val imagenUrl: String?,
    val correcta: Boolean?,
    val orden: Int
)

data class PreguntaDto(
    val id: Long,
    val enunciado: String,
    val imagenUrl: String?,
    val audioUrl: String?,
    val explicacion: String?,
    val puntaje: Int,
    val orden: Int,
    val alternativas: List<AlternativaDto>
)

data class ActividadDto(
    val id: Long,
    val objetivoId: Long,
    val titulo: String,
    val instrucciones: String?,
    val tipo: String,
    val dificultad: Int,
    val orden: Int,
    val estado: String,
    val preguntas: List<PreguntaDto>
)

data class EvaluacionDto(
    val id: Long,
    val objetivoId: Long,
    val titulo: String,
    val instrucciones: String?,
    val maxIntentos: Int,
    val estado: String,
    val preguntas: List<PreguntaDto>
)

data class EvaluacionDisponibleDto(
    val evaluacion: EvaluacionDto,
    val desbloqueada: Boolean,
    val intentosUtilizados: Int,
    val intentosPermitidos: Int,
    val intentosRestantes: Int,
    val completada: Boolean
)

data class RespuestaPreguntaDto(
    val preguntaId: Long,
    val alternativaId: Long
)

data class EntregaActividadDto(
    val respuestas: List<RespuestaPreguntaDto>
)

data class CorreccionPreguntaDto(
    val preguntaId: Long,
    val alternativaSeleccionadaId: Long,
    val alternativaCorrectaId: Long,
    val correcta: Boolean,
    val explicacion: String?,
    val puntaje: Int
)

data class ResultadoActividadDto(
    val actividadId: Long,
    val respuestasCorrectas: Int,
    val respuestasIncorrectas: Int,
    val puntajeObtenido: Int,
    val puntajeTotal: Int,
    val completada: Boolean,
    val correcciones: List<CorreccionPreguntaDto>,
    val progreso: ProgresoDto
)

data class ResultadoEvaluacionDto(
    val intentoId: Long,
    val evaluacionId: Long,
    val numeroIntento: Int,
    val intentosRestantes: Int,
    val respuestasCorrectas: Int,
    val respuestasIncorrectas: Int,
    val puntajeObtenido: Int,
    val puntajeTotal: Int,
    val rendimiento: Double,
    val correcciones: List<CorreccionPreguntaDto>,
    val progreso: ProgresoDto
)

data class IntentoDto(
    val id: Long,
    val evaluacionId: Long,
    val numeroIntento: Int,
    val puntajeObtenido: Int,
    val puntajeTotal: Int,
    val finalizado: Boolean,
    val fechaFinalizacion: String?
)