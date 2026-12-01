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
import com.duoc.mpazpro.ui.components.SelectorCurricular
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.viewmodel.UtpViewModel
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionObjetivosScreen(
    state: UtpUiState,
    vm: UtpViewModel,
    onBack: () -> Unit
) {

    var mostrarFormulario by remember {
        mutableStateOf(false)
    }

    var seleccionado by remember {
        mutableStateOf<ObjetivoDto?>(null)
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Objetivos de aprendizaje") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(
                        enabled = !state.isLoading,
                        onClick = {
                            state.unidadSeleccionada?.let {
                                vm.seleccionarUnidad(it)
                            } ?: vm.cargarAsignaturas()
                        }
                    ) {
                        Icon(Icons.Default.Refresh, "Actualizar")
                    }
                }
            )
        },
        floatingActionButton = {

            if (state.unidadSeleccionada != null) {

                ExtendedFloatingActionButton(
                    onClick = {
                        if (!state.isLoading) {
                            seleccionado = null
                            mostrarFormulario = true
                        }
                    },
                    containerColor = UtpColor,
                    contentColor = TextWhite,
                    icon = {
                        Icon(Icons.Default.Add, null)
                    },
                    text = {
                        Text("Nuevo objetivo")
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
                    mostrarUnidad = true,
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
                state.objetivos.isEmpty() &&
                !state.isLoading &&
                state.unidadSeleccionada != null
            ) {
                item {
                    Text(
                        "Esta unidad no tiene objetivos registrados.",
                        color = TextSecondary
                    )
                }
            }

            items(
                state.objetivos,
                key = { it.id }
            ) { objetivo ->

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
                                Icons.Default.Flag,
                                contentDescription = null,
                                tint = UtpColor,
                                modifier = Modifier.size(32.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    objetivo.codigo.orEmpty(),
                                    color = UtpColor,
                                    style = MaterialTheme.typography.labelLarge
                                )

                                Text(
                                    objetivo.titulo,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        Text(
                            if (objetivo.activo) {
                                "Activo"
                            } else {
                                "Inactivo"
                            },
                            color = if (objetivo.activo) {
                                SuccessColor
                            } else {
                                TextSecondary
                            }
                        )

                        objetivo.descripcion?.let {
                            Text(it)
                        }

                        objetivo.eje?.let {
                            Text(
                                "Eje: $it",
                                color = TextSecondary
                            )
                        }

                        objetivo.referenciaCurricular?.let {
                            Text(
                                "Referencia: $it",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        objetivo.versionCurricular?.let {
                            Text(
                                "Version: $it",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                seleccionado = objetivo
                                mostrarFormulario = true
                            },
                            enabled = !state.isLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Edit, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Editar objetivo")
                        }
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {

        val unidad = state.unidadSeleccionada

        if (unidad != null) {

            FormularioObjetivoDialog(
                objetivo = seleccionado,
                unidadId = unidad.id,
                onCerrar = {
                    mostrarFormulario = false
                },
                onGuardar = { solicitud ->

                    vm.guardarObjetivo(
                        solicitud,
                        seleccionado?.id
                    )

                    mostrarFormulario = false
                }
            )
        }
    }
}

@Composable
private fun FormularioObjetivoDialog(
    objetivo: ObjetivoDto?,
    unidadId: Long,
    onCerrar: () -> Unit,
    onGuardar: (ObjetivoRequestDto) -> Unit
) {

    var codigo by remember {
        mutableStateOf(objetivo?.codigo.orEmpty())
    }

    var titulo by remember {
        mutableStateOf(objetivo?.titulo.orEmpty())
    }

    var descripcion by remember {
        mutableStateOf(objetivo?.descripcion.orEmpty())
    }

    var eje by remember {
        mutableStateOf(objetivo?.eje.orEmpty())
    }

    var referencia by remember {
        mutableStateOf(
            objetivo?.referenciaCurricular.orEmpty()
        )
    }

    var version by remember {
        mutableStateOf(
            objetivo?.versionCurricular.orEmpty()
        )
    }

    var activo by remember {
        mutableStateOf(objetivo?.activo ?: true)
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(
                if (objetivo == null) {
                    "Nuevo objetivo"
                } else {
                    "Editar objetivo"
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
                    value = codigo,
                    onValueChange = { codigo = it },
                    label = { Text("Codigo OA") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Titulo del objetivo") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripcion del OA") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = eje,
                    onValueChange = { eje = it },
                    label = { Text("Eje curricular") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = referencia,
                    onValueChange = { referencia = it },
                    label = { Text("Referencia curricular") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = version,
                    onValueChange = { version = it },
                    label = { Text("Version curricular") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        "Objetivo activo",
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = activo,
                        onCheckedChange = { activo = it }
                    )
                }
            }
        },
        confirmButton = {

            TextButton(
                onClick = {

                    onGuardar(
                        ObjetivoRequestDto(
                            unidadId = unidadId,
                            codigo = codigo.trim(),
                            titulo = titulo.trim(),
                            descripcion = descripcion.trim()
                                .ifBlank { null },
                            eje = eje.trim()
                                .ifBlank { null },
                            referenciaCurricular = referencia.trim()
                                .ifBlank { null },
                            versionCurricular = version.trim()
                                .ifBlank { null },
                            activo = activo
                        )
                    )
                },
                enabled =
                    codigo.isNotBlank() &&
                    titulo.isNotBlank() &&
                    descripcion.isNotBlank()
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