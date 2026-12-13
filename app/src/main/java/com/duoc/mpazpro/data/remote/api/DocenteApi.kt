package com.duoc.mpazpro.data.remote.api

import com.duoc.mpazpro.data.remote.dto.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface DocenteApi {

@POST("api/docente/unidades/completa")
    suspend fun crearUnidadCompleta(
        @Body solicitud: UnidadCompletaRequestDto
    ): UnidadDto

    @POST("api/docente/unidades")
    suspend fun crearUnidad(
        @Body solicitud: UnidadRequestDto
    ): UnidadDto

    @GET("api/docente/asignaturas")
    suspend fun obtenerAsignaturas():
        List<AsignaturaDto>

    @GET("api/docente/asignaturas/{id}/unidades")
    suspend fun obtenerUnidades(
        @Path("id") asignaturaId: Long
    ): List<UnidadDto>

    @GET("api/docente/unidades/{id}/objetivos")
    suspend fun obtenerObjetivos(
        @Path("id") unidadId: Long
    ): List<ObjetivoDto>

    @GET("api/docente/objetivos/{id}/materiales")
    suspend fun obtenerMaterialesObjetivo(
        @Path("id") objetivoId: Long
    ): List<MaterialDto>

    @GET("api/docente/materiales")
    suspend fun obtenerMisMateriales():
        List<MaterialDto>

    @POST("api/docente/materiales")
    suspend fun crearMaterial(
        @Body material: MaterialRequestDto
    ): MaterialDto

    @PUT("api/docente/materiales/{id}")
    suspend fun editarMaterial(
        @Path("id") materialId: Long,
        @Body material: MaterialRequestDto
    ): MaterialDto

    @POST("api/docente/materiales/{id}/enviar-revision")
    suspend fun enviarRevision(
        @Path("id") materialId: Long
    ): MaterialDto

    @Multipart
    @POST("api/archivos")
    suspend fun cargarArchivo(
        @Part archivo: MultipartBody.Part
    ): ArchivoDto

    @GET("api/docente/estudiantes")
    suspend fun obtenerEstudiantes():
        List<UsuarioDto>

    @GET("api/docente/asignaciones")
    suspend fun obtenerAsignaciones():
        List<AsignacionDto>

    @POST("api/docente/asignaciones")
    suspend fun crearAsignacion(
        @Body asignacion: AsignacionRequestDto
    ): AsignacionDto

    @DELETE("api/docente/asignaciones/{id}")
    suspend fun eliminarAsignacion(
        @Path("id") asignacionId: Long
    ): Response<Unit>

    @GET("api/docente/asignaciones/{id}/progreso")
    suspend fun obtenerProgreso(
        @Path("id") asignacionId: Long
    ): ProgresoDto

    @GET("api/docente/asignaciones/{id}/intentos")
    suspend fun obtenerIntentos(
        @Path("id") asignacionId: Long
    ): List<IntentoDto>

    @GET("api/docente/asignaciones/{id}/informes")
    suspend fun obtenerInformes(
        @Path("id") asignacionId: Long
    ): List<InformeDto>

    @POST("api/docente/intentos/{id}/informe")
    suspend fun generarInforme(
        @Path("id") intentoId: Long
    ): InformeDto

    @GET("api/docente/informes/{id}")
    suspend fun obtenerInforme(
        @Path("id") informeId: Long
    ): InformeDto

    @PATCH("api/docente/informes/{id}/validar")
    suspend fun validarInforme(
        @Path("id") informeId: Long,
        @Body solicitud: ValidarInformeDto
    ): InformeDto
}