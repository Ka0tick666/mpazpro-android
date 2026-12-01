package com.duoc.mpazpro.ui.screens.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.ui.theme.*

@Composable
fun EvaluacionScreen(
    disponible: EvaluacionDisponibleDto,
    isLoading: Boolean,
    errorMessage: String?,
    onEnviar: (List<RespuestaPreguntaDto>) -> Unit,
    onBack: () -> Unit
) {
    var iniciada by remember(disponible.evaluacion.id) {
        mutableStateOf(false)
    }

    if (iniciada) {

        CuestionarioScreen(
            titulo = disponible.evaluacion.titulo,
            instrucciones =
                disponible.evaluacion.instrucciones,
            preguntas =
                disponible.evaluacion.preguntas,
            esEvaluacion = true,
            isLoading = isLoading,
            errorMessage = errorMessage,
            onEnviar = onEnviar,
            onBack = onBack
        )

    } else {

        Scaffold(
            containerColor = AppBackground
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement =
                    Arrangement.spacedBy(
                        20.dp,
                        Alignment.CenterVertically
                    )
            ) {
                Text(
                    "Evaluacion final",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    disponible.evaluacion.titulo,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    "Preguntas: ${disponible.evaluacion.preguntas.size}"
                )

                Text(
                    "Intentos disponibles: ${disponible.intentosRestantes}"
                )

                Text(
                    "Lee cada pregunta con atencion."
                )

                if (!disponible.desbloqueada) {
                    Text(
                        "Primero debes completar los desafios.",
                        color = ErrorColor
                    )
                }

                if (disponible.intentosRestantes == 0) {
                    Text(
                        "No tienes mas intentos disponibles.",
                        color = ErrorColor
                    )
                }

                Button(
                    onClick = {
                        iniciada = true
                    },
                    enabled =
                        disponible.desbloqueada &&
                        disponible.intentosRestantes > 0 &&
                        !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("Comenzar evaluacion")
                }

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Volver")
                }
            }
        }
    }
}