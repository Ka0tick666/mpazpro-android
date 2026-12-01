package com.duoc.mpazpro.ui.screens.utp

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
import com.duoc.mpazpro.ui.components.EstadoContenido
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.viewmodel.UtpViewModel
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutorizarMaterialScreen(
    state: UtpUiState,
    vm: UtpViewModel,
    rechazar: Boolean,
    onBack: () -> Unit
) {

    val material = state.materialSeleccionado

    val estadoDestino = if (rechazar) {
        "RECHAZADO"
    } else {
        "AUTORIZADO"
    }

    val colorAccion = if (rechazar) {
        ErrorColor
    } else {
        SuccessColor
    }

    var observacion by rememberSaveable(
        material?.id,
        rechazar
    ) {
        mutableStateOf("")
    }

    var confirmar by remember {
        mutableStateOf(false)
    }

    val completado =
        material?.estado == estadoDestino

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (rechazar) {
                            "Rechazar material"
                        } else {
                            "Autorizar material"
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

            if (material != null) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = colorAccion.copy(
                            alpha = 0.10f
                        )
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Icon(
                            if (rechazar) {
                                Icons.Default.Close
                            } else {
                                Icons.Default.CheckCircle
                            },
                            contentDescription = null,
                            tint = colorAccion,
                            modifier = Modifier.size(44.dp)
                        )

                        Text(
                            material.titulo,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text("Autor: ${material.autor}")

                        EstadoContenido(material.estado)
                    }
                }

                Text(
                    if (rechazar) {
                        "Indica las correcciones que debe realizar el autor."
                    } else {
                        "Confirma que el material cumple los requisitos pedagogicos."
                    }
                )

                OutlinedTextField(
                    value = observacion,
                    onValueChange = {
                        if (it.length <= 2000) {
                            observacion = it
                        }
                    },
                    label = {
                        Text(
                            if (rechazar) {
                                "Observacion obligatoria"
                            } else {
                                "Observacion opcional"
                            }
                        )
                    },
                    minLines = 5,
                    enabled =
                        !state.isLoading &&
                        material.estado == "EN_REVISION",
                    supportingText = {
                        Text("${observacion.length}/2000")
                    },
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

                if (completado) {

                    Text(
                        if (rechazar) {
                            "Material rechazado correctamente."
                        } else {
                            "Material autorizado correctamente."
                        },
                        color = colorAccion
                    )

                    if (!rechazar) {
                        Text(
                            "El material debe publicarse antes de estar disponible para los estudiantes.",
                            color = TextSecondary
                        )
                    }

                    Button(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Volver al material")
                    }

                } else {

                    Button(
                        onClick = {
                            confirmar = true
                        },
                        enabled =
                            !state.isLoading &&
                            material.estado == "EN_REVISION" &&
                            (!rechazar || observacion.isNotBlank()),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorAccion
                        )
                    ) {
                        Text(
                            if (rechazar) {
                                "Confirmar rechazo"
                            } else {
                                "Confirmar autorizacion"
                            }
                        )
                    }
                }
            }
        }
    }

    if (confirmar && material != null) {

        AlertDialog(
            onDismissRequest = {
                confirmar = false
            },
            title = {
                Text("Confirmar decision")
            },
            text = {
                Text(
                    if (rechazar) {
                        "El material sera devuelto al autor para su correccion."
                    } else {
                        "El material quedara autorizado para su posterior publicacion."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        confirmar = false

                        vm.cambiarEstadoMaterial(
                            id = material.id,
                            estado = estadoDestino,
                            observacion = observacion.trim()
                                .ifBlank { null }
                        )
                    }
                ) {
                    Text(
                        "Confirmar",
                        color = colorAccion
                    )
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