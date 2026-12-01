package com.duoc.mpazpro.ui.screens.utp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.ui.components.*
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.viewmodel.UtpViewModel
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearActividadScreen(
    state: UtpUiState,
    vm: UtpViewModel,
    onBack: () -> Unit,
    tipo: String = "PRACTICA"
) {

    val esEvaluacion = tipo == "EVALUACION"

    val nombreTipo = when (tipo) {
        "DESAFIO" -> "Desafios"
        "EVALUACION" -> "Evaluaciones"
        else -> "Actividades"
    }

    var mostrarFormulario by remember {
        mutableStateOf(false)
    }

    var titulo by remember {
        mutableStateOf("")
    }

    var instrucciones by remember {
        mutableStateOf("")
    }

    var dificultad by remember {
        mutableStateOf(1)
    }

    var maxIntentos by remember {
        mutableStateOf(3)
    }

    var orden by remember {
        mutableStateOf("1")
    }

    var preguntas by remember {
        mutableStateOf(
            listOf(PreguntaFormulario())
        )
    }

    var confirmarGuardar by remember {
        mutableStateOf(false)
    }

    var cambioEstado by remember {
        mutableStateOf<Pair<Long, String>?>(null)
    }

    val objetivo = state.objetivoSeleccionado

    LaunchedEffect(objetivo?.id, tipo) {

        mostrarFormulario = false

        if (objetivo != null) {
            if (esEvaluacion) {
                vm.cargarEvaluaciones()
            } else {
                vm.cargarActividades()
            }
        }
    }

    val formularioValido =
        objetivo != null &&
        titulo.isNotBlank() &&
        preguntas.isNotEmpty() &&
        preguntas.all { it.esValida() } &&
        (
            esEvaluacion ||
            (orden.toIntOrNull() ?: 0) > 0
        )

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text(nombreTipo) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(
                        enabled =
                            !state.isLoading && objetivo != null,
                        onClick = {
                            if (esEvaluacion) {
                                vm.cargarEvaluaciones()
                            } else {
                                vm.cargarActividades()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Refresh, "Actualizar")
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
                        Icons.Default.Assignment,
                        contentDescription = null,
                        tint = UtpColor,
                        modifier = Modifier.size(36.dp)
                    )

                    Text(
                        nombreTipo,
                        style = MaterialTheme.typography.titleLarge,
                        color = UtpColor
                    )

                    Text(
                        "Administra los ejercicios asociados a cada objetivo de aprendizaje."
                    )
                }
            }

            SelectorCurricular(
                state = state,
                vm = vm,
                habilitado = !mostrarFormulario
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

            if (objetivo != null) {

                if (!mostrarFormulario) {

                    Button(
                        onClick = {

                            titulo = ""
                            instrucciones = ""
                            dificultad = 1
                            maxIntentos = 3
                            orden = "1"

                            preguntas = listOf(
                                PreguntaFormulario()
                            )

                            vm.limpiarMensajes()
                            mostrarFormulario = true
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UtpColor
                        )
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Crear nuevo contenido")
                    }

                    HorizontalDivider()

                    Text(
                        "Contenido registrado",
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (esEvaluacion) {

                        if (
                            state.evaluaciones.isEmpty() &&
                            !state.isLoading
                        ) {
                            Text("No hay evaluaciones registradas.")
                        }

                        state.evaluaciones.forEach { evaluacion ->

                            TarjetaEjercicioUtp(
                                titulo = evaluacion.titulo,
                                estado = evaluacion.estado,
                                cantidad = evaluacion.preguntas.size,
                                detalle = "Intentos: ${evaluacion.maxIntentos}",
                                habilitado = !state.isLoading,
                                onEstado = {
                                    cambioEstado =
                                        evaluacion.id to it
                                }
                            )
                        }

                    } else {

                        val actividades =
                            state.actividades.filter {
                                it.tipo == tipo
                            }

                        if (
                            actividades.isEmpty() &&
                            !state.isLoading
                        ) {
                            Text("No hay ejercicios registrados.")
                        }

                        actividades.forEach { actividad ->

                            TarjetaEjercicioUtp(
                                titulo = actividad.titulo,
                                estado = actividad.estado,
                                cantidad = actividad.preguntas.size,
                                detalle = "Dificultad: ${actividad.dificultad}",
                                habilitado = !state.isLoading,
                                onEstado = {
                                    cambioEstado =
                                        actividad.id to it
                                }
                            )
                        }
                    }

                } else {

                    HorizontalDivider()

                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = {
                            Text("Titulo")
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = instrucciones,
                        onValueChange = {
                            instrucciones = it
                        },
                        label = {
                            Text("Instrucciones")
                        },
                        minLines = 3,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (esEvaluacion) {

                        SelectorOpciones(
                            etiqueta = "Maximo de intentos",
                            opciones = (1..10).toList(),
                            seleccion = maxIntentos,
                            obtenerTexto = {
                                "$it intentos"
                            },
                            habilitado = !state.isLoading,
                            onSeleccionar = {
                                maxIntentos = it
                            }
                        )

                    } else {

                        SelectorOpciones(
                            etiqueta = "Dificultad",
                            opciones = listOf(1, 2, 3),
                            seleccion = dificultad,
                            obtenerTexto = {
                                when (it) {
                                    1 -> "Inicial"
                                    2 -> "Intermedia"
                                    else -> "Avanzada"
                                }
                            },
                            habilitado = !state.isLoading,
                            onSeleccionar = {
                                dificultad = it
                            }
                        )

                        OutlinedTextField(
                            value = orden,
                            onValueChange = {
                                if (it.all(Char::isDigit)) {
                                    orden = it
                                }
                            },
                            label = {
                                Text("Orden")
                            },
                            enabled = !state.isLoading,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    EditorPreguntas(
                        preguntas = preguntas,
                        onChange = { preguntas = it },
                        habilitado = !state.isLoading
                    )

                    Button(
                        onClick = {
                            confirmarGuardar = true
                        },
                        enabled =
                            formularioValido &&
                            !state.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UtpColor
                        )
                    ) {
                        Icon(Icons.Default.Save, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Guardar contenido")
                    }

                    OutlinedButton(
                        onClick = {
                            mostrarFormulario = false
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancelar")
                    }
                }
            }
        }
    }

    LaunchedEffect(state.mensaje, state.isLoading) {

        if (
            !state.isLoading &&
            (
                state.mensaje == "Actividad guardada correctamente." ||
                state.mensaje == "Evaluacion guardada correctamente."
            )
        ) {
            mostrarFormulario = false
        }
    }

    if (confirmarGuardar && objetivo != null) {

        AlertDialog(
            onDismissRequest = {
                confirmarGuardar = false
            },
            title = {
                Text("Guardar contenido")
            },
            text = {
                Text(
                    "Se registraran ${preguntas.size} preguntas asociadas al objetivo ${objetivo.titulo}."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        confirmarGuardar = false

                        if (esEvaluacion) {

                            vm.guardarEvaluacion(
                                EvaluacionRequestDto(
                                    objetivoId = objetivo.id,
                                    titulo = titulo.trim(),
                                    instrucciones =
                                        instrucciones.trim()
                                            .ifBlank { null },
                                    maxIntentos = maxIntentos,
                                    preguntas = preguntas.map {
                                        it.toDto()
                                    }
                                )
                            )

                        } else {

                            vm.guardarActividad(
                                ActividadRequestDto(
                                    objetivoId = objetivo.id,
                                    titulo = titulo.trim(),
                                    instrucciones =
                                        instrucciones.trim()
                                            .ifBlank { null },
                                    tipo = tipo,
                                    dificultad = dificultad,
                                    orden =
                                        orden.toIntOrNull() ?: 1,
                                    preguntas = preguntas.map {
                                        it.toDto()
                                    }
                                )
                            )
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmarGuardar = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    cambioEstado?.let { (id, destino) ->

        AlertDialog(
            onDismissRequest = {
                cambioEstado = null
            },
            title = {
                Text("Cambiar estado")
            },
            text = {
                Text(
                    "Confirmas el cambio a ${
                        destino.replace("_", " ")
                    }?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        cambioEstado = null

                        if (esEvaluacion) {
                            vm.cambiarEstadoEvaluacion(
                                id,
                                destino
                            )
                        } else {
                            vm.cambiarEstadoActividad(
                                id,
                                destino
                            )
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
private fun TarjetaEjercicioUtp(
    titulo: String,
    estado: String,
    cantidad: Int,
    detalle: String,
    habilitado: Boolean,
    onEstado: (String) -> Unit
) {

    val destinos = when (estado) {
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
                titulo,
                style = MaterialTheme.typography.titleMedium
            )

            EstadoContenido(estado)

            Text("$cantidad preguntas")

            Text(
                detalle,
                color = TextSecondary
            )

            destinos.forEach { destino ->

                OutlinedButton(
                    onClick = {
                        onEstado(destino)
                    },
                    enabled = habilitado,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        when (destino) {
                            "EN_REVISION" ->
                                "Enviar a revision"

                            "AUTORIZADO" ->
                                "Autorizar"

                            "RECHAZADO" ->
                                "Rechazar"

                            "PUBLICADO" ->
                                "Publicar"

                            "DESHABILITADO" ->
                                "Deshabilitar"

                            "BORRADOR" ->
                                "Restaurar borrador"

                            else -> destino
                        }
                    )
                }
            }
        }
    }
}