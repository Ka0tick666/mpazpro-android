package com.duoc.mpazpro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.mpazpro.data.repository.AuthRepository
import com.duoc.mpazpro.domain.model.Usuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

data class AuthUiState(
    val usuario: Usuario? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    fun login(correo: String, password: String) {

        if (_uiState.value.isLoading) return

        if (correo.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(
                errorMessage = "Completa todos los campos."
            )
            return
        }

        _uiState.value = AuthUiState(isLoading = true)

        viewModelScope.launch {

            try {

                val usuario = repository.login(
                    correo = correo,
                    password = password
                )

                _uiState.value = AuthUiState(
                    usuario = usuario
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                repository.logout()

                val mensaje = when (e) {

                    is HttpException -> when (e.code()) {
                        400 -> "Revisa los datos ingresados."
                        401 -> "Correo o contraseña incorrectos."
                        403 -> "No tienes permiso para acceder."
                        500 -> "Error interno del servidor."
                        else -> "Error del servidor (${e.code()})."
                    }

                    is SocketTimeoutException ->
                        "El servidor tarda demasiado en responder."

                    is IOException ->
                        "No se pudo conectar con el servidor."

                    else ->
                        "No fue posible iniciar sesión."
                }

                _uiState.value = AuthUiState(
                    errorMessage = mensaje
                )
            }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.value = AuthUiState()
    }

    fun limpiarError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null
        )
    }
}