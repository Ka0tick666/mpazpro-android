package com.duoc.mpazpro.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.data.remote.dto.*
import com.duoc.mpazpro.ui.theme.*

data class PreguntaFormulario(
    val enunciado: String = "",
    val alternativas: List<String> = listOf("", "", ""),
    val correcta: Int = 0,
    val explicacion: String = "",
    val puntaje: String = "1"
) {

    fun esValida(): Boolean {

        return enunciado.isNotBlank() &&
            alternativas.all { it.isNotBlank() } &&
            alternativas.map {
                it.trim().lowercase()
            }.distinct().size == alternativas.size &&
            correcta in alternativas.indices &&
            (puntaje.toIntOrNull() ?: 0) > 0
    }

    fun toDto(): PreguntaRequestDto {

        return PreguntaRequestDto(
            enunciado = enunciado.trim(),
            explicacion = explicacion.trim()
                .ifBlank { null },
            puntaje = puntaje.toIntOrNull() ?: 1,
            alternativas = alternativas.mapIndexed {
                index, texto ->

                AlternativaRequestDto(
                    texto = texto.trim(),
                    correcta = index == correcta
                )
            }
        )
    }
}

@Composable
fun EditorPreguntas(
    preguntas: List<PreguntaFormulario>,
    onChange: (List<PreguntaFormulario>) -> Unit,
    habilitado: Boolean = true
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            "Preguntas",
            style = MaterialTheme.typography.titleLarge,
            color = UtpColor
        )

        Text(
            "Escribe preguntas breves y alternativas adecuadas para primero basico.",
            color = TextSecondary
        )

        preguntas.forEachIndexed { index, pregunta ->

            val actualizar: (PreguntaFormulario) -> Unit = {
                nueva ->

                onChange(
                    preguntas.mapIndexed { i, actual ->
                        if (i == index) nueva else actual
                    }
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceWhite
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            "Pregunta ${index + 1}",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            color = UtpColor
                        )

                        IconButton(
                            onClick = {
                                onChange(
                                    preguntas.filterIndexed { i, _ ->
                                        i != index
                                    }
                                )
                            },
                            enabled =
                                habilitado && preguntas.size > 1
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                "Eliminar pregunta",
                                tint = ErrorColor
                            )
                        }
                    }

                    OutlinedTextField(
                        value = pregunta.enunciado,
                        onValueChange = {
                            actualizar(
                                pregunta.copy(enunciado = it)
                            )
                        },
                        label = {
                            Text("Enunciado")
                        },
                        minLines = 2,
                        enabled = habilitado,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "Marca la alternativa correcta",
                        style = MaterialTheme.typography.labelLarge
                    )

                    pregunta.alternativas.forEachIndexed {
                        alternativaIndex, alternativa ->

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected =
                                    pregunta.correcta == alternativaIndex,
                                onClick = {
                                    actualizar(
                                        pregunta.copy(
                                            correcta = alternativaIndex
                                        )
                                    )
                                },
                                enabled = habilitado,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = UtpColor
                                )
                            )

                            OutlinedTextField(
                                value = alternativa,
                                onValueChange = { texto ->

                                    actualizar(
                                        pregunta.copy(
                                            alternativas =
                                                pregunta.alternativas
                                                    .mapIndexed { i, actual ->
                                                        if (
                                                            i == alternativaIndex
                                                        ) {
                                                            texto
                                                        } else {
                                                            actual
                                                        }
                                                    }
                                        )
                                    )
                                },
                                label = {
                                    Text(
                                        "Alternativa ${
                                            ('A'.code + alternativaIndex).toChar()
                                        }"
                                    )
                                },
                                enabled = habilitado,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = pregunta.explicacion,
                        onValueChange = {
                            actualizar(
                                pregunta.copy(explicacion = it)
                            )
                        },
                        label = {
                            Text("Explicacion de la respuesta")
                        },
                        minLines = 2,
                        enabled = habilitado,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = pregunta.puntaje,
                        onValueChange = {

                            if (
                                it.all(Char::isDigit) &&
                                it.length <= 3
                            ) {
                                actualizar(
                                    pregunta.copy(puntaje = it)
                                )
                            }
                        },
                        label = {
                            Text("Puntaje")
                        },
                        enabled = habilitado,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                onChange(
                    preguntas + PreguntaFormulario()
                )
            },
            enabled = habilitado && preguntas.size < 20,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("Agregar pregunta")
        }

        Text(
            "Total: ${preguntas.size} preguntas",
            color = TextSecondary
        )
    }
}