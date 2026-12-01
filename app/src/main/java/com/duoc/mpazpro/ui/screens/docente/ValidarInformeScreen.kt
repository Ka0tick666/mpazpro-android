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
import com.duoc.mpazpro.viewmodel.DocenteUiState
import com.duoc.mpazpro.viewmodel.DocenteViewModel
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValidarInformeScreen(
    state: DocenteUiState,
    vm: DocenteViewModel,
    onBack: () -> Unit
) {
    val informe = state.informeSeleccionado

    var observacion by rememberSaveable(informe?.id) {
        mutableStateOf(
            informe?.observacionDocente.orEmpty()
        )
    }

    var confirmar by remember {
        mutableStateOf(false)
    }

    val validado = informe?.estado == "VALIDADO"

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Validar informe") },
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
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.FactCheck,
                            contentDescription = null,
                            tint = DocenteColor,
                            modifier = Modifier.size(40.dp)
                        )

                        Text(
                            informe.estudiante,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(informe.objetivo)

                        Text(
                            "Rendimiento: ${informe.rendimiento.toInt()}%"
                        )
                    }
                }

                Text(
                    "Observacion pedagogica",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "Registra los aprendizajes observados y las recomendaciones de refuerzo."
                )

                OutlinedTextField(
                    value = observacion,
                    onValueChange = {
                        if (it.length <= 3000) {
                            observacion = it
                        }
                    },
                    label = { Text("Observacion docente") },
                    placeholder = {
                        Text(
                            "Describe los avances y contenidos que requieren apoyo..."
                        )
                    },
                    supportingText = {
                        Text("${observacion.length}/3000")
                    },
                    enabled = !state.isLoading && !validado,
                    minLines = 6,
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

                if (validado) {

                    Text(
                        "Informe validado correctamente.",
                        color = SuccessColor
                    )

                    Button(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Volver al informe")
                    }

                } else {

                    Button(
                        onClick = {
                            confirmar = true
                        },
                        enabled =
                            observacion.isNotBlank() &&
                            !state.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DocenteColor
                        )
                    ) {
                        Text("Confirmar validacion")
                    }
                }
            }
        }
    }

    if (confirmar && informe != null) {

        AlertDialog(
            onDismissRequest = {
                confirmar = false
            },
            title = {
                Text("Validar informe pedagogico")
            },
            text = {
                Text(
                    "Confirmas que revisaste los resultados y la observacion pedagogica?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmar = false

                        vm.validarInforme(
                            informe.id,
                            observacion.trim()
                        )
                    }
                ) {
                    Text("Validar")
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