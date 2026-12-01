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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.viewmodel.DocenteUiState
import com.duoc.mpazpro.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InformePedagogicoScreen(
    state: DocenteUiState,
    onValidar: () -> Unit,
    onBack: () -> Unit
) {
    val informe = state.informeSeleccionado
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mensajeExportacion by remember {
        mutableStateOf<String?>(null)
    }

    var errorExportacion by remember {
        mutableStateOf(false)
    }

    val exportar =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("text/plain")
        ) { uri ->

            if (uri != null && informe != null) {

                val contenido = """
                    MPAZ PRO - INFORME PEDAGOGICO
                    Escuela Escritora Marcela Paz
                    Primero basico

                    Informe: ${informe.id}
                    Estudiante: ${informe.estudiante}
                    Docente: ${informe.docente}
                    Asignatura: ${informe.asignatura}
                    Objetivo: ${informe.objetivo}

                    RESULTADOS
                    Correctas: ${informe.respuestasCorrectas}
                    Incorrectas: ${informe.respuestasIncorrectas}
                    Rendimiento: ${informe.rendimiento}%

                    FORTALEZAS
                    ${informe.fortalezas.orEmpty()}

                    CONTENIDOS POR REFORZAR
                    ${informe.contenidosPorReforzar.orEmpty()}

                    OBSERVACION DOCENTE
                    ${informe.observacionDocente.orEmpty()}

                    Estado: ${informe.estado}
                    Generacion: ${informe.fechaGeneracion.orEmpty()}
                    Validacion: ${informe.fechaValidacion.orEmpty()}

                    Documento pedagogico de demostracion.
                    No constituye un diagnostico clinico.
                """.trimIndent()

                scope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            val salida = context.contentResolver
                                .openOutputStream(uri)
                                ?: error("No se pudo abrir el archivo")

                            salida.use {
                                it.write(
                                    contenido.toByteArray(
                                        Charsets.UTF_8
                                    )
                                )
                            }
                        }

                        errorExportacion = false
                        mensajeExportacion =
                            "Informe exportado correctamente."

                    } catch (e: CancellationException) {
                        throw e

                    } catch (e: Exception) {
                        errorExportacion = true
                        mensajeExportacion =
                            "No se pudo exportar el informe."
                    }
                }
            }
        }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Informe pedagogico") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
            if (state.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            state.errorMessage?.let {
                Text(it, color = ErrorColor)
            }

            if (informe != null) {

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
                            "Informe #${informe.id}",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(informe.estudiante)
                        Text(informe.asignatura)
                        Text(informe.objetivo)

                        Text(
                            informe.estado.replace("_", " "),
                            color = DocenteColor
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceWhite
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Rendimiento",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "${informe.rendimiento.toInt()}%",
                            style = MaterialTheme.typography.headlineLarge,
                            color = DocenteColor
                        )

                        LinearProgressIndicator(
                            progress = {
                                (informe.rendimiento / 100.0)
                                    .toFloat()
                                    .coerceIn(0f, 1f)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            color = DocenteColor
                        )

                        Text(
                            "Respuestas correctas: ${informe.respuestasCorrectas}",
                            color = SuccessColor
                        )

                        Text(
                            "Respuestas incorrectas: ${informe.respuestasIncorrectas}",
                            color = ErrorColor
                        )
                    }
                }

                SeccionInforme(
                    titulo = "Fortalezas",
                    contenido = informe.fortalezas
                        ?: "Sin fortalezas registradas."
                )

                SeccionInforme(
                    titulo = "Contenidos por reforzar",
                    contenido = informe.contenidosPorReforzar
                        ?: "Sin contenidos pendientes registrados."
                )

                SeccionInforme(
                    titulo = "Observacion docente",
                    contenido = informe.observacionDocente
                        ?: "Pendiente de validacion."
                )

                Text(
                    "Docente: ${informe.docente}",
                    color = TextSecondary
                )

                informe.fechaGeneracion?.let {
                    Text(
                        "Generado: ${it.replace("T", " ").take(16)}",
                        color = TextSecondary
                    )
                }

                informe.fechaValidacion?.let {
                    Text(
                        "Validado: ${it.replace("T", " ").take(16)}",
                        color = TextSecondary
                    )
                }

                if (informe.estado != "VALIDADO") {
                    Button(
                        onClick = onValidar,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DocenteColor
                        )
                    ) {
                        Icon(Icons.Default.CheckCircle, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Validar informe")
                    }
                }

                OutlinedButton(
                    onClick = {
                        exportar.launch(
                            "informe_mpazpro_${informe.id}.txt"
                        )
                    },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Download, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Descargar informe")
                }

                mensajeExportacion?.let {
                    Text(
                        it,
                        color = if (errorExportacion) {
                            ErrorColor
                        } else {
                            SuccessColor
                        }
                    )
                }

                Text(
                    "Informe de apoyo pedagogico. No constituye un diagnostico clinico.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SeccionInforme(
    titulo: String,
    contenido: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium,
                color = DocenteColor
            )

            Text(contenido)
        }
    }
}