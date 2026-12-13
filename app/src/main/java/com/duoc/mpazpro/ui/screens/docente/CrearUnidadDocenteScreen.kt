package com.duoc.mpazpro.ui.screens.docente

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.ui.components.SelectorOpciones
import com.duoc.mpazpro.ui.theme.*
import com.duoc.mpazpro.viewmodel.DocenteUiState
import com.duoc.mpazpro.viewmodel.DocenteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearUnidadDocenteScreen(
    state: DocenteUiState,
    vm: DocenteViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var asignaturaId by rememberSaveable { mutableStateOf<Long?>(null) }
    var estudianteId by rememberSaveable { mutableStateOf<Long?>(null) }

    var titulo by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var orden by rememberSaveable { mutableStateOf("4") }

    var codigo by rememberSaveable { mutableStateOf("") }
    var objetivo by rememberSaveable { mutableStateOf("") }
    var descripcionObjetivo by rememberSaveable { mutableStateOf("") }

    var tituloMaterial by rememberSaveable { mutableStateOf("") }
    var contenido by rememberSaveable { mutableStateOf("") }
    var ejemplo by rememberSaveable { mutableStateOf("") }
    var instrucciones by rememberSaveable { mutableStateOf("") }
    var origen by rememberSaveable { mutableStateOf("Elaboracion propia") }
    var intentos by rememberSaveable { mutableStateOf("3") }

    var confirmar by remember { mutableStateOf(false) }

    val imagenLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { vm.cargarImagen(context, it) }
    }

    val audioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { vm.cargarAudio(context, it) }
    }

    val asignatura = state.asignaturas.find { it.id == asignaturaId }
    val estudiante = state.estudiantes.find { it.id == estudianteId }

    val guardada = state.mensaje?.contains(
        "asignada y enviada a revision UTP"
    ) == true

    val habilitado = !state.isLoading && !guardada

    val valido = asignatura != null &&
        estudiante != null &&
        titulo.isNotBlank() &&
        titulo.length <= 150 &&
        descripcion.length <= 1000 &&
        (orden.toIntOrNull() ?: 0) > 0 &&
        codigo.isNotBlank() &&
        codigo.length <= 50 &&
        objetivo.isNotBlank() &&
        objetivo.length <= 200 &&
        descripcionObjetivo.isNotBlank() &&
        tituloMaterial.isNotBlank() &&
        tituloMaterial.length <= 200 &&
        contenido.isNotBlank() &&
        (intentos.toIntOrNull() ?: 0) in 1..10

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Crear unidad completa") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                "Nueva unidad de aprendizaje",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                "Completa el contenido y asignalo al estudiante. UTP debera autorizarlo antes de que sea visible.",
                color = TextSecondary
            )

            SeccionUnidad("1. Datos de la unidad")

            SelectorOpciones(
                etiqueta = "Asignatura",
                opciones = state.asignaturas,
                seleccion = asignatura,
                obtenerTexto = { it.nombre },
                habilitado = habilitado,
                onSeleccionar = { asignaturaId = it.id }
            )

            CampoUnidad("Nombre de la unidad", titulo, habilitado) {
                titulo = it.take(150)
            }

            CampoUnidad("Descripcion", descripcion, habilitado, 3) {
                descripcion = it.take(1000)
            }

            CampoUnidad("Numero de unidad", orden, habilitado) {
                orden = it.filter(Char::isDigit)
            }

            SeccionUnidad("2. Objetivo de aprendizaje")

            CampoUnidad("Codigo del objetivo", codigo, habilitado) {
                codigo = it.take(50)
            }

            CampoUnidad("Titulo del objetivo", objetivo, habilitado) {
                objetivo = it.take(200)
            }

            CampoUnidad(
                "Descripcion del objetivo",
                descripcionObjetivo,
                habilitado,
                3
            ) {
                descripcionObjetivo = it
            }

            SeccionUnidad("3. Material educativo")

            CampoUnidad("Titulo del material", tituloMaterial, habilitado) {
                tituloMaterial = it.take(200)
            }

            CampoUnidad("Contenido educativo", contenido, habilitado, 4) {
                contenido = it
            }

            CampoUnidad("Ejemplo guiado", ejemplo, habilitado, 2) {
                ejemplo = it
            }

            CampoUnidad("Instrucciones", instrucciones, habilitado, 2) {
                instrucciones = it
            }

            CampoUnidad("Origen del recurso", origen, habilitado) {
                origen = it.take(500)
            }

            OutlinedButton(
                onClick = { imagenLauncher.launch("image/*") },
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (state.imagen == null)
                        "Adjuntar imagen"
                    else
                        "Cambiar imagen adjunta"
                )
            }

            if (state.imagen != null) {
                TextButton(
                    onClick = { vm.quitarImagen() },
                    enabled = habilitado
                ) {
                    Text("Quitar imagen")
                }
            }

            OutlinedButton(
                onClick = { audioLauncher.launch("audio/*") },
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (state.audio == null)
                        "Adjuntar audio"
                    else
                        "Cambiar audio adjunto"
                )
            }

            if (state.audio != null) {
                TextButton(
                    onClick = { vm.quitarAudio() },
                    enabled = habilitado
                ) {
                    Text("Quitar audio")
                }
            }

            SeccionUnidad("4. Asignar estudiante")

            SelectorOpciones(
                etiqueta = "Estudiante",
                opciones = state.estudiantes,
                seleccion = estudiante,
                obtenerTexto = { "${it.nombre} ${it.apellido}" },
                habilitado = habilitado,
                onSeleccionar = { estudianteId = it.id }
            )

            CampoUnidad("Maximo de intentos", intentos, habilitado) {
                intentos = it.filter(Char::isDigit)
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
                onClick = { confirmar = true },
                enabled = valido && habilitado,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DocenteColor
                )
            ) {
                Text("Asignar y enviar a UTP")
            }

            if (guardada) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Volver al inicio")
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (confirmar && valido) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Confirmar asignacion") },
            text = {
                Text(
                    "La unidad quedara asignada a ${estudiante?.nombre}, pendiente de autorizacion UTP."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmar = false

                        vm.crearUnidadCompleta(
                            UnidadCompletaRequestDto(
                                asignaturaId = asignaturaId!!,
                                titulo = titulo.trim(),
                                descripcion = descripcion.trim(),
                                orden = orden.toInt(),
                                codigoObjetivo = codigo.trim(),
                                tituloObjetivo = objetivo.trim(),
                                descripcionObjetivo = descripcionObjetivo.trim(),
                                tituloMaterial = tituloMaterial.trim(),
                                contenido = contenido.trim(),
                                imagenUrl = state.imagen?.url,
                                audioUrl = state.audio?.url,
                                ejemploGuiado = ejemplo.trim(),
                                instrucciones = instrucciones.trim(),
                                origenRecurso = origen.trim(),
                                estudianteId = estudianteId!!,
                                maxIntentos = intentos.toInt()
                            )
                        )
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SeccionUnidad(titulo: String) {
    HorizontalDivider()
    Text(
        titulo,
        color = DocenteColor,
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
private fun CampoUnidad(
    etiqueta: String,
    valor: String,
    habilitado: Boolean,
    lineas: Int = 1,
    cambiar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = cambiar,
        label = { Text(etiqueta) },
        enabled = habilitado,
        minLines = lineas,
        modifier = Modifier.fillMaxWidth()
    )
}