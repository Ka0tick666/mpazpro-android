package com.duoc.mpazpro.data.remote.api

import com.duoc.mpazpro.data.remote.dto.*
import okhttp3.ResponseBody
import retrofit2.http.*

interface EstudianteApi {

    @GET("api/estudiante/asignaciones")
    suspend fun obtenerAsignaciones(): List<AsignacionDto>

    @GET("api/estudiante/asignaciones/{id}/materiales")
    suspend fun obtenerMateriales(
        @Path("id") asignacionId: Long
    ): List<MaterialDto>

    @POST("api/estudiante/asignaciones/{id}/materiales/{materialId}/completar")
    suspend fun completarMaterial(
        @Path("id") asignacionId: Long,
        @Path("materialId") materialId: Long
    ): ProgresoDto

    @GET("api/estudiante/asignaciones/{id}/actividades")
    suspend fun obtenerActividades(
        @Path("id") asignacionId: Long
    ): List<ActividadDto>

    @POST("api/estudiante/asignaciones/{id}/actividades/{actividadId}/responder")
    suspend fun responderActividad(
        @Path("id") asignacionId: Long,
        @Path("actividadId") actividadId: Long,
        @Body entrega: EntregaActividadDto
    ): ResultadoActividadDto

    @GET("api/estudiante/asignaciones/{id}/progreso")
    suspend fun obtenerProgreso(
        @Path("id") asignacionId: Long
    ): ProgresoDto

    @GET("api/estudiante/asignaciones/{id}/evaluaciones")
    suspend fun obtenerEvaluaciones(
        @Path("id") asignacionId: Long
    ): List<EvaluacionDisponibleDto>

    @POST("api/estudiante/asignaciones/{id}/evaluaciones/{evaluacionId}/responder")
    suspend fun responderEvaluacion(
        @Path("id") asignacionId: Long,
        @Path("evaluacionId") evaluacionId: Long,
        @Body entrega: EntregaActividadDto
    ): ResultadoEvaluacionDto

    @GET("api/estudiante/asignaciones/{id}/evaluaciones/{evaluacionId}/intentos")
    suspend fun obtenerIntentos(
        @Path("id") asignacionId: Long,
        @Path("evaluacionId") evaluacionId: Long
    ): List<IntentoDto>

    @Streaming
    @GET("api/archivos/{nombreArchivo}")
    suspend fun descargarArchivo(
        @Path("nombreArchivo") nombreArchivo: String
    ): ResponseBody
}