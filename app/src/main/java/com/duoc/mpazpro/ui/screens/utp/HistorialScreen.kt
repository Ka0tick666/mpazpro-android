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
import com.duoc.mpazpro.ui.components.EstadoContenido
import com.duoc.mpazpro.ui.components.SelectorOpciones
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.ui.theme.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(
    state: UtpUiState,
    onRecargar: () -> Unit,
    onBack: () -> Unit
) {

    var busqueda by remember {
        mutableStateOf("")
    }

    var filtro by remember {
        mutableStateOf("TODOS")
    }

    val registros = state.historial.filter {

        val coincideBusqueda =
            it.material.contains(busqueda, ignoreCase = true) ||
            it.usuario.contains(busqueda, ignoreCase = true) ||
            it.observacion.orEmpty()
                .contains(busqueda, ignoreCase = true)

        val coincideEstado =
            filtro == "TODOS" || it.estadoNuevo == filtro

        coincideBusqueda && coincideEstado
    }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text("Historial de revisiones")
                },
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
                            Icons.Default.History,
                            contentDescription = null,
                            tint = UtpColor,
                            modifier = Modifier.size(36.dp)
                        )

                        Text(
                            "Trazabilidad pedagogica",
                            style = MaterialTheme.typography.titleLarge,
                            color = UtpColor
                        )

                        Text(
                            "${state.historial.size} operaciones registradas"
                        )
                    }
                }
            }

            item {

                OutlinedTextField(
                    value = busqueda,
                    onValueChange = {
                        busqueda = it
                    },
                    label = {
                        Text("Buscar material o usuario")
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {

                SelectorOpciones(
                    etiqueta = "Estado de destino",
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

            if (
                registros.isEmpty() &&
                !state.isLoading &&
                state.errorMessage == null
            ) {

                item {
                    Text(
                        "No hay registros para mostrar.",
                        color = TextSecondary
                    )
                }
            }

            items(
                registros,
                key = { it.id }
            ) { registro ->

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
                            formatearFechaHistorial(registro.fecha),
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelMedium
                        )

                        Text(
                            registro.material,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = UtpColor
                            )

                            Column {

                                Text(registro.usuario)

                                Text(
                                    registro.rol,
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        HorizontalDivider()

                        registro.estadoAnterior?.let {

                            Text(
                                "Estado anterior",
                                color = TextSecondary
                            )

                            EstadoContenido(it)

                            Icon(
                                Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = UtpColor
                            )
                        }

                        Text(
                            "Nuevo estado",
                            color = TextSecondary
                        )

                        EstadoContenido(registro.estadoNuevo)

                        if (!registro.observacion.isNullOrBlank()) {

                            HorizontalDivider()

                            Text(
                                "Observacion",
                                style = MaterialTheme.typography.labelLarge
                            )

                            Text(
                                registro.observacion.orEmpty()
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatearFechaHistorial(
    fecha: String?
): String {

    if (fecha.isNullOrBlank()) {
        return "Fecha no disponible"
    }

    return runCatching {

        LocalDateTime.parse(fecha).format(
            DateTimeFormatter.ofPattern(
                "dd/MM/yyyy HH:mm"
            )
        )

    }.getOrElse {
        fecha
    }
}