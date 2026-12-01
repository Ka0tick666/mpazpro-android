package com.duoc.mpazpro.ui.screens.estudiante

import androidx.compose.runtime.Composable
import com.duoc.mpazpro.data.remote.dto.*

@Composable
fun DesafiosScreen(
    desafio: ActividadDto,
    isLoading: Boolean,
    errorMessage: String?,
    onEnviar: (List<RespuestaPreguntaDto>) -> Unit,
    onBack: () -> Unit
) {
    CuestionarioScreen(
        titulo = desafio.titulo,
        instrucciones = desafio.instrucciones,
        preguntas = desafio.preguntas,
        isLoading = isLoading,
        errorMessage = errorMessage,
        onEnviar = onEnviar,
        onBack = onBack
    )
}