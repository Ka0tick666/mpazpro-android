package com.duoc.mpazpro.ui.screens.utp

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.ui.components.EstadoContenido
import com.duoc.mpazpro.ui.screens.estudiante.LeccionScreen
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleRevisionScreen(
    state: UtpUiState,
    onAutorizar: () -> Unit,
    onRechazar: () -> Unit,
    onBack: () -> Unit
) {
    val material = state.materialSeleccionado

    var mostrarVistaPrevia by remember {
        mutableStateOf(false)
    }

    if (material != null && mostrarVistaPrevia) {

        LeccionScreen(
            material = material,
            isLoading = false,
            errorMessage = null,
            onCompletar = {},
            onDescargar = {},
            onBack = {
                mostrarVistaPrevia = false
            },
            modoRevision = true
        )

        return
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Detalle de revision") },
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            if (material == null) {

                Text(
                    "Material no disponible.",
                    color = TextSecondary
                )

            } else {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = HistoriaBackground
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Icon(
                            Icons.Default.Description,
                            contentDescription = null,
                            tint = UtpColor,
                            modifier = Modifier.size(40.dp)
                        )

                        Text(
                            material.titulo,
                            style = MaterialTheme.typography.titleLarge
                        )

                        EstadoContenido(material.estado)

                        Text("Autor: ${material.autor}")

                        Text(
                            "Objetivo asociado: ${material.objetivoId}",
                            color = TextSecondary
                        )
                    }
                }

                Text(
                    "Recursos educativos",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    if (material.imagenUrl != null) {
                        "Imagen adjunta"
                    } else {
                        "Sin imagen adjunta"
                    }
                )

                Text(
                    if (material.audioUrl != null) {
                        "Audio adjunto"
                    } else {
                        "Sin audio adjunto"
                    }
                )

                OutlinedButton(
                    onClick = {
                        mostrarVistaPrevia = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Visibility, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Revisar contenido completo")
                }

                HorizontalDivider()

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

                if (material.estado == "EN_REVISION") {

                    Text(
                        "Decision pedagogica",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Button(
                        onClick = onAutorizar,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessColor
                        )
                    ) {
                        Icon(Icons.Default.CheckCircle, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Autorizar material")
                    }

                    OutlinedButton(
                        onClick = onRechazar,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.Close,
                            null,
                            tint = ErrorColor
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Rechazar material",
                            color = ErrorColor
                        )
                    }
                }
            }
        }
    }
}