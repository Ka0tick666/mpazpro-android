package com.duoc.mpazpro.ui.screens.utp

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
import com.duoc.mpazpro.ui.components.SelectorCurricular
import com.duoc.mpazpro.ui.components.EstadoContenido
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.viewmodel.UtpViewModel
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtpCargarMaterialScreen(
    state: UtpUiState,
    vm: UtpViewModel,
    onBack: () -> Unit,
    material: MaterialDto? = null
) {
    val context = LocalContext.current

    var titulo by rememberSaveable(material?.id) {
        mutableStateOf(material?.titulo.orEmpty())
    }

    var contenido by rememberSaveable(material?.id) {
        mutableStateOf(material?.contenido.orEmpty())
    }

    var ejemplo by rememberSaveable(material?.id) {
        mutableStateOf(material?.ejemploGuiado.orEmpty())
    }

    var instrucciones by rememberSaveable(material?.id) {
        mutableStateOf(material?.instrucciones.orEmpty())
    }

    var origen by rememberSaveable(material?.id) {
        mutableStateOf(material?.origenRecurso.orEmpty())
    }

    var orden by rememberSaveable(material?.id) {
        mutableStateOf(
            (material?.orden ?: 1).toString()
        )
    }

    var conservarImagen by rememberSaveable(material?.id) {
        mutableStateOf(true)
    }

    var conservarAudio by rememberSaveable(material?.id) {
        mutableStateOf(true)
    }

    val imagenUrl = state.imagen?.url
        ?: material?.imagenUrl?.takeIf { conservarImagen }

    val audioUrl = state.audio?.url
        ?: material?.audioUrl?.takeIf { conservarAudio }

    val objetivoId = material?.objetivoId
        ?: state.objetivoSeleccionado?.id

    val guardado = state.materialGuardado

    val editable =
        !state.isLoading &&
        guardado == null &&
        (
            material == null ||
            material.estado == "BORRADOR" ||
            material.estado == "RECHAZADO"
        )

    val valido =
        objetivoId != null &&
        titulo.isNotBlank() &&
        contenido.isNotBlank() &&
        (orden.toIntOrNull() ?: 0) > 0 &&
        (
            (imagenUrl == null && audioUrl == null) ||
            origen.isNotBlank()
        )

    val imagenLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                vm.cargarImagen(
                    context.applicationContext,
                    it
                )
            }
        }

    val audioLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                vm.cargarAudio(
                    context.applicationContext,
                    it
                )
            }
        }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (material == null) {
                            "Cargar material"
                        } else {
                            "Editar material"
                        }
                    )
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
                    containerColor = HistoriaBackground
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.LibraryBooks,
                        contentDescription = null,
                        tint = UtpColor,
                        modifier = Modifier.size(36.dp)
                    )

                    Text(
                        "Material educativo",
                        style = MaterialTheme.typography.titleLarge,
                        color = UtpColor
                    )

                    Text(
                        "Crea contenido de aprendizaje para primero basico."
                    )
                }
            }

            if (material == null) {

                SelectorCurricular(
                    state = state,
                    vm = vm,
                    habilitado = editable
                )

            } else {

                EstadoContenido(
                    guardado?.estado ?: material.estado
                )

                material.observacionRevision?.let {
                    Text(
                        "Observacion: $it",
                        color = WarningColor
                    )
                }
            }

            HorizontalDivider()

            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Titulo del material") },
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
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                state.imagen?.nombreOriginal
                    ?: if (imagenUrl != null) {
                        "Imagen existente"
                    } else {
                        "Sin imagen seleccionada"
                    },
                color = TextSecondary
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        imagenLauncher.launch("image/*")
                    },
                    enabled = editable,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Image, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Cargar imagen")
                }

                if (imagenUrl != null) {
                    IconButton(
                        onClick = {
                            conservarImagen = false
                            vm.quitarImagen()
                        },
                        enabled = editable
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            "Quitar imagen",
                            tint = ErrorColor
                        )
                    }
                }
            }

            Text(
                state.audio?.nombreOriginal
                    ?: if (audioUrl != null) {
                        "Audio existente"
                    } else {
                        "Sin audio seleccionado"
                    },
                color = TextSecondary
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        audioLauncher.launch("audio/*")
                    },
                    enabled = editable,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Headphones, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Cargar audio")
                }

                if (audioUrl != null) {
                    IconButton(
                        onClick = {
                            conservarAudio = false
                            vm.quitarAudio()
                        },
                        enabled = editable
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            "Quitar audio",
                            tint = ErrorColor
                        )
                    }
                }
            }

            OutlinedTextField(
                value = origen,
                onValueChange = { origen = it },
                label = { Text("Origen de los recursos") },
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
                label = { Text("Orden del material") },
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

                        val id = objetivoId

                        if (id != null) {
                            vm.guardarMaterial(
                                MaterialRequestDto(
                                    objetivoId = id,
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
                                ),
                                material?.id
                            )
                        }
                    },
                    enabled = editable && valido,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UtpColor
                    )
                ) {
                    Icon(Icons.Default.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Guardar material")
                }

            } else {

                EstadoContenido(guardado.estado)

                if (
                    guardado.estado == "BORRADOR" ||
                    guardado.estado == "RECHAZADO"
                ) {

                    Button(
                        onClick = {
                            vm.enviarRevision(guardado.id)
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UtpColor
                        )
                    ) {
                        Text("Enviar a revision")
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
}