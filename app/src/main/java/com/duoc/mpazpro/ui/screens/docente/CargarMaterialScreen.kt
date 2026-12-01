package com.duoc.mpazpro.ui.screens.docente

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.MaterialRequestDto
import com.duoc.mpazpro.ui.components.SelectorOpciones
import com.duoc.mpazpro.viewmodel.DocenteUiState
import com.duoc.mpazpro.viewmodel.DocenteViewModel
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CargarMaterialScreen(
    state: DocenteUiState,
    vm: DocenteViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var titulo by rememberSaveable {
        mutableStateOf("")
    }

    var contenido by rememberSaveable {
        mutableStateOf("")
    }

    var ejemplo by rememberSaveable {
        mutableStateOf("")
    }

    var instrucciones by rememberSaveable {
        mutableStateOf("")
    }

    var origen by rememberSaveable {
        mutableStateOf("")
    }

    var orden by rememberSaveable {
        mutableStateOf("1")
    }

    var confirmarRevision by remember {
        mutableStateOf(false)
    }

    val imagenLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                vm.cargarImagen(context.applicationContext, it)
            }
        }

    val audioLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                vm.cargarAudio(context.applicationContext, it)
            }
        }

    val guardado = state.materialGuardado

    val editable =
        !state.isLoading && guardado == null

    val formularioValido =
        state.objetivoSeleccionado != null &&
        titulo.isNotBlank() &&
        contenido.isNotBlank() &&
        (orden.toIntOrNull() ?: 0) > 0 &&
        (
            (state.imagen == null && state.audio == null) ||
            origen.isNotBlank()
        )

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text("Cargar material")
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
                    Text(
                        "Nuevo material educativo",
                        style = MaterialTheme.typography.titleLarge,
                        color = DocenteColor
                    )

                    Text(
                        "Prepara contenido para estudiantes de primero basico."
                    )
                }
            }

            Text(
                "Informacion curricular",
                style = MaterialTheme.typography.titleMedium
            )

            SelectorOpciones(
                etiqueta = "Asignatura",
                opciones = state.asignaturas,
                seleccion = state.asignaturaSeleccionada,
                obtenerTexto = { it.nombre },
                habilitado = editable,
                onSeleccionar = vm::seleccionarAsignatura
            )

            SelectorOpciones(
                etiqueta = "Unidad",
                opciones = state.unidades,
                seleccion = state.unidadSeleccionada,
                obtenerTexto = { it.titulo },
                habilitado = editable,
                onSeleccionar = vm::seleccionarUnidad
            )

            SelectorOpciones(
                etiqueta = "Objetivo de aprendizaje",
                opciones = state.objetivos,
                seleccion = state.objetivoSeleccionado,
                obtenerTexto = { it.titulo },
                habilitado = editable,
                onSeleccionar = vm::seleccionarObjetivo
            )

            HorizontalDivider()

            Text(
                "Contenido de la leccion",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Titulo") },
                enabled = editable,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = contenido,
                onValueChange = { contenido = it },
                label = { Text("Contenido educativo") },
                enabled = editable,
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ejemplo,
                onValueChange = { ejemplo = it },
                label = { Text("Ejemplo guiado") },
                enabled = editable,
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = instrucciones,
                onValueChange = { instrucciones = it },
                label = { Text("Instrucciones") },
                enabled = editable,
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            Text(
                "Recursos multimedia",
                style = MaterialTheme.typography.titleMedium
            )

            TarjetaArchivoDocente(
                titulo = "Imagen educativa",
                nombreArchivo = state.imagen?.nombreOriginal,
                esImagen = true,
                habilitado = editable,
                onSeleccionar = {
                    imagenLauncher.launch("image/*")
                },
                onEliminar = vm::quitarImagen
            )

            TarjetaArchivoDocente(
                titulo = "Audio educativo",
                nombreArchivo = state.audio?.nombreOriginal,
                esImagen = false,
                habilitado = editable,
                onSeleccionar = {
                    audioLauncher.launch("audio/*")
                },
                onEliminar = vm::quitarAudio
            )

            OutlinedTextField(
                value = origen,
                onValueChange = { origen = it },
                label = { Text("Origen del recurso") },
                placeholder = {
                    Text("Elaboracion propia o fuente autorizada")
                },
                enabled = editable,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = orden,
                onValueChange = {
                    if (it.all(Char::isDigit)) {
                        orden = it
                    }
                },
                label = { Text("Orden de la leccion") },
                enabled = editable,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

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

            if (guardado == null) {

                Button(
                    onClick = {

                        val objetivo =
                            state.objetivoSeleccionado

                        if (objetivo != null) {

                            vm.guardarMaterial(
                                MaterialRequestDto(
                                    objetivoId = objetivo.id,
                                    titulo = titulo.trim(),
                                    contenido = contenido.trim(),
                                    imagenUrl = state.imagen?.url,
                                    audioUrl = state.audio?.url,
                                    ejemploGuiado = ejemplo.trim()
                                        .ifBlank { null },
                                    instrucciones = instrucciones.trim()
                                        .ifBlank { null },
                                    origenRecurso = origen.trim()
                                        .ifBlank { null },
                                    orden = orden.toIntOrNull() ?: 1
                                )
                            )
                        }
                    },
                    enabled = editable && formularioValido,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DocenteColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(Icons.Default.Save, null)

                    Spacer(Modifier.width(8.dp))

                    Text("Guardar material")
                }

            } else {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MatematicaBackground
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Material guardado",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(guardado.titulo)

                        Text(
                            "Estado: ${guardado.estado}",
                            color = DocenteColor
                        )
                    }
                }

                if (
                    guardado.estado == "BORRADOR" ||
                    guardado.estado == "RECHAZADO"
                ) {
                    Button(
                        onClick = {
                            confirmarRevision = true
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DocenteColor
                        )
                    ) {
                        Icon(Icons.Default.Send, null)

                        Spacer(Modifier.width(8.dp))

                        Text("Enviar a revision UTP")
                    }
                }

                OutlinedButton(
                    onClick = onBack,
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Volver")
                }
            }
        }
    }

    if (confirmarRevision && guardado != null) {

        AlertDialog(
            onDismissRequest = {
                confirmarRevision = false
            },
            title = {
                Text("Enviar a revision")
            },
            text = {
                Text(
                    "El jefe UTP revisara el material antes de autorizar su publicacion."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarRevision = false
                        vm.enviarRevision(guardado.id)
                    }
                ) {
                    Text("Enviar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmarRevision = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaArchivoDocente(
    titulo: String,
    nombreArchivo: String?,
    esImagen: Boolean,
    habilitado: Boolean,
    onSeleccionar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (esImagen) {
                        Icons.Default.Image
                    } else {
                        Icons.Default.Headphones
                    },
                    contentDescription = null,
                    tint = DocenteColor,
                    modifier = Modifier.size(32.dp)
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        titulo,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        nombreArchivo ?: "Ningun archivo seleccionado",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (nombreArchivo != null) {
                    IconButton(
                        onClick = onEliminar,
                        enabled = habilitado
                    ) {
                        Icon(Icons.Default.Close, "Quitar archivo")
                    }
                }
            }

            OutlinedButton(
                onClick = onSeleccionar,
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Upload, null)

                Spacer(Modifier.width(8.dp))

                Text(
                    if (nombreArchivo == null) {
                        "Seleccionar archivo"
                    } else {
                        "Cambiar archivo"
                    }
                )
            }

            Text(
                "Tamano maximo: 20 MB",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}