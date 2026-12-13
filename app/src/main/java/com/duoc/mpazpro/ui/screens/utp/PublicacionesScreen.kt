package com.duoc.mpazpro.ui.screens.utp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.MaterialDto
import com.duoc.mpazpro.ui.components.EstadoContenido
import com.duoc.mpazpro.ui.components.SelectorOpciones
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.viewmodel.UtpViewModel
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicacionesScreen(
    state: UtpUiState,
    vm: UtpViewModel,
    onNuevo: () -> Unit,
    onEditar: (MaterialDto) -> Unit,
    onRevisar: (MaterialDto) -> Unit,
    onBack: () -> Unit
) {

    var filtro by remember {
        mutableStateOf("TODOS")
    }

    var confirmar by remember {
        mutableStateOf<Pair<MaterialDto, String>?>(null)
    }

    val materiales = state.materiales.filter {
        filtro == "TODOS" || it.estado == filtro
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Publicaciones") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = vm::cargarMateriales,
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
                containerColor = UtpColor,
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

                        Text(
                            "Control de publicaciones",
                            style = MaterialTheme.typography.titleLarge,
                            color = UtpColor
                        )

                        Text(
                            "Para habilitar una unidad, autoriza sus materiales, autoriza la unidad, publica los materiales y publica la unidad. Finalmente, el docente debe asignar el objetivo al estudiante.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Text(
                            "Publicados: ${
                                state.materiales.count {
                                    it.estado == "PUBLICADO"
                                }
                            }"
                        )

                        Text(
                            "Autorizados: ${
                                state.materiales.count {
                                    it.estado == "AUTORIZADO"
                                }
                            }"
                        )

                        Text(
                            "Total de materiales: ${state.materiales.size}"
                        )
                    }
                }
            }

            item {
                SelectorOpciones(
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
                    onSeleccionar = { filtro = it }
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
                        "No hay materiales con este estado.",
                        color = TextSecondary
                    )
                }
            }

            items(
                materiales,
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

                        material.observacionRevision?.let {
                            Text(
                                "Observacion: $it",
                                color = TextSecondary
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                onRevisar(material)
                            },
                            enabled = !state.isLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ver contenido")
                        }

                        when (material.estado) {

                            "BORRADOR", "RECHAZADO" -> {

                                OutlinedButton(
                                    onClick = {
                                        onEditar(material)
                                    },
                                    enabled = !state.isLoading,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Editar material")
                                }

                                Button(
                                    onClick = {
                                        confirmar =
                                            material to "EN_REVISION"
                                    },
                                    enabled = !state.isLoading,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Enviar a revision")
                                }
                            }

                            "AUTORIZADO" -> {

                                Button(
                                    onClick = {
                                        confirmar =
                                            material to "PUBLICADO"
                                    },
                                    enabled = !state.isLoading,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = UtpColor
                                    )
                                ) {
                                    Text("Publicar material")
                                }

                                OutlinedButton(
                                    onClick = {
                                        confirmar =
                                            material to "DESHABILITADO"
                                    },
                                    enabled = !state.isLoading,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Deshabilitar")
                                }
                            }

                            "PUBLICADO" -> {

                                OutlinedButton(
                                    onClick = {
                                        confirmar =
                                            material to "DESHABILITADO"
                                    },
                                    enabled = !state.isLoading,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "Deshabilitar material",
                                        color = ErrorColor
                                    )
                                }
                            }

                            "DESHABILITADO" -> {

                                OutlinedButton(
                                    onClick = {
                                        confirmar =
                                            material to "BORRADOR"
                                    },
                                    enabled = !state.isLoading,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Restaurar borrador")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    confirmar?.let { (material, destino) ->

        AlertDialog(
            onDismissRequest = {
                confirmar = null
            },
            title = {
                Text("Confirmar operacion")
            },
            text = {
                Text(
                    "Cambiar ${material.titulo} al estado ${
                        destino.replace("_", " ")
                    }?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        confirmar = null

                        if (destino == "EN_REVISION") {
                            vm.enviarRevision(material.id)
                        } else {
                            vm.cambiarEstadoMaterial(
                                material.id,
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
                        confirmar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}