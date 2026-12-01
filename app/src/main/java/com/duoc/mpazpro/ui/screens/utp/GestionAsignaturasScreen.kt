package com.duoc.mpazpro.ui.screens.utp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.duoc.mpazpro.ui.components.SelectorOpciones
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.viewmodel.UtpViewModel
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionAsignaturasScreen(
    state: UtpUiState,
    vm: UtpViewModel,
    onUnidades: (AsignaturaDto) -> Unit,
    onBack: () -> Unit
) {
    var mostrarFormulario by remember {
        mutableStateOf(false)
    }

    var seleccionada by remember {
        mutableStateOf<AsignaturaDto?>(null)
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Gestion de asignaturas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = vm::cargarAsignaturas,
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
                    if (!state.isLoading) {
                        seleccionada = null
                        mostrarFormulario = true
                    }
                },
                containerColor = UtpColor,
                contentColor = TextWhite,
                icon = {
                    Icon(Icons.Default.Add, null)
                },
                text = {
                    Text("Nueva asignatura")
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
                    "Gestion curricular",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    "Primero basico - ${state.asignaturas.size} asignaturas",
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

            if (state.asignaturas.isEmpty() && !state.isLoading) {
                item {
                    Text(
                        "No hay asignaturas registradas.",
                        color = TextSecondary
                    )
                }
            }

            items(
                state.asignaturas,
                key = { it.id }
            ) { asignatura ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceWhite
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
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
                                tint = UtpColor,
                                modifier = Modifier.size(36.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    asignatura.nombre,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    if (asignatura.activa) {
                                        "Activa"
                                    } else {
                                        "Inactiva"
                                    },
                                    color = if (asignatura.activa) {
                                        SuccessColor
                                    } else {
                                        TextSecondary
                                    }
                                )
                            }
                        }

                        asignatura.descripcion?.let {
                            Text(it, color = TextSecondary)
                        }

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    seleccionada = asignatura
                                    mostrarFormulario = true
                                },
                                enabled = !state.isLoading,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Editar")
                            }

                            Button(
                                onClick = {
                                    onUnidades(asignatura)
                                },
                                enabled = !state.isLoading,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = UtpColor
                                )
                            ) {
                                Text("Ver unidades")
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {

        FormularioAsignaturaDialog(
            asignatura = seleccionada,
            onCerrar = {
                mostrarFormulario = false
            },
            onGuardar = { solicitud ->

                vm.guardarAsignatura(
                    solicitud,
                    seleccionada?.id
                )

                mostrarFormulario = false
            }
        )
    }
}

@Composable
private fun FormularioAsignaturaDialog(
    asignatura: AsignaturaDto?,
    onCerrar: () -> Unit,
    onGuardar: (AsignaturaRequestDto) -> Unit
) {

    var nombre by remember {
        mutableStateOf(asignatura?.nombre.orEmpty())
    }

    var descripcion by remember {
        mutableStateOf(asignatura?.descripcion.orEmpty())
    }

    var activa by remember {
        mutableStateOf(asignatura?.activa ?: true)
    }

    val colores = mapOf(
        "Azul" to "#315B9D",
        "Verde" to "#347A50",
        "Amarillo" to "#996515",
        "Morado" to "#7653A6"
    )

    var color by remember {
        mutableStateOf(
            asignatura?.color ?: "#315B9D"
        )
    }

    var icono by remember {
        mutableStateOf(
            asignatura?.icono ?: "book"
        )
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(
                if (asignatura == null) {
                    "Nueva asignatura"
                } else {
                    "Editar asignatura"
                }
            )
        },
        text = {

            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripcion") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                SelectorOpciones(
                    etiqueta = "Color",
                    opciones = colores.values.toList(),
                    seleccion = color,
                    obtenerTexto = { valor ->
                        colores.entries.find {
                            it.value == valor
                        }?.key ?: valor
                    },
                    onSeleccionar = { color = it }
                )

                SelectorOpciones(
                    etiqueta = "Icono",
                    opciones = listOf(
                        "book",
                        "calculator",
                        "science",
                        "globe"
                    ),
                    seleccion = icono,
                    obtenerTexto = {
                        when (it) {
                            "book" -> "Libro"
                            "calculator" -> "Calculadora"
                            "science" -> "Ciencias"
                            "globe" -> "Mundo"
                            else -> it
                        }
                    },
                    onSeleccionar = { icono = it }
                )

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Text(
                        "Asignatura activa",
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = activa,
                        onCheckedChange = { activa = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {

                    onGuardar(
                        AsignaturaRequestDto(
                            nombre = nombre.trim(),
                            descripcion = descripcion.trim()
                                .ifBlank { null },
                            color = color,
                            icono = icono,
                            activa = activa
                        )
                    )
                },
                enabled = nombre.isNotBlank()
            ) {
                Text("Guardar", color = UtpColor)
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar) {
                Text("Cancelar")
            }
        }
    )
}