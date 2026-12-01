package com.duoc.mpazpro.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.ui.theme.*

@Composable
fun EstadoContenido(
    estado: String
) {

    val color = when (estado) {
        "BORRADOR" -> TextSecondary
        "EN_REVISION" -> WarningColor
        "AUTORIZADO" -> SuccessColor
        "RECHAZADO" -> ErrorColor
        "PUBLICADO" -> PrimaryBlue
        "DESHABILITADO" -> TextSecondary
        else -> TextSecondary
    }

    val etiqueta = when (estado) {
        "BORRADOR" -> "Borrador"
        "EN_REVISION" -> "En revision"
        "AUTORIZADO" -> "Autorizado"
        "RECHAZADO" -> "Rechazado"
        "PUBLICADO" -> "Publicado"
        "DESHABILITADO" -> "Deshabilitado"
        else -> estado
    }

    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp)
    ) {

        Text(
            text = etiqueta,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            )
        )
    }
}