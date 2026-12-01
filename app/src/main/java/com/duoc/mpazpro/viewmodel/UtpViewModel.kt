package com.duoc.mpazpro.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.data.repository.UtpRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class UtpUiState(
    val historial: List<HistorialDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val mensaje: String? = null,

    val asignaturas: List<AsignaturaDto> = emptyList(),
    val unidades: List<UnidadDto> = emptyList(),
    val objetivos: List<ObjetivoDto> = emptyList(),

    val asignaturaSeleccionada: AsignaturaDto? = null,
    val unidadSeleccionada: UnidadDto? = null,
    val objetivoSeleccionado: ObjetivoDto? = null,

    val materiales: List<MaterialDto> = emptyList(),
    val pendientes: List<MaterialDto> = emptyList(),

    val materialSeleccionado: MaterialDto? = null,
    val materialGuardado: MaterialDto? = null,

    val imagen: ArchivoDto? = null,
    val audio: ArchivoDto? = null,

    val actividades: List<ActividadDto> = emptyList(),
    val evaluaciones: List<EvaluacionDto> = emptyList()
)

class UtpViewModel : ViewModel() {

    private val repository = UtpRepository()

    private val _uiState = MutableStateFlow(UtpUiState())
    val uiState = _uiState.asStateFlow()

    private fun ejecutar(
        accion: suspend () -> Unit
    ) {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
                mensaje = null
            )
        }

        viewModelScope.launch {
            try {
                accion()

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {

                val mensaje = when (e.code()) {
                    400 -> "Revisa los datos y requisitos del contenido."
                    401 -> "La sesion ha expirado."
                    403 -> "No tienes permisos para esta operacion."
                    404 -> "No se encontro el contenido solicitado."
                    409 -> "Existe un conflicto con el estado del contenido."
                    413 -> "El archivo supera el tamano permitido."
                    else -> "Error del servidor: ${e.code()}"
                }

                _uiState.update {
                    it.copy(errorMessage = mensaje)
                }

            } catch (e: IOException) {

                _uiState.update {
                    it.copy(
                        errorMessage =
                            "No se pudo conectar con el servidor."
                    )
                }

            } catch (e: IllegalArgumentException) {

                _uiState.update {
                    it.copy(
                        errorMessage =
                            e.message ?: "Datos incorrectos."
                    )
                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        errorMessage =
                            "No se pudo completar la operacion."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    // ASIGNATURAS

    fun cargarAsignaturas() = ejecutar {

        val asignaturas = repository.obtenerAsignaturas()

        _uiState.update {
            it.copy(asignaturas = asignaturas)
        }
    }

    fun seleccionarAsignatura(
        asignatura: AsignaturaDto
    ) = ejecutar {

        _uiState.update {
            it.copy(
                asignaturaSeleccionada = asignatura,
                unidadSeleccionada = null,
                objetivoSeleccionado = null,
                unidades = emptyList(),
                objetivos = emptyList(),
                actividades = emptyList(),
                evaluaciones = emptyList()
            )
        }

        val unidades =
            repository.obtenerUnidades(asignatura.id)

        _uiState.update {
            it.copy(unidades = unidades)
        }
    }

    fun guardarAsignatura(
        solicitud: AsignaturaRequestDto,
        id: Long? = null
    ) = ejecutar {

        val resultado = if (id == null) {
            repository.crearAsignatura(solicitud)
        } else {
            repository.editarAsignatura(id, solicitud)
        }

        _uiState.update {
            it.copy(
                asignaturas = (
                    it.asignaturas.filterNot { a ->
                        a.id == resultado.id
                    } + resultado
                ).sortedBy { a -> a.id },

                asignaturaSeleccionada =
                    if (it.asignaturaSeleccionada?.id == resultado.id) {
                        resultado
                    } else {
                        it.asignaturaSeleccionada
                    },

                mensaje = "Asignatura guardada correctamente."
            )
        }
    }

    // UNIDADES

    fun seleccionarUnidad(
        unidad: UnidadDto
    ) = ejecutar {

        _uiState.update {
            it.copy(
                unidadSeleccionada = unidad,
                objetivoSeleccionado = null,
                objetivos = emptyList(),
                actividades = emptyList(),
                evaluaciones = emptyList()
            )
        }

        val objetivos =
            repository.obtenerObjetivos(unidad.id)

        _uiState.update {
            it.copy(objetivos = objetivos)
        }
    }

    fun guardarUnidad(
        solicitud: UnidadRequestDto,
        id: Long? = null
    ) = ejecutar {

        val resultado = if (id == null) {
            repository.crearUnidad(solicitud)
        } else {
            repository.editarUnidad(id, solicitud)
        }

        actualizarUnidad(resultado)

        _uiState.update {
            it.copy(
                mensaje = "Unidad guardada correctamente."
            )
        }
    }

    fun cambiarEstadoUnidad(
        id: Long,
        estado: String
    ) = ejecutar {

        val resultado =
            repository.cambiarEstadoUnidad(id, estado)

        actualizarUnidad(resultado)

        _uiState.update {
            it.copy(
                mensaje = "Estado de unidad actualizado."
            )
        }
    }

    private fun actualizarUnidad(
        unidad: UnidadDto
    ) {
        _uiState.update {
            it.copy(
                unidades = (
                    it.unidades.filterNot { u ->
                        u.id == unidad.id
                    } + unidad
                ).sortedBy { u -> u.orden },

                unidadSeleccionada =
                    if (it.unidadSeleccionada?.id == unidad.id) {
                        unidad
                    } else {
                        it.unidadSeleccionada
                    }
            )
        }
    }

    // OBJETIVOS DE APRENDIZAJE

    fun seleccionarObjetivo(
        objetivo: ObjetivoDto
    ) {
        _uiState.update {
            it.copy(
                objetivoSeleccionado = objetivo,
                actividades = emptyList(),
                evaluaciones = emptyList()
            )
        }
    }

    fun guardarObjetivo(
        solicitud: ObjetivoRequestDto,
        id: Long? = null
    ) = ejecutar {

        val resultado = if (id == null) {
            repository.crearObjetivo(solicitud)
        } else {
            repository.editarObjetivo(id, solicitud)
        }

        _uiState.update {
            it.copy(
                objetivos = (
                    it.objetivos.filterNot { o ->
                        o.id == resultado.id
                    } + resultado
                ).sortedBy { o -> o.id },

                objetivoSeleccionado =
                    if (it.objetivoSeleccionado?.id == resultado.id) {
                        resultado
                    } else {
                        it.objetivoSeleccionado
                    },

                mensaje = "Objetivo guardado correctamente."
            )
        }
    }

    // MATERIAL EDUCATIVO

    fun prepararNuevoMaterial() {

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                materialSeleccionado = null,
                materialGuardado = null,
                imagen = null,
                audio = null,
                asignaturaSeleccionada = null,
                unidadSeleccionada = null,
                objetivoSeleccionado = null,
                unidades = emptyList(),
                objetivos = emptyList(),
                errorMessage = null,
                mensaje = null
            )
        }
    }

    fun cargarMateriales() = ejecutar {

        val materiales = repository.obtenerMateriales()

        _uiState.update {
            it.copy(materiales = materiales)
        }
    }

    fun cargarPendientes() = ejecutar {

        val pendientes =
            repository.obtenerMaterialesPendientes()

        _uiState.update {
            it.copy(pendientes = pendientes)
        }
    }

    fun seleccionarMaterial(
        material: MaterialDto
    ) {

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                materialSeleccionado = material,
                materialGuardado = null,
                imagen = null,
                audio = null,
                errorMessage = null,
                mensaje = null
            )
        }
    }

    fun cargarImagen(
        context: Context,
        uri: Uri
    ) = ejecutar {

        val tipo = context.contentResolver.getType(uri)

        require(tipo?.startsWith("image/") == true) {
            "Selecciona una imagen valida."
        }

        val archivo =
            repository.cargarArchivo(context, uri)

        _uiState.update {
            it.copy(
                imagen = archivo,
                mensaje = "Imagen cargada correctamente."
            )
        }
    }

    fun cargarAudio(
        context: Context,
        uri: Uri
    ) = ejecutar {

        val tipo = context.contentResolver.getType(uri)

        require(tipo?.startsWith("audio/") == true) {
            "Selecciona un audio valido."
        }

        val archivo =
            repository.cargarArchivo(context, uri)

        _uiState.update {
            it.copy(
                audio = archivo,
                mensaje = "Audio cargado correctamente."
            )
        }
    }

    fun quitarImagen() {
        _uiState.update {
            it.copy(imagen = null)
        }
    }

    fun quitarAudio() {
        _uiState.update {
            it.copy(audio = null)
        }
    }

    fun guardarMaterial(
        solicitud: MaterialRequestDto,
        id: Long? = null
    ) = ejecutar {

        val resultado = if (id == null) {
            repository.crearMaterial(solicitud)
        } else {
            repository.editarMaterial(id, solicitud)
        }

        actualizarMaterial(resultado)

        _uiState.update {
            it.copy(
                materialGuardado = resultado,
                mensaje = "Material guardado correctamente."
            )
        }
    }

    fun enviarRevision(id: Long) = ejecutar {

        val resultado = repository.enviarRevision(id)

        actualizarMaterial(resultado)

        _uiState.update {
            it.copy(
                mensaje = "Material enviado a revision."
            )
        }
    }

    fun cambiarEstadoMaterial(
        id: Long,
        estado: String,
        observacion: String? = null
    ) = ejecutar {

        if (estado == "RECHAZADO") {
            require(!observacion.isNullOrBlank()) {
                "Debes ingresar una observacion."
            }
        }

        val resultado =
            repository.cambiarEstadoMaterial(
                id,
                estado,
                observacion
            )

        actualizarMaterial(resultado)

        _uiState.update {
            it.copy(
                mensaje = when (estado) {
                    "AUTORIZADO" -> "Material autorizado."
                    "RECHAZADO" -> "Material rechazado."
                    "PUBLICADO" -> "Material publicado."
                    "DESHABILITADO" -> "Material deshabilitado."
                    else -> "Estado actualizado."
                }
            )
        }
    }

    private fun actualizarMaterial(
        material: MaterialDto
    ) {

        _uiState.update { state ->

            val pendientes =
                state.pendientes.filterNot {
                    it.id == material.id
                }

            state.copy(
                materiales = (
                    state.materiales.filterNot {
                        it.id == material.id
                    } + material
                ).sortedByDescending { it.id },

                pendientes =
                    if (material.estado == "EN_REVISION") {
                        pendientes + material
                    } else {
                        pendientes
                    },

                materialSeleccionado =
                    if (state.materialSeleccionado?.id == material.id) {
                        material
                    } else {
                        state.materialSeleccionado
                    },

                materialGuardado =
                    if (state.materialGuardado?.id == material.id) {
                        material
                    } else {
                        state.materialGuardado
                    }
            )
        }
    }

    // ACTIVIDADES Y DESAFIOS

    fun cargarActividades() = ejecutar {

        val objetivo =
            _uiState.value.objetivoSeleccionado
                ?: error("Selecciona un objetivo.")

        val actividades =
            repository.obtenerActividades(objetivo.id)

        _uiState.update {
            it.copy(actividades = actividades)
        }
    }

    fun guardarActividad(
        solicitud: ActividadRequestDto
    ) = ejecutar {

        val resultado =
            repository.crearActividad(solicitud)

        actualizarActividad(resultado)

        _uiState.update {
            it.copy(
                mensaje = "Actividad guardada correctamente."
            )
        }
    }

    fun cambiarEstadoActividad(
        id: Long,
        estado: String
    ) = ejecutar {

        val resultado =
            repository.cambiarEstadoActividad(id, estado)

        actualizarActividad(resultado)

        _uiState.update {
            it.copy(
                mensaje = "Estado de actividad actualizado."
            )
        }
    }

    private fun actualizarActividad(
        actividad: ActividadDto
    ) {

        _uiState.update {
            it.copy(
                actividades = (
                    it.actividades.filterNot { a ->
                        a.id == actividad.id
                    } + actividad
                ).sortedBy { a -> a.orden }
            )
        }
    }

    // EVALUACIONES

    fun cargarEvaluaciones() = ejecutar {

        val objetivo =
            _uiState.value.objetivoSeleccionado
                ?: error("Selecciona un objetivo.")

        val evaluaciones =
            repository.obtenerEvaluaciones(objetivo.id)

        _uiState.update {
            it.copy(evaluaciones = evaluaciones)
        }
    }

    fun guardarEvaluacion(
        solicitud: EvaluacionRequestDto
    ) = ejecutar {

        val resultado =
            repository.crearEvaluacion(solicitud)

        actualizarEvaluacion(resultado)

        _uiState.update {
            it.copy(
                mensaje = "Evaluacion guardada correctamente."
            )
        }
    }

    fun cambiarEstadoEvaluacion(
        id: Long,
        estado: String
    ) = ejecutar {

        val resultado =
            repository.cambiarEstadoEvaluacion(id, estado)

        actualizarEvaluacion(resultado)

        _uiState.update {
            it.copy(
                mensaje = "Estado de evaluacion actualizado."
            )
        }
    }

    private fun actualizarEvaluacion(
        evaluacion: EvaluacionDto
    ) {

        _uiState.update {
            it.copy(
                evaluaciones = (
                    it.evaluaciones.filterNot { e ->
                        e.id == evaluacion.id
                    } + evaluacion
                ).sortedBy { e -> e.id }
            )
        }
    }

    fun limpiarMensajes() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                mensaje = null
            )
        }
    }

    fun cargarHistorial() = ejecutar {

        val historial = repository.obtenerHistorial()

        _uiState.update {
            it.copy(historial = historial)
        }
    }
}