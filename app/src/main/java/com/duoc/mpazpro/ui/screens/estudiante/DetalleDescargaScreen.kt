package com.duoc.mpazpro.ui.screens.estudiante

import android.media.MediaPlayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.duoc.mpazpro.data.local.entity.MaterialDescargadoEntity
import com.duoc.mpazpro.ui.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleDescargaScreen(
    material: MaterialDescargadoEntity,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text("Leccion descargada") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MatematicaBackground
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = MatematicaColor
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        "Disponible sin conexion",
                        color = MatematicaColor
                    )
                }
            }

            Text(
                material.asignatura,
                color = PrimaryBlue,
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                material.titulo,
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                material.unidad,
                color = TextSecondary
            )

            material.imagenLocal?.let { ruta ->

                val archivo = File(ruta)

                if (archivo.isFile) {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AsyncImage(
                            model = archivo,
                            contentDescription = material.titulo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                } else {
                    Text(
                        "La imagen no esta disponible.",
                        color = ErrorColor
                    )
                }
            }

            BloqueContenidoOffline(
                titulo = "Aprendamos juntos",
                contenido = material.contenido
            )

            material.audioLocal?.let { ruta ->
                AudioOffline(ruta)
            }

            if (!material.ejemploGuiado.isNullOrBlank()) {
                BloqueContenidoOffline(
                    titulo = "Veamos un ejemplo",
                    contenido = material.ejemploGuiado.orEmpty()
                )
            }

            if (!material.instrucciones.isNullOrBlank()) {
                BloqueContenidoOffline(
                    titulo = "Instrucciones",
                    contenido = material.instrucciones.orEmpty()
                )
            }

            if (!material.origenRecurso.isNullOrBlank()) {
                Text(
                    "Fuente: ${material.origenRecurso}",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                "Puedes revisar este contenido sin internet. El progreso se registra desde las lecciones en linea.",
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Volver a mis descargas")
            }
        }
    }
}

@Composable
private fun BloqueContenidoOffline(
    titulo: String,
    contenido: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryBlue
            )

            Text(
                contenido,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun AudioOffline(
    ruta: String
) {
    var reproductor by remember(ruta) {
        mutableStateOf<MediaPlayer?>(null)
    }

    var preparado by remember(ruta) {
        mutableStateOf(false)
    }

    var reproduciendo by remember(ruta) {
        mutableStateOf(false)
    }

    var error by remember(ruta) {
        mutableStateOf<String?>(null)
    }

    DisposableEffect(ruta) {

        val player = MediaPlayer()
        reproductor = player

        try {
            check(File(ruta).isFile)

            player.setDataSource(ruta)

            player.setOnPreparedListener {
                preparado = true
            }

            player.setOnCompletionListener {
                reproduciendo = false
            }

            player.setOnErrorListener { _, _, _ ->
                preparado = false
                reproduciendo = false
                error = "No se pudo reproducir el audio."
                true
            }

            player.prepareAsync()

        } catch (e: Exception) {
            error = "El archivo de audio no esta disponible."
        }

        onDispose {
            player.release()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = LenguajeBackground
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconButton(
                    enabled = preparado,
                    onClick = {
                        try {
                            reproductor?.let { player ->
                                if (player.isPlaying) {
                                    player.pause()
                                    reproduciendo = false
                                } else {
                                    player.start()
                                    reproduciendo = true
                                }
                            }
                        } catch (e: Exception) {
                            reproduciendo = false
                            error = "No se pudo reproducir el audio."
                        }
                    }
                ) {
                    Icon(
                        if (reproduciendo) {
                            Icons.Default.Pause
                        } else {
                            Icons.Default.PlayArrow
                        },
                        if (reproduciendo) "Pausar" else "Reproducir"
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column {
                    Text(
                        "Escucha la leccion",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        "Audio descargado",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            error?.let {
                Text(it, color = ErrorColor)
            }
        }
    }
}