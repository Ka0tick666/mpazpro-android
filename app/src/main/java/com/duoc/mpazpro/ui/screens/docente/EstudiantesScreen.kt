package com.duoc.mpazpro.ui.screens.docente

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
import com.duoc.mpazpro.data.remote.dto.AsignacionDto
import com.duoc.mpazpro.viewmodel.DocenteUiState
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstudiantesScreen(
    state: DocenteUiState,
    onAsignar: () -> Unit,
    onVerProgreso: (AsignacionDto) -> Unit,
    onEliminar: (Long) -> Unit,
    onRecargar: () -> Unit,
    onBack: () -> Unit
) {
    var busqueda by remember {
        mutableStateOf("")
    }

    var eliminar by remember {
        mutableStateOf<AsignacionDto?>(null)
    }

    val estudiantes = state.estudiantes.filter {
        "${it.nombre} ${it.apellido}"
            .contains(busqueda.trim(), ignoreCase = true)
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Mis estudiantes") },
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
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (!state.isLoading) onAsignar()
                },
                containerColor = DocenteColor,
                contentColor = TextWhite,
                icon = {
                    Icon(Icons.Default.Add, null)
                },
                text = {
                    Text("Asignar contenido")
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Text(
                    "Primero basico",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    "${state.estudiantes.size} estudiantes registrados",
                    color = TextSecondary
                )
            }

            item {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = {
                        busqueda = it
                    },
                    label = { Text("Buscar estudiante") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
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

            if (estudiantes.isEmpty() && !state.isLoading) {
                item {
                    Text(
                        "No se encontraron estudiantes.",
                        color = TextSecondary
                    )
                }
            }

            items(
                estudiantes,
                key = { it.id }
            ) { estudiante ->

                val asignaciones = state.asignaciones.filter {
                    it.estudianteId == estudiante.id &&
                    it.activa
                }

                val progresoGeneral =
                    if (asignaciones.isEmpty()) {
                        0f
                    } else {
                        (
                            asignaciones.map { it.progreso }
                                .average() / 100.0
                        ).toFloat().coerceIn(0f, 1f)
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
                            Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = DocenteColor
                            )

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "${estudiante.nombre} ${estudiante.apellido}",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    estudiante.correo,
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Text(
                            "Avance general: ${(progresoGeneral * 100).toInt()}%",
                            color = DocenteColor
                        )

                        LinearProgressIndicator(
                            progress = { progresoGeneral },
                            modifier = Modifier.fillMaxWidth(),
                            color = DocenteColor
                        )

                        Text(
                            "${asignaciones.size} objetivos asignados",
                            style = MaterialTheme.typography.labelLarge
                        )

                        if (asignaciones.isEmpty()) {
                            Text(
                                "Todavia no tiene contenido asignado.",
                                color = TextSecondary
                            )
                        }

                        asignaciones.forEach { asignacion ->

                            HorizontalDivider()

                            Text(
                                asignacion.asignatura,
                                color = DocenteColor,
                                style = MaterialTheme.typography.labelLarge
                            )

                            Text(
                                asignacion.objetivo,
                                style = MaterialTheme.typography.titleSmall
                            )

                            Text(
                                asignacion.unidad,
                                color = TextSecondary
                            )

                            LinearProgressIndicator(
                                progress = {
                                    (asignacion.progreso / 100.0)
                                        .toFloat()
                                        .coerceIn(0f, 1f)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                color = DocenteColor
                            )

                            Text(
                                "Completado: ${asignacion.progreso.toInt()}%"
                            )

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onVerProgreso(asignacion)
                                    },
                                    enabled = !state.isLoading,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Ver progreso")
                                }

                                IconButton(
                                    onClick = {
                                        eliminar = asignacion
                                    },
                                    enabled = !state.isLoading
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription =
                                            "Desactivar asignacion",
                                        tint = ErrorColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    eliminar?.let { asignacion ->

        AlertDialog(
            onDismissRequest = {
                eliminar = null
            },
            title = {
                Text("Desactivar asignacion")
            },
            text = {
                Text(
                    "El estudiante dejara de tener acceso en linea a este objetivo asignado."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        eliminar = null
                        onEliminar(asignacion.id)
                    }
                ) {
                    Text("Desactivar", color = ErrorColor)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        eliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}