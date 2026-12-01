package com.duoc.mpazpro.data.repository

import com.duoc.mpazpro.data.remote.api.EstudianteApi
import com.duoc.mpazpro.data.remote.api.RetrofitClient
import com.duoc.mpazpro.data.remote.dto.*

class EstudianteRepository(
    private val api: EstudianteApi =
        RetrofitClient.retrofit.create(EstudianteApi::class.java)
) {

    suspend fun obtenerAsignaciones() =
        api.obtenerAsignaciones()

    suspend fun obtenerMateriales(asignacionId: Long) =
        api.obtenerMateriales(asignacionId)

    suspend fun completarMaterial(
        asignacionId: Long,
        materialId: Long
    ) = api.completarMaterial(
        asignacionId,
        materialId
    )

    suspend fun obtenerActividades(asignacionId: Long) =
        api.obtenerActividades(asignacionId)

    suspend fun responderActividad(
        asignacionId: Long,
        actividadId: Long,
        respuestas: List<RespuestaPreguntaDto>
    ) = api.responderActividad(
        asignacionId,
        actividadId,
        EntregaActividadDto(respuestas)
    )

    suspend fun obtenerProgreso(asignacionId: Long) =
        api.obtenerProgreso(asignacionId)

    suspend fun obtenerEvaluaciones(asignacionId: Long) =
        api.obtenerEvaluaciones(asignacionId)

    suspend fun responderEvaluacion(
        asignacionId: Long,
        evaluacionId: Long,
        respuestas: List<RespuestaPreguntaDto>
    ) = api.responderEvaluacion(
        asignacionId,
        evaluacionId,
        EntregaActividadDto(respuestas)
    )

    suspend fun obtenerIntentos(
        asignacionId: Long,
        evaluacionId: Long
    ) = api.obtenerIntentos(
        asignacionId,
        evaluacionId
    )

    suspend fun descargarArchivo(nombreArchivo: String) =
        api.descargarArchivo(nombreArchivo)
}