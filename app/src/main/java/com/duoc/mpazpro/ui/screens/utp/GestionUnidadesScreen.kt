package com.duoc.mpazpro.ui.screens.utp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.ui.components.SelectorCurricular
import com.duoc.mpazpro.ui.components.EstadoContenido
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.viewmodel.UtpViewModel
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionUnidadesScreen(
    state: UtpUiState,
    vm: UtpViewModel,
    onObjetivos: (UnidadDto) -> Unit,
    onBack: () -> Unit
) {

    var mostrarFormulario by remember {
        mutableStateOf(false)
    }

    var seleccionada by remember {
        mutableStateOf<UnidadDto?>(null)
    }

    var cambioEstado by remember {
        mutableStateOf<Pair<UnidadDto, String>?>(null)
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Gestion de unidades") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(
                        enabled = !state.isLoading,
                        onClick = {
                            state.asignaturaSeleccionada?.let {
                                vm.seleccionarAsignatura(it)
                            } ?: vm.cargarAsignaturas()
                        }
                    ) {
                        Icon(Icons.Default.Refresh, "Actualizar")
                    }
                }
            )
        },
        floatingActionButton = {

            if (state.asignaturaSeleccionada != null) {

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
                        Text("Nueva unidad")
                    }
                )
            }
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
                SelectorCurricular(
                    state = state,
                    vm = vm,
                    mostrarUnidad = false,
                    mostrarObjetivo = false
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

            if (
                state.unidades.isEmpty() &&
                !state.isLoading &&
                state.asignaturaSeleccionada != null
            ) {
                item {
                    Text(
                        "Esta asignatura no tiene unidades.",
                        color = TextSecondary
                    )
                }
            }

            items(
                state.unidades,
                key = { it.id }
            ) { unidad ->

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

                        Text(
                            "Unidad ${unidad.orden}",
                            color = UtpColor,
                            style = MaterialTheme.typography.labelLarge
                        )

                        Text(
                            unidad.titulo,
                            style = MaterialTheme.typography.titleLarge
                        )

                        EstadoContenido(unidad.estado)

                        unidad.descripcion?.let {
                            Text(it, color = TextSecondary)
                        }

                        Button(
                            onClick = {
                                onObjetivos(unidad)
                            },
                            enabled = !state.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UtpColor
                            )
                        ) {
                            Text("Gestionar objetivos")
                        }

                        OutlinedButton(
                            onClick = {
                                seleccionada = unidad
                                mostrarFormulario = true
                            },
                            enabled = !state.isLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Editar unidad")
                        }

                        if (unidad.estado == "EN_REVISION") {
                            Button(
                                onClick = {
                                    cambioEstado = unidad to "APROBACION_INTEGRAL"
                                },
                                enabled = !state.isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = UtpColor
                                )
                            ) {
                                Text("Autorizar y publicar")
                            }
                        }

                        val estados = when (unidad.estado) {
                            "BORRADOR", "RECHAZADO" ->
                                listOf("EN_REVISION")

                            "EN_REVISION" ->
                                listOf("AUTORIZADO", "RECHAZADO")

                            "AUTORIZADO" ->
                                listOf("PUBLICADO", "DESHABILITADO")

                            "PUBLICADO" ->
                                listOf("DESHABILITADO")

                            "DESHABILITADO" ->
                                listOf("BORRADOR")

                            else -> emptyList()
                        }

                        estados.forEach { estado ->

                            OutlinedButton(
                                onClick = {
                                    cambioEstado = unidad to estado
                                },
                                enabled = !state.isLoading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    when (estado) {
                                        "EN_REVISION" ->
                                            "Enviar a revision"

                                        "AUTORIZADO" ->
                                            "Autorizar unidad"

                                        "RECHAZADO" ->
                                            "Rechazar unidad"

                                        "PUBLICADO" ->
                                            "Publicar unidad"

                                        "DESHABILITADO" ->
                                            "Deshabilitar unidad"

                                        "BORRADOR" ->
                                            "Restaurar borrador"

                                        else -> estado
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {

        val asignatura = state.asignaturaSeleccionada

        if (asignatura != null) {

            FormularioUnidadDialog(
                unidad = seleccionada,
                asignaturaId = asignatura.id,
                onCerrar = {
                    mostrarFormulario = false
                },
                onGuardar = { solicitud ->

                    vm.guardarUnidad(
                        solicitud,
                        seleccionada?.id
                    )

                    mostrarFormulario = false
                }
            )
        }
    }

    cambioEstado?.let { (unidad, estado) ->

        AlertDialog(
            onDismissRequest = {
                cambioEstado = null
            },
            title = {
                Text("Confirmar cambio de estado")
            },
            text = {
                Text(
                    if (estado == "APROBACION_INTEGRAL") {
                        "Confirma que revisaste los objetivos y materiales de ${unidad.titulo}. Al aprobar, el contenido quedara disponible para los estudiantes asignados."
                    } else {
                        "Cambiar ${unidad.titulo} al estado ${estado.replace("_", " ")}?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        cambioEstado = null

                        if (estado == "APROBACION_INTEGRAL") {
                            vm.aprobarUnidad(unidad.id)
                        } else {
                            vm.cambiarEstadoUnidad(unidad.id, estado)
                        }
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        cambioEstado = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun FormularioUnidadDialog(
    unidad: UnidadDto?,
    asignaturaId: Long,
    onCerrar: () -> Unit,
    onGuardar: (UnidadRequestDto) -> Unit
) {

    var titulo by remember {
        mutableStateOf(unidad?.titulo.orEmpty())
    }

    var descripcion by remember {
        mutableStateOf(unidad?.descripcion.orEmpty())
    }

    var orden by remember {
        mutableStateOf(
            (unidad?.orden ?: 1).toString()
        )
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(
                if (unidad == null) {
                    "Nueva unidad"
                } else {
                    "Editar unidad"
                }
            )
        },
        text = {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Titulo de la unidad") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripcion") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = orden,
                    onValueChange = {
                        if (it.all(Char::isDigit)) {
                            orden = it
                        }
                    },
                    label = { Text("Numero de unidad") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (unidad != null) {
                    Text(
                        "Al editar, la unidad volvera a borrador.",
                        color = WarningColor,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {

            TextButton(
                onClick = {

                    onGuardar(
                        UnidadRequestDto(
                            asignaturaId = asignaturaId,
                            titulo = titulo.trim(),
                            descripcion = descripcion.trim()
                                .ifBlank { null },
                            orden = orden.toIntOrNull() ?: 1
                        )
                    )
                },
                enabled =
                    titulo.isNotBlank() &&
                    (orden.toIntOrNull() ?: 0) > 0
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