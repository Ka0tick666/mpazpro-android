package com.duoc.mpazpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.PreguntaDto
import com.duoc.mpazpro.ui.theme.*

@Composable
fun TarjetaPregunta(
    pregunta: PreguntaDto,
    alternativaSeleccionada: Long?,
    habilitada: Boolean = true,
    onSeleccionar: (Long) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = SurfaceWhite
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    "Lee y responde",
                    color = PrimaryBlue,
                    style = MaterialTheme.typography.labelLarge
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    pregunta.enunciado,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            }
        }

        pregunta.alternativas
            .sortedBy { it.orden }
            .forEachIndexed { index, alternativa ->

                val seleccionada =
                    alternativaSeleccionada == alternativa.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = seleccionada,
                            enabled = habilitada,
                            role = Role.RadioButton,
                            onClick = {
                                onSeleccionar(alternativa.id)
                            }
                        ),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        if (seleccionada) 2.dp else 1.dp,
                        if (seleccionada) PrimaryBlue else BorderColor
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (seleccionada) {
                            LenguajeBackground
                        } else {
                            SurfaceWhite
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp)
                            .padding(16.dp),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = seleccionada,
                            onClick = null,
                            enabled = habilitada
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            "${('A' + index)}. ${alternativa.texto}",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
    }
}