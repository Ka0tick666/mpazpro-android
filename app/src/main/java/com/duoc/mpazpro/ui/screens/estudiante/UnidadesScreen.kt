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
import com.duoc.mpazpro.data.remote.dto.AsignacionDto
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnidadesScreen(
    asignaturaId: Long,
    asignaciones: List<AsignacionDto>,
    isLoading: Boolean,
    errorMessage: String?,
    onSeleccionar: (AsignacionDto) -> Unit,
    onRecargar: () -> Unit,
    onBack: () -> Unit
) {
    val unidades = asignaciones.filter {
        it.asignaturaId == asignaturaId && it.activa
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        unidades.firstOrNull()?.asignatura
                            ?: "Mis unidades"
                    )
                },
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
                    "Unidades de aprendizaje",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    "Selecciona lo que quieres aprender.",
                    color = TextSecondary
                )
            }

            if (isLoading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (errorMessage != null) {
                item {
                    Text(errorMessage, color = ErrorColor)
                    TextButton(onClick = onRecargar) {
                        Text("Volver a intentar")
                    }
                }
            }

            if (
                unidades.isEmpty() &&
                !isLoading &&
                errorMessage == null
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = SurfaceWhite
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("No tienes unidades asignadas.")
                            Text(
                                "Tu docente publicara nuevas actividades.",
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            items(unidades, key = { it.id }) { asignacion ->

                val progreso =
                    (asignacion.progreso / 100.0)
                        .toFloat().coerceIn(0f, 1f)

                Card(
                    onClick = { onSeleccionar(asignacion) },
                    enabled = !isLoading,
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
                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(32.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    asignacion.unidad,
                                    style = MaterialTheme
                                        .typography.titleMedium
                                )
                                Text(
                                    asignacion.objetivo,
                                    color = TextSecondary
                                )
                            }

                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = "Abrir unidad"
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progreso },
                            modifier = Modifier.fillMaxWidth(),
                            color = PrimaryBlue
                        )

                        Text(
                            "Avance: ${(progreso * 100).toInt()}%",
                            color = PrimaryBlue
                        )

                        Text(
                            "Docente: ${asignacion.docente}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}