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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.viewmodel.DocenteUiState
import com.duoc.mpazpro.viewmodel.DocenteViewModel
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarMaterialScreen(
    material: MaterialDto,
    state: DocenteUiState,
    vm: DocenteViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var titulo by rememberSaveable(material.id) {
        mutableStateOf(material.titulo)
    }

    var contenido by rememberSaveable(material.id) {
        mutableStateOf(material.contenido)
    }

    var ejemplo by rememberSaveable(material.id) {
        mutableStateOf(material.ejemploGuiado.orEmpty())
    }

    var instrucciones by rememberSaveable(material.id) {
        mutableStateOf(material.instrucciones.orEmpty())
    }

    var origen by rememberSaveable(material.id) {
        mutableStateOf(material.origenRecurso.orEmpty())
    }

    var orden by rememberSaveable(material.id) {
        mutableStateOf(material.orden.toString())
    }

    var conservarImagen by rememberSaveable(material.id) {
        mutableStateOf(true)
    }

    var conservarAudio by rememberSaveable(material.id) {
        mutableStateOf(true)
    }

    val imagenUrl = state.imagen?.url
        ?: material.imagenUrl?.takeIf { conservarImagen }

    val audioUrl = state.audio?.url
        ?: material.audioUrl?.takeIf { conservarAudio }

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
        ?.takeIf { it.id == material.id }

    val editable =
        !state.isLoading &&
        guardado == null &&
        (
            material.estado == "BORRADOR" ||
            material.estado == "RECHAZADO"
        )

    val valido =
        titulo.isNotBlank() &&
        contenido.isNotBlank() &&
        (orden.toIntOrNull() ?: 0) > 0 &&
        (
            (imagenUrl == null && audioUrl == null) ||
            origen.isNotBlank()
        )

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Editar material") },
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
            Text(
                "Modificar contenido",
                style = MaterialTheme.typography.headlineMedium
            )

            if (!material.observacionRevision.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            "Observaciones de UTP",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            material.observacionRevision.orEmpty()
                        )
                    }
                }
            }

            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Titulo") },
                enabled = editable,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = contenido,
                onValueChange = { contenido = it },
                label = { Text("Contenido educativo") },
                minLines = 4,
                enabled = editable,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ejemplo,
                onValueChange = { ejemplo = it },
                label = { Text("Ejemplo guiado") },
                minLines = 3,
                enabled = editable,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = instrucciones,
                onValueChange = { instrucciones = it },
                label = { Text("Instrucciones") },
                minLines = 2,
                enabled = editable,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            Text(
                "Recursos multimedia",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                state.imagen?.nombreOriginal
                    ?: if (imagenUrl != null) {
                        "Imagen existente"
                    } else {
                        "Sin imagen"
                    }
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        imagenLauncher.launch("image/*")
                    },
                    enabled = editable,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cambiar imagen")
                }

                if (imagenUrl != null) {
                    TextButton(
                        onClick = {
                            conservarImagen = false
                            vm.quitarImagen()
                        },
                        enabled = editable
                    ) {
                        Text("Quitar")
                    }
                }
            }

            Text(
                state.audio?.nombreOriginal
                    ?: if (audioUrl != null) {
                        "Audio existente"
                    } else {
                        "Sin audio"
                    }
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        audioLauncher.launch("audio/*")
                    },
                    enabled = editable,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cambiar audio")
                }

                if (audioUrl != null) {
                    TextButton(
                        onClick = {
                            conservarAudio = false
                            vm.quitarAudio()
                        },
                        enabled = editable
                    ) {
                        Text("Quitar")
                    }
                }
            }

            OutlinedTextField(
                value = origen,
                onValueChange = { origen = it },
                label = { Text("Origen del recurso") },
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
                label = { Text("Orden") },
                enabled = editable,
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
                        vm.editarMaterial(
                            material.id,
                            MaterialRequestDto(
                                objetivoId = material.objetivoId,
                                titulo = titulo.trim(),
                                contenido = contenido.trim(),
                                imagenUrl = imagenUrl,
                                audioUrl = audioUrl,
                                ejemploGuiado = ejemplo.trim()
                                    .ifBlank { null },
                                instrucciones = instrucciones.trim()
                                    .ifBlank { null },
                                origenRecurso = origen.trim()
                                    .ifBlank { null },
                                orden = orden.toIntOrNull() ?: 1
                            )
                        )
                    },
                    enabled = editable && valido,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DocenteColor
                    )
                ) {
                    Text("Guardar cambios")
                }
            } else {

                Text("Estado: ${guardado.estado}")

                if (
                    guardado.estado == "BORRADOR" ||
                    guardado.estado == "RECHAZADO"
                ) {
                    Button(
                        onClick = {
                            vm.enviarRevision(guardado.id)
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enviar a revision UTP")
                    }
                }

                OutlinedButton(
                    onClick = onBack,
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Volver a mis materiales")
                }
            }
        }
    }
}