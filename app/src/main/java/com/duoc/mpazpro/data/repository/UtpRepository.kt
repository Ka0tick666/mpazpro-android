package com.duoc.mpazpro.data.repository

import android.content.Context
import android.net.Uri
import com.duoc.mpazpro.data.remote.api.RetrofitClient
import com.duoc.mpazpro.data.remote.api.UtpApi
import com.duoc.mpazpro.data.remote.dto.*

class UtpRepository(
    private val api: UtpApi =
        RetrofitClient.retrofit.create(
            UtpApi::class.java
        )
) {

    private val archivosRepository = DocenteRepository()

    // ASIGNATURAS

    suspend fun obtenerAsignaturas() =
        api.obtenerAsignaturas()

    suspend fun crearAsignatura(
        solicitud: AsignaturaRequestDto
    ) = api.crearAsignatura(solicitud)

    suspend fun editarAsignatura(
        id: Long,
        solicitud: AsignaturaRequestDto
    ) = api.editarAsignatura(id, solicitud)

    // UNIDADES

    suspend fun obtenerUnidades(asignaturaId: Long) =
        api.obtenerUnidades(asignaturaId)

    suspend fun crearUnidad(
        solicitud: UnidadRequestDto
    ) = api.crearUnidad(solicitud)

    suspend fun editarUnidad(
        id: Long,
        solicitud: UnidadRequestDto
    ) = api.editarUnidad(id, solicitud)

    suspend fun aprobarUnidad(id: Long) =
        api.aprobarUnidad(id)

    suspend fun cambiarEstadoUnidad(
        id: Long,
        estado: String
    ) = api.cambiarEstadoUnidad(id, estado)

    // OBJETIVOS

    suspend fun obtenerObjetivos(unidadId: Long) =
        api.obtenerObjetivos(unidadId)

    suspend fun crearObjetivo(
        solicitud: ObjetivoRequestDto
    ) = api.crearObjetivo(solicitud)

    suspend fun editarObjetivo(
        id: Long,
        solicitud: ObjetivoRequestDto
    ) = api.editarObjetivo(id, solicitud)

    // MATERIALES

    suspend fun obtenerMateriales() =
        api.obtenerMateriales()

    suspend fun obtenerMaterialesPendientes() =
        api.obtenerMaterialesPendientes()

    suspend fun crearMaterial(
        solicitud: MaterialRequestDto
    ) = api.crearMaterial(solicitud)

    suspend fun editarMaterial(
        id: Long,
        solicitud: MaterialRequestDto
    ) = api.editarMaterial(id, solicitud)

    suspend fun enviarRevision(id: Long) =
        api.enviarRevision(id)

    suspend fun cambiarEstadoMaterial(
        id: Long,
        estado: String,
        observacion: String? = null
    ) = api.cambiarEstadoMaterial(
        id,
        RevisionMaterialRequestDto(
            estado = estado,
            observacion = observacion
        )
    )

    suspend fun cargarArchivo(
        context: Context,
        uri: Uri
    ) = archivosRepository.cargarArchivo(
        context,
        uri
    )

    // ACTIVIDADES Y DESAFIOS

    suspend fun obtenerActividades(objetivoId: Long) =
        api.obtenerActividades(objetivoId)

    suspend fun crearActividad(
        solicitud: ActividadRequestDto
    ) = api.crearActividad(solicitud)

    suspend fun cambiarEstadoActividad(
        id: Long,
        estado: String
    ) = api.cambiarEstadoActividad(id, estado)

    // EVALUACIONES

    suspend fun obtenerEvaluaciones(objetivoId: Long) =
        api.obtenerEvaluaciones(objetivoId)

    suspend fun crearEvaluacion(
        solicitud: EvaluacionRequestDto
    ) = api.crearEvaluacion(solicitud)

    suspend fun cambiarEstadoEvaluacion(
        id: Long,
        estado: String
    ) = api.cambiarEstadoEvaluacion(id, estado)

    suspend fun obtenerHistorial() =
        api.obtenerHistorial()

    suspend fun obtenerHistorialMaterial(
        materialId: Long
    ) = api.obtenerHistorialMaterial(materialId)
}