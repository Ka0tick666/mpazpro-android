package com.duoc.mpazpro.ui.screens.utp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.MaterialDto
import com.duoc.mpazpro.ui.components.EstadoContenido
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialPendienteScreen(
    state: UtpUiState,
    onRevisar: (MaterialDto) -> Unit,
    onRecargar: () -> Unit,
    onBack: () -> Unit
) {

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Revision de materiales") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRecargar,
                        enabled = !state.isLoading
                    ) {
                        Icon(Icons.Default.Refresh, "Actualizar")
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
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
                            Icons.Default.FactCheck,
                            contentDescription = null,
                            tint = UtpColor,
                            modifier = Modifier.size(36.dp)
                        )

                        Text(
                            "${state.pendientes.size}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = UtpColor
                        )

                        Text("Materiales pendientes de revision")
                    }
                }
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

            if (state.pendientes.isEmpty() && !state.isLoading) {

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = SuccessColor,
                            modifier = Modifier.size(56.dp)
                        )

                        Text(
                            "No hay materiales pendientes",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "Los nuevos materiales apareceran aqui.",
                            color = TextSecondary
                        )
                    }
                }
            }

            items(
                state.pendientes,
                key = { it.id }
            ) { material ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceWhite
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            material.titulo,
                            style = MaterialTheme.typography.titleLarge
                        )

                        EstadoContenido(material.estado)

                        Text(
                            "Autor: ${material.autor}",
                            color = TextSecondary
                        )

                        Text(
                            material.contenido,
                            maxLines = 3
                        )

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            if (material.imagenUrl != null) {
                                Icon(
                                    Icons.Default.Image,
                                    "Incluye imagen",
                                    tint = UtpColor
                                )
                            }

                            if (material.audioUrl != null) {
                                Icon(
                                    Icons.Default.Headphones,
                                    "Incluye audio",
                                    tint = UtpColor
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onRevisar(material)
                            },
                            enabled = !state.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UtpColor
                            )
                        ) {
                            Text("Revisar material")
                        }
                    }
                }
            }
        }
    }
}