package com.duoc.mpazpro.ui.screens.estudiante

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.ui.components.TarjetaPregunta
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuestionarioScreen(
    titulo: String,
    instrucciones: String?,
    preguntas: List<PreguntaDto>,
    esEvaluacion: Boolean = false,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onEnviar: (List<RespuestaPreguntaDto>) -> Unit,
    onBack: () -> Unit
) {
    val preguntasOrdenadas = remember(preguntas) {
        preguntas.sortedBy { it.orden }
    }

    var indice by remember(preguntas) {
        mutableIntStateOf(0)
    }

    val respuestas = remember(preguntas) {
        mutableStateMapOf<Long, Long>()
    }

    var confirmarEnvio by remember {
        mutableStateOf(false)
    }

    var confirmarSalida by remember {
        mutableStateOf(false)
    }

    val salir: () -> Unit = {
        if (!isLoading) {
            if (respuestas.isNotEmpty()) {
                confirmarSalida = true
            } else {
                onBack()
            }
        }
    }

    BackHandler {
        salir()
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (esEvaluacion) {
                            "Evaluacion final"
                        } else {
                            "Aprendamos practicando"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = salir,
                        enabled = !isLoading
                    ) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->

        if (preguntasOrdenadas.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay preguntas disponibles.")
            }

        } else {

            val pregunta = preguntasOrdenadas[indice]
            val total = preguntasOrdenadas.size
            val ultima = indice == total - 1

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    titulo,
                    style = MaterialTheme.typography.headlineMedium
                )

                if (!instrucciones.isNullOrBlank()) {
                    Text(
                        instrucciones,
                        color = TextSecondary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {
                    Text(
                        "Pregunta ${indice + 1} de $total",
                        color = PrimaryBlue
                    )

                    Text(
                        "${respuestas.size}/$total respondidas",
                        color = TextSecondary
                    )
                }

                LinearProgressIndicator(
                    progress = {
                        respuestas.size.toFloat() / total
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )

                TarjetaPregunta(
                    pregunta = pregunta,
                    alternativaSeleccionada =
                        respuestas[pregunta.id],
                    habilitada = !isLoading,
                    onSeleccionar = { alternativaId ->
                        respuestas[pregunta.id] = alternativaId
                    }
                )

                if (errorMessage != null) {
                    Text(
                        errorMessage,
                        color = ErrorColor
                    )
                }

                if (isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Enviando respuestas...")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    if (indice > 0) {
                        OutlinedButton(
                            onClick = { indice-- },
                            enabled = !isLoading,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                        ) {
                            Text("Anterior")
                        }
                    }

                    Button(
                        onClick = {
                            if (ultima) {
                                confirmarEnvio = true
                            } else {
                                indice++
                            }
                        },
                        enabled =
                            !isLoading &&
                            respuestas.containsKey(pregunta.id) &&
                            (!ultima || respuestas.size == total),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    ) {
                        Text(
                            if (ultima) {
                                "Finalizar"
                            } else {
                                "Siguiente"
                            }
                        )
                    }
                }
            }
        }
    }

    if (confirmarEnvio) {
        AlertDialog(
            onDismissRequest = {
                confirmarEnvio = false
            },
            title = {
                Text("Finalizar")
            },
            text = {
                Text(
                    if (esEvaluacion) {
                        "Al enviar tus respuestas utilizaras un intento de evaluacion."
                    } else {
                        "Vamos a revisar tus respuestas."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarEnvio = false

                        onEnviar(
                            preguntasOrdenadas.map {
                                RespuestaPreguntaDto(
                                    preguntaId = it.id,
                                    alternativaId =
                                        respuestas.getValue(it.id)
                                )
                            }
                        )
                    }
                ) {
                    Text("Enviar respuestas")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmarEnvio = false
                    }
                ) {
                    Text("Seguir revisando")
                }
            }
        )
    }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = {
                confirmarSalida = false
            },
            title = {
                Text("Salir de la actividad")
            },
            text = {
                Text(
                    "Tus respuestas actuales no se han enviado."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarSalida = false
                        onBack()
                    }
                ) {
                    Text("Salir")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmarSalida = false
                    }
                ) {
                    Text("Continuar")
                }
            }
        )
    }
}

@Composable
fun ActividadesScreen(
    actividad: ActividadDto,
    isLoading: Boolean,
    errorMessage: String?,
    onEnviar: (List<RespuestaPreguntaDto>) -> Unit,
    onBack: () -> Unit
) {
    CuestionarioScreen(
        titulo = actividad.titulo,
        instrucciones = actividad.instrucciones,
        preguntas = actividad.preguntas,
        isLoading = isLoading,
        errorMessage = errorMessage,
        onEnviar = onEnviar,
        onBack = onBack
    )
}