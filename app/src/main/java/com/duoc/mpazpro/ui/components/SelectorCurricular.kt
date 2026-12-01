package com.duoc.mpazpro.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.viewmodel.UtpViewModel
import com.duoc.mpazpro.ui.theme.*

@Composable
fun SelectorCurricular(
    state: UtpUiState,
    vm: UtpViewModel,
    mostrarUnidad: Boolean = true,
    mostrarObjetivo: Boolean = true,
    habilitado: Boolean = true
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Seleccion curricular",
            style = MaterialTheme.typography.titleMedium,
            color = UtpColor
        )

        SelectorOpciones(
            etiqueta = "Asignatura",
            opciones = state.asignaturas,
            seleccion = state.asignaturaSeleccionada,
            obtenerTexto = { it.nombre },
            habilitado = habilitado && !state.isLoading,
            onSeleccionar = vm::seleccionarAsignatura
        )

        if (mostrarUnidad) {

            SelectorOpciones(
                etiqueta = "Unidad",
                opciones = state.unidades,
                seleccion = state.unidadSeleccionada,
                obtenerTexto = { it.titulo },
                habilitado =
                    habilitado &&
                    !state.isLoading &&
                    state.asignaturaSeleccionada != null,
                onSeleccionar = vm::seleccionarUnidad
            )
        }

        if (mostrarUnidad && mostrarObjetivo) {

            SelectorOpciones(
                etiqueta = "Objetivo de aprendizaje",
                opciones = state.objetivos,
                seleccion = state.objetivoSeleccionado,
                obtenerTexto = {
                    "${it.codigo.orEmpty()} - ${it.titulo}"
                },
                habilitado =
                    habilitado &&
                    !state.isLoading &&
                    state.unidadSeleccionada != null,
                onSeleccionar = vm::seleccionarObjetivo
            )

            state.objetivoSeleccionado?.descripcion?.let {

                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}