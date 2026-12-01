package com.duoc.mpazpro.ui.screens.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.AsignacionDto
import com.duoc.mpazpro.ui.theme.*

@Composable
fun ProgresoScreen(
    asignaciones: List<AsignacionDto>,
    modifier: Modifier = Modifier
) {
    val promedio = if (asignaciones.isEmpty()) {
        0.0
    } else {
        asignaciones.map { it.progreso }.average()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Mi avance",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = LenguajeBackground
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    Text("Progreso general")

                    Text(
                        "${promedio.toInt()}%",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PrimaryBlue
                    )

                    LinearProgressIndicator(
                        progress = {
                            (promedio / 100.0)
                                .toFloat().coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )

                    Text(
                        "${asignaciones.count { it.progreso >= 100 }} de ${asignaciones.size} objetivos completados"
                    )
                }
            }
        }

        if (asignaciones.isEmpty()) {
            item {
                Text(
                    "Todavia no tienes objetivos asignados.",
                    color = TextSecondary
                )
            }
        }

        items(
            asignaciones,
            key = { it.id }
        ) { asignacion ->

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
                    Text(
                        asignacion.asignatura,
                        color = PrimaryBlue,
                        style = MaterialTheme.typography.labelLarge
                    )

                    Text(
                        asignacion.unidad,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        asignacion.objetivo,
                        color = TextSecondary
                    )

                    LinearProgressIndicator(
                        progress = {
                            (asignacion.progreso / 100.0)
                                .toFloat().coerceIn(0f, 1f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        if (asignacion.progreso >= 100) {
                            "Completado"
                        } else {
                            "${asignacion.progreso.toInt()}% completado"
                        },
                        color = if (asignacion.progreso >= 100) {
                            SuccessColor
                        } else {
                            PrimaryBlue
                        }
                    )
                }
            }
        }
    }
}