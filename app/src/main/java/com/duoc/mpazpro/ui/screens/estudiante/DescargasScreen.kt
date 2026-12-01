package com.duoc.mpazpro.ui.screens.estudiante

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
import com.duoc.mpazpro.data.local.entity.MaterialDescargadoEntity
import com.duoc.mpazpro.viewmodel.DescargasUiState
import com.duoc.mpazpro.ui.theme.*

@Composable
fun DescargasScreen(
    state: DescargasUiState,
    onAbrir: (Long) -> Unit,
    onEliminar: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var seleccionada by remember {
        mutableStateOf<MaterialDescargadoEntity?>(null)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Mis descargas",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.WifiOff,
                    contentDescription = null,
                    tint = MatematicaColor
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "Material disponible sin conexion",
                    color = MatematicaColor
                )
            }
        }

        if (state.descargando) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        state.mensaje?.let { mensaje ->
            item {
                Text(mensaje, color = SuccessColor)
            }
        }

        state.error?.let { error ->
            item {
                Text(error, color = ErrorColor)
            }
        }

        if (state.descargas.isEmpty()) {

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceWhite
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(30.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = PrimaryBlue
                        )

                        Text(
                            "Todavia no tienes descargas",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "Guarda tus lecciones favoritas para aprender sin internet.",
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        items(
            state.descargas,
            key = { it.materialId }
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
                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(36.dp)
                        )

                        Spacer(Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                material.titulo,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                material.asignatura,
                                color = TextSecondary
                            )

                            Text(
                                material.unidad,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        IconButton(
                            enabled = !state.descargando,
                            onClick = {
                                seleccionada = material
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Eliminar descarga",
                                tint = TextSecondary
                            )
                        }
                    }

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = SuccessColor
                        )

                        Text(
                            "Descargado",
                            color = SuccessColor
                        )

                        if (material.imagenLocal != null) {
                            Icon(
                                Icons.Default.Image,
                                contentDescription = "Incluye imagen",
                                tint = TextSecondary
                            )
                        }

                        if (material.audioLocal != null) {
                            Icon(
                                Icons.Default.Headphones,
                                contentDescription = "Incluye audio",
                                tint = TextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onAbrir(material.materialId)
                        },
                        enabled = !state.descargando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Abrir leccion")
                    }
                }
            }
        }
    }

    seleccionada?.let { material ->

        AlertDialog(
            onDismissRequest = {
                seleccionada = null
            },
            title = {
                Text("Eliminar descarga")
            },
            text = {
                Text(
                    "Quieres eliminar ${material.titulo} del dispositivo?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminar(material.materialId)
                        seleccionada = null
                    }
                ) {
                    Text("Eliminar", color = ErrorColor)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        seleccionada = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}