package com.duoc.mpazpro.ui.screens.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
fun ProgresoIndividualScreen(
    state: DocenteUiState,
    onResultados: () -> Unit,
    onInforme: (Long) -> Unit,
    onRecargar: () -> Unit,
    onBack: () -> Unit
) {
    val asignacion = state.asignacionSeleccionada
    val progreso = state.progreso

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Progreso individual") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRecargar,
                        enabled = !state.isLoading
                    ) {
                        Icon(Icons.Default.Refresh, "Actualizar")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            if (state.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            state.errorMessage?.let {
                Text(it, color = ErrorColor)
            }

            if (asignacion != null) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MatematicaBackground
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = DocenteColor
                        )

                        Text(
                            asignacion.estudiante,
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Text(
                            asignacion.asignatura,
                            color = DocenteColor
                        )

                        Text(asignacion.unidad)
                        Text(asignacion.objetivo)
                    }
                }
            }

            if (progreso != null) {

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
                            "Avance del aprendizaje",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "${progreso.porcentaje.toInt()}%",
                            style = MaterialTheme.typography.headlineLarge,
                            color = DocenteColor
                        )

                        LinearProgressIndicator(
                            progress = {
                                (progreso.porcentaje / 100.0)
                                    .toFloat()
                                    .coerceIn(0f, 1f)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            color = DocenteColor
                        )
                    }
                }

                IndicadorProgresoDocente(
                    titulo = "Materiales revisados",
                    completados = progreso.materialesRevisados,
                    total = progreso.totalMateriales
                )

                IndicadorProgresoDocente(
                    titulo = "Actividades completadas",
                    completados = progreso.actividadesCompletadas,
                    total = progreso.totalActividades
                )

                IndicadorProgresoDocente(
                    titulo = "Desafios completados",
                    completados = progreso.desafiosCompletados,
                    total = progreso.totalDesafios
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceWhite
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Evaluacion final",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            if (progreso.evaluacionCompletada) {
                                "Completada"
                            } else {
                                "Pendiente"
                            },
                            color = if (
                                progreso.evaluacionCompletada
                            ) {
                                SuccessColor
                            } else {
                                WarningColor
                            }
                        )

                        Text(
                            "Intentos registrados: ${state.intentos.size}"
                        )
                    }
                }

                Button(
                    onClick = onResultados,
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DocenteColor
                    )
                ) {
                    Icon(Icons.Default.Assessment, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ver resultados de evaluaciones")
                }

                HorizontalDivider()

                Text(
                    "Informes pedagogicos",
                    style = MaterialTheme.typography.titleLarge
                )

                if (state.informes.isEmpty()) {
                    Text(
                        "Todavia no existen informes generados.",
                        color = TextSecondary
                    )
                }

                state.informes.forEach { informe ->

                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onInforme(informe.id)
                        },
                        enabled = !state.isLoading
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Informe #${informe.id}",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                "Rendimiento: ${informe.rendimiento.toInt()}%"
                            )

                            Text(
                                informe.estado.replace("_", " "),
                                color = DocenteColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IndicadorProgresoDocente(
    titulo: String,
    completados: Int,
    total: Int
) {
    val avance = if (total > 0) {
        (completados.toFloat() / total)
            .coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Text(
                    titulo,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    "$completados/$total",
                    color = DocenteColor
                )
            }

            LinearProgressIndicator(
                progress = { avance },
                modifier = Modifier.fillMaxWidth(),
                color = DocenteColor
            )
        }
    }
}