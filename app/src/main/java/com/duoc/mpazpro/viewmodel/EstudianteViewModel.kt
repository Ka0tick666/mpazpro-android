package com.duoc.mpazpro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.data.repository.EstudianteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class EstudianteUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val asignaciones: List<AsignacionDto> = emptyList(),
    val asignacionSeleccionada: AsignacionDto? = null,
    val materiales: List<MaterialDto> = emptyList(),
    val materialSeleccionado: MaterialDto? = null,
    val actividades: List<ActividadDto> = emptyList(),
    val desafios: List<ActividadDto> = emptyList(),
    val evaluaciones: List<EvaluacionDisponibleDto> = emptyList(),
    val progreso: ProgresoDto? = null,
    val resultadoActividad: ResultadoActividadDto? = null,
    val resultadoEvaluacion: ResultadoEvaluacionDto? = null,
    val intentos: List<IntentoDto> = emptyList()
) {
    val progresoGeneral: Float
        get() = if (asignaciones.isEmpty()) {
            0f
        } else {
            (asignaciones.map { it.progreso }.average() / 100.0)
                .toFloat()
                .coerceIn(0f, 1f)
        }
}

class EstudianteViewModel : ViewModel() {

    private val repository = EstudianteRepository()

    private val _uiState = MutableStateFlow(EstudianteUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarAsignaciones()
    }

    private fun ejecutar(
        accion: suspend () -> Unit
    ) {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                val mensaje = when (e) {
                    is HttpException -> when (e.code()) {
                        400 -> "Revisa los datos ingresados."
                        401 -> "Tu sesion ha expirado. Inicia sesion nuevamente."
                        403 -> "No tienes acceso a este contenido."
                        404 -> "El contenido no esta disponible."
                        409 -> "No se puede realizar esta accion."
                        else -> "Error del servidor (${e.code()})."
                    }

                    is IOException ->
                        "No se pudo conectar con el servidor."

                    else ->
                        "No fue posible completar la operacion."
                }

                _uiState.update {
                    it.copy(errorMessage = mensaje)
                }

            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    fun cargarAsignaciones() = ejecutar {

        val asignaciones = repository.obtenerAsignaciones()

        _uiState.update {
            it.copy(asignaciones = asignaciones)
        }
    }

    fun seleccionarAsignacion(asignacion: AsignacionDto) = ejecutar {

        _uiState.update {
            it.copy(
                asignacionSeleccionada = asignacion,
                materialSeleccionado = null,
                materiales = emptyList(),
                actividades = emptyList(),
                desafios = emptyList(),
                evaluaciones = emptyList(),
                progreso = null,
                resultadoActividad = null,
                resultadoEvaluacion = null,
                intentos = emptyList()
            )
        }

        actualizarContenido(asignacion.id)
    }

    fun recargarContenido() = ejecutar {

        val id = _uiState.value
            .asignacionSeleccionada?.id ?: return@ejecutar

        actualizarContenido(id)
    }

    private suspend fun actualizarContenido(id: Long) {

        val materiales = repository.obtenerMateriales(id)
        val actividades = repository.obtenerActividades(id)
        val evaluaciones = repository.obtenerEvaluaciones(id)
        val progreso = repository.obtenerProgreso(id)

        _uiState.update {
            it.copy(
                materiales = materiales.sortedBy { m -> m.orden },
                actividades = actividades
                    .filter { a -> a.tipo == "PRACTICA" }
                    .sortedBy { a -> a.orden },
                desafios = actividades
                    .filter { a -> a.tipo == "DESAFIO" }
                    .sortedBy { a -> a.orden },
                evaluaciones = evaluaciones
            )
        }

        actualizarProgresoLocal(progreso)
    }

    fun seleccionarMaterial(material: MaterialDto) {

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(materialSeleccionado = material)
        }
    }

    fun completarMaterial(materialId: Long) = ejecutar {

        val id = _uiState.value
            .asignacionSeleccionada?.id ?: return@ejecutar

        val progreso = repository.completarMaterial(
            id,
            materialId
        )

        actualizarProgresoLocal(progreso)
    }

    fun responderActividad(
        actividadId: Long,
        respuestas: List<RespuestaPreguntaDto>
    ) = ejecutar {

        val id = _uiState.value
            .asignacionSeleccionada?.id ?: return@ejecutar

        _uiState.update {
            it.copy(resultadoActividad = null)
        }

        val resultado = repository.responderActividad(
            id,
            actividadId,
            respuestas
        )

        _uiState.update {
            it.copy(resultadoActividad = resultado)
        }

        actualizarProgresoLocal(resultado.progreso)

        val evaluaciones = repository.obtenerEvaluaciones(id)

        _uiState.update {
            it.copy(evaluaciones = evaluaciones)
        }
    }

    fun responderEvaluacion(
        evaluacionId: Long,
        respuestas: List<RespuestaPreguntaDto>
    ) = ejecutar {

        val id = _uiState.value
            .asignacionSeleccionada?.id ?: return@ejecutar

        _uiState.update {
            it.copy(resultadoEvaluacion = null)
        }

        val resultado = repository.responderEvaluacion(
            id,
            evaluacionId,
            respuestas
        )

        _uiState.update {
            it.copy(resultadoEvaluacion = resultado)
        }

        actualizarProgresoLocal(resultado.progreso)

        val evaluaciones = repository.obtenerEvaluaciones(id)

        _uiState.update {
            it.copy(evaluaciones = evaluaciones)
        }
    }

    fun cargarIntentos(evaluacionId: Long) = ejecutar {

        val id = _uiState.value
            .asignacionSeleccionada?.id ?: return@ejecutar

        val intentos = repository.obtenerIntentos(
            id,
            evaluacionId
        )

        _uiState.update {
            it.copy(intentos = intentos)
        }
    }

    private fun actualizarProgresoLocal(progreso: ProgresoDto) {

        _uiState.update { estado ->

            val asignaciones = estado.asignaciones.map {
                if (it.id == progreso.asignacionId) {
                    it.copy(progreso = progreso.porcentaje)
                } else {
                    it
                }
            }

            estado.copy(
                progreso = progreso,
                asignaciones = asignaciones,
                asignacionSeleccionada =
                    estado.asignacionSeleccionada?.let {
                        if (it.id == progreso.asignacionId) {
                            it.copy(progreso = progreso.porcentaje)
                        } else {
                            it
                        }
                    }
            )
        }
    }

    fun limpiarResultados() {

        _uiState.update {
            it.copy(
                resultadoActividad = null,
                resultadoEvaluacion = null
            )
        }
    }

    fun limpiarError() {

        _uiState.update {
            it.copy(errorMessage = null)
        }
    }
}