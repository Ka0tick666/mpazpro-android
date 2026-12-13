package com.duoc.mpazpro.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.data.repository.DocenteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.HttpException
import com.duoc.mpazpro.util.mensajeErrorHttp
import java.io.IOException

data class DocenteUiState(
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
    val materialGuardado: MaterialDto? = null,

    val imagen: ArchivoDto? = null,
    val audio: ArchivoDto? = null,

    val estudiantes: List<UsuarioDto> = emptyList(),
    val asignaciones: List<AsignacionDto> = emptyList(),
    val asignacionSeleccionada: AsignacionDto? = null,

    val progreso: ProgresoDto? = null,
    val intentos: List<IntentoDto> = emptyList(),
    val informes: List<InformeDto> = emptyList(),
    val informeSeleccionado: InformeDto? = null
)

class DocenteViewModel : ViewModel() {

    private val repository = DocenteRepository()

    private val _uiState =
        MutableStateFlow(DocenteUiState())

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

            } catch (e: Exception) {

                val mensaje = when (e) {
                    is HttpException -> mensajeErrorHttp(e)

                    is IOException ->
                        "No se pudo conectar con el servidor."

                    is IllegalArgumentException ->
                        e.message ?: "Datos no validos."

                    else ->
                        "No se pudo completar la operacion."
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

    fun crearUnidad(
        solicitud: UnidadRequestDto
    ) = ejecutar {
        val unidad = repository.crearUnidad(solicitud)

        _uiState.update {
            it.copy(
                mensaje = "Unidad guardada: ${unidad.titulo}. Pendiente de revision UTP."
            )
        }
    }

    fun prepararUnidadCompleta() = ejecutar {
        val asignaturas = repository.obtenerAsignaturas()
        val estudiantes = repository.obtenerEstudiantes()

        _uiState.update {
            it.copy(
                asignaturas = asignaturas,
                estudiantes = estudiantes,
                imagen = null,
                audio = null
            )
        }
    }

    fun crearUnidadCompleta(
        solicitud: UnidadCompletaRequestDto
    ) = ejecutar {
        val unidad = repository.crearUnidadCompleta(solicitud)

        _uiState.update {
            it.copy(
                mensaje = "Unidad ${unidad.titulo} asignada y enviada a revision UTP."
            )
        }
    }

    fun cargarAsignaturas() = ejecutar {

        val asignaturas =
            repository.obtenerAsignaturas()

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
                objetivos = emptyList()
            )
        }

        val unidades =
            repository.obtenerUnidades(asignatura.id)

        _uiState.update {
            it.copy(unidades = unidades)
        }
    }

    fun seleccionarUnidad(
        unidad: UnidadDto
    ) = ejecutar {

        _uiState.update {
            it.copy(
                unidadSeleccionada = unidad,
                objetivoSeleccionado = null,
                objetivos = emptyList()
            )
        }

        val objetivos =
            repository.obtenerObjetivos(unidad.id)

        _uiState.update {
            it.copy(objetivos = objetivos)
        }
    }

    fun seleccionarObjetivo(
        objetivo: ObjetivoDto
    ) {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(objetivoSeleccionado = objetivo)
        }
    }

    fun cargarMisMateriales() = ejecutar {

        val materiales =
            repository.obtenerMisMateriales()

        _uiState.update {
            it.copy(materiales = materiales)
        }
    }

    fun cargarImagen(
        context: Context,
        uri: Uri
    ) = ejecutar {

        require(
            context.contentResolver.getType(uri)
                ?.startsWith("image/") == true
        ) {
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

        require(
            context.contentResolver.getType(uri)
                ?.startsWith("audio/") == true
        ) {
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
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(imagen = null)
        }
    }

    fun quitarAudio() {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(audio = null)
        }
    }

    fun guardarMaterial(
        solicitud: MaterialRequestDto
    ) = ejecutar {

        require(solicitud.titulo.isNotBlank())
        require(solicitud.contenido.isNotBlank())
        require(solicitud.objetivoId > 0)

        val material =
            repository.crearMaterial(solicitud)

        _uiState.update { state ->
            state.copy(
                materialGuardado = material,
                materiales = state.materiales
                    .filterNot { it.id == material.id } + material,
                mensaje = "Material guardado como borrador."
            )
        }
    }

    fun editarMaterial(
        materialId: Long,
        solicitud: MaterialRequestDto
    ) = ejecutar {

        val material = repository.editarMaterial(
            materialId,
            solicitud
        )

        _uiState.update { state ->
            state.copy(
                materialGuardado = material,
                materiales = state.materiales
                    .filterNot { it.id == material.id } + material,
                mensaje = "Material actualizado."
            )
        }
    }

    fun enviarRevision(
        materialId: Long
    ) = ejecutar {

        val material =
            repository.enviarRevision(materialId)

        _uiState.update { state ->
            state.copy(
                materialGuardado = material,
                materiales = state.materiales
                    .filterNot { it.id == material.id } + material,
                mensaje = "Material enviado a revision UTP."
            )
        }
    }

    fun prepararNuevoMaterial() {

        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                materialGuardado = null,
                imagen = null,
                audio = null,
                asignaturaSeleccionada = null,
                unidadSeleccionada = null,
                objetivoSeleccionado = null,
                unidades = emptyList(),
                objetivos = emptyList(),
                mensaje = null,
                errorMessage = null
            )
        }
    }

    fun cargarEstudiantes() = ejecutar {

        val estudiantes =
            repository.obtenerEstudiantes()

        _uiState.update {
            it.copy(estudiantes = estudiantes)
        }
    }

    fun cargarAsignaciones() = ejecutar {

        val asignaciones =
            repository.obtenerAsignaciones()

        _uiState.update {
            it.copy(asignaciones = asignaciones)
        }
    }

    fun crearAsignacion(
        solicitud: AsignacionRequestDto
    ) = ejecutar {

        val asignacion =
            repository.crearAsignacion(solicitud)

        _uiState.update { state ->
            state.copy(
                asignaciones = state.asignaciones + asignacion,
                mensaje = "Objetivo asignado correctamente."
            )
        }
    }

    fun eliminarAsignacion(
        asignacionId: Long
    ) = ejecutar {

        repository.eliminarAsignacion(asignacionId)

        _uiState.update { state ->
            state.copy(
                asignaciones = state.asignaciones.filterNot {
                    it.id == asignacionId
                },
                mensaje = "Asignacion desactivada."
            )
        }
    }

    fun seleccionarAsignacion(
        asignacion: AsignacionDto
    ) = ejecutar {

        _uiState.update {
            it.copy(
                asignacionSeleccionada = asignacion,
                progreso = null,
                intentos = emptyList(),
                informes = emptyList(),
                informeSeleccionado = null
            )
        }

        val progreso =
            repository.obtenerProgreso(asignacion.id)

        val intentos =
            repository.obtenerIntentos(asignacion.id)

        val informes =
            repository.obtenerInformes(asignacion.id)

        _uiState.update {
            it.copy(
                progreso = progreso,
                intentos = intentos,
                informes = informes
            )
        }
    }

    fun generarInforme(
        intentoId: Long
    ) = ejecutar {

        val informe =
            repository.generarInforme(intentoId)

        _uiState.update { state ->
            state.copy(
                informeSeleccionado = informe,
                informes = state.informes
                    .filterNot { it.id == informe.id } + informe,
                mensaje = "Informe generado."
            )
        }
    }

    fun seleccionarInforme(
        informeId: Long
    ) = ejecutar {

        val informe =
            repository.obtenerInforme(informeId)

        _uiState.update {
            it.copy(informeSeleccionado = informe)
        }
    }

    fun validarInforme(
        informeId: Long,
        observacion: String
    ) = ejecutar {

        require(observacion.isNotBlank()) {
            "Ingresa una observacion."
        }

        val informe = repository.validarInforme(
            informeId,
            observacion
        )

        _uiState.update { state ->
            state.copy(
                informeSeleccionado = informe,
                informes = state.informes
                    .filterNot { it.id == informe.id } + informe,
                mensaje = "Informe validado correctamente."
            )
        }
    }

    fun prepararAsignacion() = ejecutar {

        _uiState.update {
            it.copy(
                asignaturaSeleccionada = null,
                unidadSeleccionada = null,
                objetivoSeleccionado = null,
                unidades = emptyList(),
                objetivos = emptyList()
            )
        }

        val estudiantes = repository.obtenerEstudiantes()
        val asignaturas = repository.obtenerAsignaturas()
        val asignaciones = repository.obtenerAsignaciones()

        _uiState.update {
            it.copy(
                estudiantes = estudiantes,
                asignaturas = asignaturas,
                asignaciones = asignaciones
            )
        }
    }

    fun cargarPanelEstudiantes() = ejecutar {

        val estudiantes = repository.obtenerEstudiantes()
        val asignaciones = repository.obtenerAsignaciones()

        _uiState.update {
            it.copy(
                estudiantes = estudiantes,
                asignaciones = asignaciones
            )
        }
    }

    fun limpiarMensajes() {

        _uiState.update {
            it.copy(
                mensaje = null,
                errorMessage = null
            )
        }
    }
}