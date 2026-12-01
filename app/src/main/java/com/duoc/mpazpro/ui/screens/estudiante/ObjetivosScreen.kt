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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.ui.theme.*
import com.duoc.mpazpro.viewmodel.EstudianteUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObjetivosScreen(
    state: EstudianteUiState,
    onMaterial: (Long) -> Unit,
    onActividad: (Long) -> Unit,
    onDesafio: (Long) -> Unit,
    onEvaluacion: (Long) -> Unit,
    onRecargar: () -> Unit,
    onBack: () -> Unit
) {
    val asignacion = state.asignacionSeleccionada

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Mi aprendizaje") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            item {
                Text(
                    asignacion?.unidad ?: "Unidad",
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
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Objetivo de aprendizaje",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryBlue
                        )

                        Text(asignacion?.objetivo.orEmpty())

                        val porcentaje =
                            state.progreso?.porcentaje
                                ?: asignacion?.progreso
                                ?: 0.0

                        LinearProgressIndicator(
                            progress = {
                                (porcentaje / 100.0)
                                    .toFloat()
                                    .coerceIn(0f, 1f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            "Tu avance: ${porcentaje.toInt()}%",
                            color = PrimaryBlue
                        )
                    }
                }
            }

            if (state.isLoading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (state.errorMessage != null) {
                item {
                    Text(
                        state.errorMessage,
                        color = ErrorColor
                    )
                    TextButton(onClick = onRecargar) {
                        Text("Volver a intentar")
                    }
                }
            }

            item {
                Text(
                    "1. Aprende",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(state.materiales, key = { "m${it.id}" }) { material ->

                TarjetaAprendizaje(
                    titulo = material.titulo,
                    descripcion = "Lee y explora el contenido",
                    icono = Icons.Default.MenuBook,
                    habilitado = !state.isLoading,
                    onClick = { onMaterial(material.id) }
                )
            }

            item {
                Text(
                    "2. Practica",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(state.actividades, key = { "a${it.id}" }) { actividad ->

                TarjetaAprendizaje(
                    titulo = actividad.titulo,
                    descripcion =
                        "${actividad.preguntas.size} preguntas",
                    icono = Icons.Default.Edit,
                    habilitado = !state.isLoading,
                    onClick = { onActividad(actividad.id) }
                )
            }

            item {
                Text(
                    "3. Desafios",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(state.desafios, key = { "d${it.id}" }) { desafio ->

                TarjetaAprendizaje(
                    titulo = desafio.titulo,
                    descripcion = "Pon a prueba lo aprendido",
                    icono = Icons.Default.EmojiEvents,
                    habilitado = !state.isLoading,
                    onClick = { onDesafio(desafio.id) }
                )
            }

            item {
                Text(
                    "4. Evaluacion final",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(
                state.evaluaciones,
                key = { "e${it.evaluacion.id}" }
            ) { disponible ->

                val habilitada =
                    disponible.desbloqueada &&
                    disponible.intentosRestantes > 0 &&
                    !state.isLoading

                TarjetaAprendizaje(
                    titulo = disponible.evaluacion.titulo,
                    descripcion = when {
                        !disponible.desbloqueada ->
                            "Completa los desafios primero"

                        disponible.intentosRestantes == 0 ->
                            "No quedan intentos disponibles"

                        else ->
                            "Intentos restantes: ${disponible.intentosRestantes}"
                    },
                    icono = if (disponible.desbloqueada) {
                        Icons.Default.Assignment
                    } else {
                        Icons.Default.Lock
                    },
                    habilitado = habilitada,
                    onClick = {
                        onEvaluacion(disponible.evaluacion.id)
                    }
                )
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun TarjetaAprendizaje(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icono,
                contentDescription = null,
                tint = if (habilitado) PrimaryBlue else TextSecondary,
                modifier = Modifier.size(32.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    titulo,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Icon(
                if (habilitado) {
                    Icons.Default.ChevronRight
                } else {
                    Icons.Default.Lock
                },
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}