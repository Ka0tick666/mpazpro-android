package com.duoc.mpazpro.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectorOpciones(
    etiqueta: String,
    opciones: List<T>,
    seleccion: T?,
    obtenerTexto: (T) -> String,
    habilitado: Boolean = true,
    onSeleccionar: (T) -> Unit
) {
    var expandido by remember {
        mutableStateOf(false)
    }

    val disponible =
        habilitado && opciones.isNotEmpty()

    ExposedDropdownMenuBox(
        expanded = expandido && disponible,
        onExpandedChange = {
            if (disponible) {
                expandido = it
            }
        }
    ) {
        OutlinedTextField(
            value = seleccion?.let(obtenerTexto).orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = disponible,
            label = {
                Text(etiqueta)
            },
            placeholder = {
                Text(
                    if (opciones.isEmpty()) {
                        "Sin opciones disponibles"
                    } else {
                        "Seleccionar"
                    }
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expandido && disponible
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(
                    ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                    enabled = disponible
                )
        )

        ExposedDropdownMenu(
            expanded = expandido && disponible,
            onDismissRequest = {
                expandido = false
            }
        ) {
            opciones.forEach { opcion ->

                DropdownMenuItem(
                    text = {
                        Text(obtenerTexto(opcion))
                    },
                    onClick = {
                        expandido = false
                        onSeleccionar(opcion)
                    }
                )
            }
        }
    }
}