package com.duoc.mpazpro.data.remote.api

import com.duoc.mpazpro.data.remote.dto.*
import retrofit2.http.*


interface UtpApi {

    @PATCH("api/utp/unidades/{id}/aprobar")
    suspend fun aprobarUnidad(
        @Path("id") id: Long
    ): UnidadDto

    // ASIGNATURAS

    @GET("api/utp/asignaturas")
    suspend fun obtenerAsignaturas(): List<AsignaturaDto>

    @POST("api/utp/asignaturas")
    suspend fun crearAsignatura(
        @Body solicitud: AsignaturaRequestDto
    ): AsignaturaDto

    @PUT("api/utp/asignaturas/{id}")
    suspend fun editarAsignatura(
        @Path("id") id: Long,
        @Body solicitud: AsignaturaRequestDto
    ): AsignaturaDto

    // UNIDADES

    @GET("api/utp/asignaturas/{id}/unidades")
    suspend fun obtenerUnidades(
        @Path("id") asignaturaId: Long
    ): List<UnidadDto>

    @POST("api/utp/unidades")
    suspend fun crearUnidad(
        @Body solicitud: UnidadRequestDto
    ): UnidadDto

    @PUT("api/utp/unidades/{id}")
    suspend fun editarUnidad(
        @Path("id") id: Long,
        @Body solicitud: UnidadRequestDto
    ): UnidadDto

    @PATCH("api/utp/unidades/{id}/estado")
    suspend fun cambiarEstadoUnidad(
        @Path("id") id: Long,
        @Query("estado") estado: String
    ): UnidadDto

    // OBJETIVOS DE APRENDIZAJE

    @GET("api/utp/unidades/{id}/objetivos")
    suspend fun obtenerObjetivos(
        @Path("id") unidadId: Long
    ): List<ObjetivoDto>

    @POST("api/utp/objetivos")
    suspend fun crearObjetivo(
        @Body solicitud: ObjetivoRequestDto
    ): ObjetivoDto

    @PUT("api/utp/objetivos/{id}")
    suspend fun editarObjetivo(
        @Path("id") id: Long,
        @Body solicitud: ObjetivoRequestDto
    ): ObjetivoDto

    // MATERIAL EDUCATIVO

    @GET("api/utp/materiales")
    suspend fun obtenerMateriales(): List<MaterialDto>

    @GET("api/utp/materiales/pendientes")
    suspend fun obtenerMaterialesPendientes():
        List<MaterialDto>

    @POST("api/utp/materiales")
    suspend fun crearMaterial(
        @Body solicitud: MaterialRequestDto
    ): MaterialDto

    @PUT("api/utp/materiales/{id}")
    suspend fun editarMaterial(
        @Path("id") id: Long,
        @Body solicitud: MaterialRequestDto
    ): MaterialDto

    @POST("api/utp/materiales/{id}/enviar-revision")
    suspend fun enviarRevision(
        @Path("id") id: Long
    ): MaterialDto

    @PATCH("api/utp/materiales/{id}/estado")
    suspend fun cambiarEstadoMaterial(
        @Path("id") id: Long,
        @Body solicitud: RevisionMaterialRequestDto
    ): MaterialDto

    // ACTIVIDADES Y DESAFIOS

    @GET("api/utp/objetivos/{id}/actividades")
    suspend fun obtenerActividades(
        @Path("id") objetivoId: Long
    ): List<ActividadDto>

    @POST("api/utp/actividades")
    suspend fun crearActividad(
        @Body solicitud: ActividadRequestDto
    ): ActividadDto

    @PATCH("api/utp/actividades/{id}/estado")
    suspend fun cambiarEstadoActividad(
        @Path("id") id: Long,
        @Query("estado") estado: String
    ): ActividadDto

    // EVALUACIONES

    @GET("api/utp/objetivos/{id}/evaluaciones")
    suspend fun obtenerEvaluaciones(
        @Path("id") objetivoId: Long
    ): List<EvaluacionDto>

    @POST("api/utp/evaluaciones")
    suspend fun crearEvaluacion(
        @Body solicitud: EvaluacionRequestDto
    ): EvaluacionDto

    @PATCH("api/utp/evaluaciones/{id}/estado")
    suspend fun cambiarEstadoEvaluacion(
        @Path("id") id: Long,
        @Query("estado") estado: String
    ): EvaluacionDto

    @GET("api/utp/historial")
    suspend fun obtenerHistorial(): List<HistorialDto>

    @GET("api/utp/historial/material/{id}")
    suspend fun obtenerHistorialMaterial(
        @Path("id") materialId: Long
    ): List<HistorialDto>
}