package com.duoc.mpazpro.ui.screens.docente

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
import com.duoc.mpazpro.viewmodel.DocenteUiState
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisMaterialesScreen(
    state: DocenteUiState,
    onNuevo: () -> Unit,
    onEditar: (MaterialDto) -> Unit,
    onEnviarRevision: (Long) -> Unit,
    onRecargar: () -> Unit,
    onBack: () -> Unit
) {
    var filtro by remember {
        mutableStateOf("TODOS")
    }

    var materialRevision by remember {
        mutableStateOf<MaterialDto?>(null)
    }

    val materiales = state.materiales.filter {
        filtro == "TODOS" || it.estado == filtro
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Mis materiales") },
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
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (!state.isLoading) onNuevo()
                },
                containerColor = DocenteColor,
                contentColor = TextWhite,
                icon = {
                    Icon(Icons.Default.Add, null)
                },
                text = {
                    Text("Nuevo material")
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Material educativo",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    "${state.materiales.size} materiales registrados",
                    color = TextSecondary
                )
            }

            item {
                com.duoc.mpazpro.ui.components.SelectorOpciones(
                    etiqueta = "Filtrar por estado",
                    opciones = listOf(
                        "TODOS",
                        "BORRADOR",
                        "EN_REVISION",
                        "AUTORIZADO",
                        "RECHAZADO",
                        "PUBLICADO",
                        "DESHABILITADO"
                    ),
                    seleccion = filtro,
                    obtenerTexto = {
                        it.replace("_", " ")
                    },
                    onSeleccionar = {
                        filtro = it
                    }
                )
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

            if (materiales.isEmpty() && !state.isLoading) {
                item {
                    Text(
                        "No hay materiales para este estado.",
                        color = TextSecondary
                    )
                }
            }

            items(
                materiales,
                key = { it.id }
            ) { material ->

                TarjetaMaterialDocente(
                    material = material,
                    habilitado = !state.isLoading,
                    onEditar = {
                        onEditar(material)
                    },
                    onEnviar = {
                        materialRevision = material
                    }
                )
            }
        }
    }

    materialRevision?.let { material ->
        AlertDialog(
            onDismissRequest = {
                materialRevision = null
            },
            title = {
                Text("Enviar a revision")
            },
            text = {
                Text(
                    "Enviar ${material.titulo} al jefe UTP?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        materialRevision = null
                        onEnviarRevision(material.id)
                    }
                ) {
                    Text("Enviar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        materialRevision = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaMaterialDocente(
    material: MaterialDto,
    habilitado: Boolean,
    onEditar: () -> Unit,
    onEnviar: () -> Unit
) {
    val colorEstado = when (material.estado) {
        "PUBLICADO", "AUTORIZADO" -> SuccessColor
        "EN_REVISION" -> WarningColor
        "RECHAZADO" -> ErrorColor
        else -> TextSecondary
    }

    val editable =
        material.estado == "BORRADOR" ||
        material.estado == "RECHAZADO"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = DocenteColor,
                    modifier = Modifier.size(36.dp)
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        material.titulo,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        material.estado.replace("_", " "),
                        color = colorEstado,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Text(
                material.contenido,
                maxLines = 3,
                color = TextSecondary
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {
                if (material.imagenUrl != null) {
                    Icon(Icons.Default.Image, "Incluye imagen")
                }

                if (material.audioUrl != null) {
                    Icon(Icons.Default.Headphones, "Incluye audio")
                }
            }

            if (!material.observacionRevision.isNullOrBlank()) {

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Observaciones de UTP",
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            material.observacionRevision.orEmpty()
                        )
                    }
                }
            }

            if (editable) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onEditar,
                        enabled = habilitado,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Editar")
                    }

                    Button(
                        onClick = onEnviar,
                        enabled = habilitado,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DocenteColor
                        )
                    ) {
                        Text("Enviar")
                    }
                }
            }
        }
    }
}