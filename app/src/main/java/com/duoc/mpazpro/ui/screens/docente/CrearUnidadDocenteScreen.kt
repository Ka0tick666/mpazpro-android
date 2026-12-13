package com.duoc.mpazpro.ui.screens.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.UnidadRequestDto
import com.duoc.mpazpro.ui.components.SelectorOpciones
import com.duoc.mpazpro.ui.theme.*
import com.duoc.mpazpro.viewmodel.DocenteUiState
import com.duoc.mpazpro.viewmodel.DocenteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearUnidadDocenteScreen(
    state: DocenteUiState,
    vm: DocenteViewModel,
    onBack: () -> Unit
) {
    var asignaturaId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var titulo by rememberSaveable {
        mutableStateOf("")
    }

    var descripcion by rememberSaveable {
        mutableStateOf("")
    }

    var orden by rememberSaveable {
        mutableStateOf("1")
    }

    val asignatura = state.asignaturas.find {
        it.id == asignaturaId
    }

    val ordenNumero = orden.toIntOrNull()

    val valido = asignatura != null &&
        titulo.isNotBlank() &&
        titulo.length <= 150 &&
        descripcion.length <= 1000 &&
        ordenNumero != null &&
        ordenNumero > 0

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Crear unidad") },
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
            Text(
                "Nueva unidad de aprendizaje",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                "La unidad se guardara como borrador para que UTP pueda completar y revisar su contenido.",
                color = TextSecondary
            )

            SelectorOpciones(
                etiqueta = "Asignatura",
                opciones = state.asignaturas,
                seleccion = asignatura,
                obtenerTexto = { it.nombre },
                habilitado = !state.isLoading,
                onSeleccionar = {
                    asignaturaId = it.id
                }
            )

            OutlinedTextField(
                value = titulo,
                onValueChange = {
                    if (it.length <= 150) titulo = it
                },
                label = { Text("Nombre de la unidad") },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = {
                    if (it.length <= 1000) descripcion = it
                },
                label = { Text("Descripcion") },
                minLines = 3,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = orden,
                onValueChange = {
                    orden = it.filter { c -> c.isDigit() }
                },
                label = { Text("Numero de unidad") },
                enabled = !state.isLoading,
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

            state.mensaje?.let {
                Text(it, color = SuccessColor)
            }

            Button(
                onClick = {
                    vm.crearUnidad(
                        UnidadRequestDto(
                            asignaturaId = asignaturaId!!,
                            titulo = titulo.trim(),
                            descripcion = descripcion.trim(),
                            orden = ordenNumero!!
                        )
                    )
                },
                enabled = valido && !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DocenteColor
                )
            ) {
                Text("Guardar unidad")
            }
        }
    }
}