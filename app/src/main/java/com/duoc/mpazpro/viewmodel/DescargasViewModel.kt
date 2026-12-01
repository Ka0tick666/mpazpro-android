package com.duoc.mpazpro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.mpazpro.data.local.entity.MaterialDescargadoEntity
import com.duoc.mpazpro.data.remote.dto.AsignacionDto
import com.duoc.mpazpro.data.remote.dto.MaterialDto
import com.duoc.mpazpro.data.repository.DescargasRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DescargasUiState(
    val descargas: List<MaterialDescargadoEntity> = emptyList(),
    val descargando: Boolean = false,
    val materialDescargandoId: Long? = null,
    val mensaje: String? = null,
    val error: String? = null
)

class DescargasViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        DescargasRepository(application)

    private val _uiState =
        MutableStateFlow(DescargasUiState())

    val uiState = _uiState.asStateFlow()

    private var usuarioId: Long? = null

    private var observacion: Job? = null

    fun iniciar(usuarioId: Long) {

        if (this.usuarioId == usuarioId) return

        observacion?.cancel()

        this.usuarioId = usuarioId

        _uiState.value = DescargasUiState()

        observacion = viewModelScope.launch {

            repository.observarDescargas(usuarioId)
                .catch {
                    _uiState.update { state ->
                        state.copy(
                            error = "No se pudieron consultar las descargas."
                        )
                    }
                }
                .collect { descargas ->

                    _uiState.update {
                        it.copy(descargas = descargas)
                    }
                }
        }
    }

    fun descargar(
        asignacion: AsignacionDto,
        material: MaterialDto
    ) {
        val id = usuarioId ?: return

        if (_uiState.value.descargando) return

        _uiState.update {
            it.copy(
                descargando = true,
                materialDescargandoId = material.id,
                mensaje = null,
                error = null
            )
        }

        viewModelScope.launch {

            try {

                repository.descargarMaterial(
                    usuarioId = id,
                    asignacion = asignacion,
                    material = material
                )

                _uiState.update {
                    it.copy(
                        mensaje = "Leccion guardada para ver sin internet."
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        error = "No se pudo descargar la leccion. Revisa tu conexion."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(
                        descargando = false,
                        materialDescargandoId = null
                    )
                }
            }
        }
    }

    fun eliminar(materialId: Long) {

        val id = usuarioId ?: return

        if (_uiState.value.descargando) return

        _uiState.update {
            it.copy(
                descargando = true,
                mensaje = null,
                error = null
            )
        }

        viewModelScope.launch {

            try {

                repository.eliminarDescarga(
                    usuarioId = id,
                    materialId = materialId
                )

                _uiState.update {
                    it.copy(
                        mensaje = "Descarga eliminada."
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        error = "No se pudo eliminar la descarga."
                    )
                }

            } finally {
                _uiState.update {
                    it.copy(descargando = false)
                }
            }
        }
    }

    fun limpiarMensajes() {

        _uiState.update {
            it.copy(
                mensaje = null,
                error = null
            )
        }
    }
}