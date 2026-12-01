package com.duoc.mpazpro.ui.screens.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultadosScreen(
    preguntas: List<PreguntaDto>,
    resultadoActividad: ResultadoActividadDto?,
    resultadoEvaluacion: ResultadoEvaluacionDto?,
    onContinuar: () -> Unit
) {
    val correctas = resultadoEvaluacion?.respuestasCorrectas
        ?: resultadoActividad?.respuestasCorrectas ?: 0

    val incorrectas = resultadoEvaluacion?.respuestasIncorrectas
        ?: resultadoActividad?.respuestasIncorrectas ?: 0

    val puntaje = resultadoEvaluacion?.puntajeObtenido
        ?: resultadoActividad?.puntajeObtenido ?: 0

    val total = resultadoEvaluacion?.puntajeTotal
        ?: resultadoActividad?.puntajeTotal ?: 0

    val correcciones = resultadoEvaluacion?.correcciones
        ?: resultadoActividad?.correcciones ?: emptyList()

    val progreso = resultadoEvaluacion?.progreso
        ?: resultadoActividad?.progreso

    val porcentaje = if (total > 0) {
        (puntaje.toFloat() / total).coerceIn(0f, 1f)
    } else {
        0f
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Mis resultados") },
                navigationIcon = {
                    IconButton(onClick = onContinuar) {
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = LenguajeBackground
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(64.dp)
                        )

                        Text(
                            "Actividad terminada",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Text(
                            "$puntaje / $total puntos",
                            style = MaterialTheme.typography.headlineLarge,
                            color = PrimaryBlue
                        )

                        LinearProgressIndicator(
                            progress = { porcentaje },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )

                        Text(
                            if (incorrectas == 0) {
                                "Excelente trabajo!"
                            } else {
                                "Sigue practicando y aprendiendo."
                            }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    TarjetaResultado(
                        titulo = "Correctas",
                        cantidad = correctas,
                        correcta = true,
                        modifier = Modifier.weight(1f)
                    )

                    TarjetaResultado(
                        titulo = "Por reforzar",
                        cantidad = incorrectas,
                        correcta = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (resultadoEvaluacion != null) {
                item {
                    Text(
                        "Intento: ${resultadoEvaluacion.numeroIntento}"
                    )
                    Text(
                        "Intentos restantes: ${resultadoEvaluacion.intentosRestantes}"
                    )
                }
            }

            item {
                Text(
                    "Revisa tus respuestas",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(
                correcciones,
                key = { it.preguntaId }
            ) { correccion ->

                val pregunta = preguntas.find {
                    it.id == correccion.preguntaId
                }

                val alternativaCorrecta =
                    pregunta?.alternativas?.find {
                        it.id == correccion.alternativaCorrectaId
                    }

                val alternativaElegida =
                    pregunta?.alternativas?.find {
                        it.id == correccion.alternativaSeleccionadaId
                    }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceWhite
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Icon(
                                if (correccion.correcta) {
                                    Icons.Default.CheckCircle
                                } else {
                                    Icons.Default.Info
                                },
                                contentDescription = null,
                                tint = if (correccion.correcta) {
                                    SuccessColor
                                } else {
                                    WarningColor
                                }
                            )

                            Spacer(Modifier.width(10.dp))

                            Text(
                                pregunta?.enunciado ?: "Pregunta",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Text(
                            "Tu respuesta: ${alternativaElegida?.texto.orEmpty()}"
                        )

                        Text(
                            "Respuesta correcta: ${alternativaCorrecta?.texto.orEmpty()}",
                            color = SuccessColor
                        )

                        if (!correccion.explicacion.isNullOrBlank()) {
                            Text(
                                correccion.explicacion.orEmpty(),
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            progreso?.let { avance ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MatematicaBackground
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Mi progreso",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                "${avance.porcentaje.toInt()}%",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MatematicaColor
                            )

                            LinearProgressIndicator(
                                progress = {
                                    (avance.porcentaje / 100.0)
                                        .toFloat().coerceIn(0f, 1f)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                color = MatematicaColor
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onContinuar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("Continuar aprendiendo")
                }
            }
        }
    }
}

@Composable
private fun TarjetaResultado(
    titulo: String,
    cantidad: Int,
    correcta: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                if (correcta) {
                    Icons.Default.CheckCircle
                } else {
                    Icons.Default.Lightbulb
                },
                contentDescription = null,
                tint = if (correcta) SuccessColor else WarningColor
            )

            Spacer(Modifier.height(8.dp))

            Text(
                cantidad.toString(),
                style = MaterialTheme.typography.headlineLarge
            )

            Text(titulo, color = TextSecondary)
        }
    }
}