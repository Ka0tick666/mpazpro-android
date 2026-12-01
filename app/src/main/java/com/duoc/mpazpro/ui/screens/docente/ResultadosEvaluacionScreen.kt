package com.duoc.mpazpro.ui.screens.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.viewmodel.DocenteUiState
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultadosEvaluacionScreen(
    state: DocenteUiState,
    onGenerarInforme: (Long) -> Unit,
    onVerInforme: (Long) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Resultados de evaluacion") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    state.asignacionSeleccionada
                        ?.estudiante.orEmpty(),
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    state.asignacionSeleccionada
                        ?.objetivo.orEmpty(),
                    color = TextSecondary
                )
            }

            if (state.isLoading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            state.errorMessage?.let { error ->
                item {
                    Text(error, color = ErrorColor)
                }
            }

            state.mensaje?.let { mensaje ->
                item {
                    Text(mensaje, color = SuccessColor)
                }
            }

            if (state.intentos.isEmpty() && !state.isLoading) {
                item {
                    Text(
                        "El estudiante todavia no registra evaluaciones.",
                        color = TextSecondary
                    )
                }
            }

            items(
                state.intentos.sortedByDescending {
                    it.numeroIntento
                },
                key = { it.id }
            ) { intento ->

                val rendimiento =
                    if (intento.puntajeTotal > 0) {
                        (
                            intento.puntajeObtenido.toFloat() /
                            intento.puntajeTotal
                        ).coerceIn(0f, 1f)
                    } else {
                        0f
                    }

                val informe = state.informes.find {
                    it.intentoId == intento.id
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceWhite
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Intento ${intento.numeroIntento}",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            if (intento.finalizado) {
                                "Evaluacion finalizada"
                            } else {
                                "Evaluacion pendiente"
                            },
                            color = TextSecondary
                        )

                        Text(
                            "${(rendimiento * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineLarge,
                            color = DocenteColor
                        )

                        LinearProgressIndicator(
                            progress = { rendimiento },
                            modifier = Modifier.fillMaxWidth(),
                            color = DocenteColor
                        )

                        Text(
                            "Puntaje: ${intento.puntajeObtenido} de ${intento.puntajeTotal}"
                        )

                        intento.fechaFinalizacion?.let {
                            Text(
                                "Fecha: ${it.replace("T", " ").take(16)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        if (informe != null) {

                            OutlinedButton(
                                onClick = {
                                    onVerInforme(informe.id)
                                },
                                enabled = !state.isLoading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Ver informe pedagogico")
                            }

                        } else if (intento.finalizado) {

                            Button(
                                onClick = {
                                    onGenerarInforme(intento.id)
                                },
                                enabled = !state.isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DocenteColor
                                )
                            ) {
                                Icon(Icons.Default.Description, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Generar informe")
                            }
                        }
                    }
                }
            }
        }
    }
}