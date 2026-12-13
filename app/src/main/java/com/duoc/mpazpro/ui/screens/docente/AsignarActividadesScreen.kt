package com.duoc.mpazpro.ui.screens.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.ui.components.SelectorOpciones
import com.duoc.mpazpro.viewmodel.DocenteUiState
import com.duoc.mpazpro.viewmodel.DocenteViewModel
import com.duoc.mpazpro.ui.theme.*
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsignarActividadesScreen(
    state: DocenteUiState,
    vm: DocenteViewModel,
    onBack: () -> Unit
) {
    var estudianteId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var intentos by rememberSaveable {
        mutableStateOf(3)
    }

    var limitarFechas by rememberSaveable {
        mutableStateOf(false)
    }

    var desde by rememberSaveable {
        mutableStateOf(LocalDate.now().toString())
    }

    var hasta by rememberSaveable {
        mutableStateOf(
            LocalDate.now().plusDays(7).toString()
        )
    }

    var confirmar by remember {
        mutableStateOf(false)
    }

    val estudiante = state.estudiantes.find {
        it.id == estudianteId
    }

    val objetivo = state.objetivoSeleccionado

    val fechaDesde = runCatching {
        LocalDate.parse(desde)
    }.getOrNull()

    val fechaHasta = runCatching {
        LocalDate.parse(hasta)
    }.getOrNull()

    val fechasValidas =
        !limitarFechas ||
        (
            fechaDesde != null &&
            fechaHasta != null &&
            !fechaHasta.isBefore(fechaDesde)
        )

    val yaAsignado = state.asignaciones.any {
        it.estudianteId == estudianteId &&
        it.objetivoId == objetivo?.id &&
        it.activa
    }

    val valido =
        estudiante != null &&
        objetivo != null &&
        state.unidadSeleccionada?.estado == "PUBLICADO" &&
        fechasValidas &&
        !yaAsignado

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Asignar aprendizaje") },
                actions = {
                    IconButton(
                        onClick = vm::prepararAsignacion,
                        enabled = !state.isLoading
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Actualizar asignaciones"
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        enabled = !state.isLoading
                    ) {
                        Icon(Icons.Default.ArrowBack, "Volver")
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
                        Icons.Default.Assignment,
                        contentDescription = null,
                        tint = DocenteColor,
                        modifier = Modifier.size(36.dp)
                    )

                    Text(
                        "Nueva asignacion",
                        style = MaterialTheme.typography.titleLarge,
                        color = DocenteColor
                    )

                    Text(
                        "Selecciona el estudiante y el contenido que debera completar."
                    )
                }
            }

            SelectorOpciones(
                etiqueta = "Estudiante",
                opciones = state.estudiantes.filter {
                    it.activo
                },
                seleccion = estudiante,
                obtenerTexto = {
                    "${it.nombre} ${it.apellido}"
                },
                habilitado = !state.isLoading,
                onSeleccionar = {
                    estudianteId = it.id
                }
            )

            HorizontalDivider()

            Text(
                "Contenido educativo",
                style = MaterialTheme.typography.titleMedium
            )

            SelectorOpciones(
                etiqueta = "Asignatura",
                opciones = state.asignaturas,
                seleccion = state.asignaturaSeleccionada,
                obtenerTexto = { it.nombre },
                habilitado = !state.isLoading,
                onSeleccionar = vm::seleccionarAsignatura
            )

            SelectorOpciones(
                etiqueta = "Unidad publicada",
                opciones = state.unidades.filter {
                    it.estado == "PUBLICADO"
                },
                seleccion = state.unidadSeleccionada,
                obtenerTexto = { it.titulo },
                habilitado = !state.isLoading,
                onSeleccionar = vm::seleccionarUnidad
            )

            SelectorOpciones(
                etiqueta = "Objetivo de aprendizaje",
                opciones = state.objetivos.filter {
                    it.activo
                },
                seleccion = objetivo,
                obtenerTexto = { it.titulo },
                habilitado = !state.isLoading,
                onSeleccionar = vm::seleccionarObjetivo
            )

            if (
                state.asignaturaSeleccionada != null &&
                state.unidades.none { it.estado == "PUBLICADO" } &&
                !state.isLoading
            ) {
                Text(
                    "UTP debe publicar la unidad antes de que puedas asignarla.",
                    color = WarningColor
                )
            }

            if (
                state.unidadSeleccionada != null &&
                state.objetivos.none { it.activo } &&
                !state.isLoading
            ) {
                Text(
                    "Esta unidad no tiene objetivos activos disponibles.",
                    color = WarningColor
                )
            }

            objetivo?.descripcion?.let {
                Text(
                    it,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            HorizontalDivider()

            Text(
                "Configuracion de evaluacion",
                style = MaterialTheme.typography.titleMedium
            )

            SelectorOpciones(
                etiqueta = "Maximo de intentos",
                opciones = (1..10).toList(),
                seleccion = intentos,
                obtenerTexto = {
                    "$it intento(s)"
                },
                habilitado = !state.isLoading,
                onSeleccionar = {
                    intentos = it
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text(
                    "Limitar disponibilidad",
                    modifier = Modifier.weight(1f)
                )

                Switch(
                    checked = limitarFechas,
                    enabled = !state.isLoading,
                    onCheckedChange = {
                        limitarFechas = it
                    }
                )
            }

            if (limitarFechas) {

                OutlinedTextField(
                    value = desde,
                    onValueChange = { desde = it },
                    label = { Text("Disponible desde") },
                    supportingText = {
                        Text("Formato: AAAA-MM-DD")
                    },
                    enabled = !state.isLoading,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = hasta,
                    onValueChange = { hasta = it },
                    label = { Text("Disponible hasta") },
                    supportingText = {
                        Text("Formato: AAAA-MM-DD")
                    },
                    enabled = !state.isLoading,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!fechasValidas) {
                    Text(
                        "Revisa las fechas de disponibilidad.",
                        color = ErrorColor
                    )
                }
            }

            if (yaAsignado) {
                Text(
                    "Este estudiante ya tiene asignado el objetivo.",
                    color = WarningColor
                )
            }

            if (state.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            state.errorMessage?.let {
                Text(it, color = ErrorColor)
            }

            state.mensaje?.let {
                Text(it, color = SuccessColor)
            }

            Button(
                onClick = {
                    confirmar = true
                },
                enabled = valido && !state.isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DocenteColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Default.AssignmentTurnedIn, null)

                Spacer(Modifier.width(8.dp))

                Text("Asignar contenido")
            }
        }
    }

    if (confirmar && estudiante != null && objetivo != null) {

        AlertDialog(
            onDismissRequest = {
                confirmar = false
            },
            title = {
                Text("Confirmar asignacion")
            },
            text = {
                Text(
                    "Asignar ${objetivo.titulo} a ${estudiante.nombre} ${estudiante.apellido}?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        confirmar = false

                        vm.crearAsignacion(
                            AsignacionRequestDto(
                                estudianteId = estudiante.id,
                                objetivoId = objetivo.id,
                                maxIntentos = intentos,
                                disponibleDesde =
                                    if (limitarFechas) {
                                        fechaDesde
                                            ?.atStartOfDay()
                                            ?.toString()
                                    } else null,
                                disponibleHasta =
                                    if (limitarFechas) {
                                        fechaHasta
                                            ?.atTime(23, 59, 59)
                                            ?.toString()
                                    } else null
                            )
                        )
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmar = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}