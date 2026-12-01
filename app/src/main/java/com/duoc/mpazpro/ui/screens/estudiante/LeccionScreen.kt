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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.ImageLoader
import coil.request.ImageRequest
import com.duoc.mpazpro.data.remote.api.RetrofitClient
import com.duoc.mpazpro.data.remote.dto.MaterialDto
import com.duoc.mpazpro.data.remote.interceptor.SessionManager
import com.duoc.mpazpro.ui.theme.*

internal fun resolverRecurso(ruta: String?): String? {
    if (ruta.isNullOrBlank()) return null

    if (!ruta.startsWith("/api/archivos/")) return null

    val nombre = ruta.removePrefix("/api/archivos/")

    if (!nombre.matches(Regex("[a-zA-Z0-9_-]+\\.[a-zA-Z0-9]+"))) {
        return null
    }

    return RetrofitClient.BASE_URL.trimEnd('/') + ruta
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeccionScreen(
    material: MaterialDto,
    isLoading: Boolean,
    errorMessage: String?,
    onCompletar: () -> Unit,
    onDescargar: () -> Unit,
    onBack: () -> Unit,
    modoRevision: Boolean = false
) {
    val context = LocalContext.current

    val imageLoader = remember(context) {
        ImageLoader.Builder(context)
            .okHttpClient(RetrofitClient.httpClient)
            .build()
    }

    DisposableEffect(imageLoader) {
        onDispose {
            imageLoader.shutdown()
        }
    }

    val imagenUrl = resolverRecurso(material.imagenUrl)
    val audioUrl = resolverRecurso(material.audioUrl)

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            TopAppBar(
                title = { Text(if (modoRevision) "Vista previa del material" else "Mi leccion") },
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

            Text(
                material.titulo,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Text(
                "Material educativo",
                color = PrimaryBlue,
                style = MaterialTheme.typography.labelLarge
            )

            if (imagenUrl != null) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imagenUrl)
                            .crossfade(true)
                            .memoryCachePolicy(coil.request.CachePolicy.DISABLED)
                            .diskCachePolicy(coil.request.CachePolicy.DISABLED)
                            .build(),
                        imageLoader = imageLoader,
                        contentDescription = material.titulo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceWhite
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Aprendamos juntos",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryBlue
                    )

                    Text(
                        material.contenido,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }

            if (audioUrl != null) {
                ReproductorLeccion(audioUrl)
            }

            if (!material.ejemploGuiado.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MatematicaBackground
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = MatematicaColor
                        )

                        Text(
                            "Veamos un ejemplo",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            material.ejemploGuiado.orEmpty(),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            if (!material.instrucciones.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = LenguajeBackground
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            "Instrucciones",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryBlue
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(material.instrucciones.orEmpty())
                    }
                }
            }

            if (errorMessage != null) {
                Text(errorMessage, color = ErrorColor)
            }

            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!modoRevision) {
            Button(
                onClick = onCompletar,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Default.CheckCircle, null)
                Spacer(Modifier.width(8.dp))
                Text("He terminado la leccion")
            }

            OutlinedButton(
                onClick = onDescargar,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Default.Download, null)
                Spacer(Modifier.width(8.dp))
                Text("Guardar para ver sin internet")
            }

            }

            if (!material.origenRecurso.isNullOrBlank()) {
                Text(
                    "Fuente: ${material.origenRecurso}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun ReproductorLeccion(url: String) {
    val contextoAudio = androidx.compose.ui.platform.LocalContext.current

    var reproductor by remember(url) {
        mutableStateOf<MediaPlayer?>(null)
    }

    var preparado by remember(url) {
        mutableStateOf(false)
    }

    var reproduciendo by remember(url) {
        mutableStateOf(false)
    }

    var error by remember(url) {
        mutableStateOf<String?>(null)
    }

    DisposableEffect(url) {

        val player = MediaPlayer()
        reproductor = player

        try {
            val token = SessionManager.obtenerToken()

            check(!token.isNullOrBlank())

            player.setDataSource(
                contextoAudio,
                android.net.Uri.parse(url),
                mapOf("Authorization" to "Bearer $token")
            )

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
            error = "El audio no esta disponible."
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            error = "No se pudo reproducir el audio."
                            reproduciendo = false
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
                        when {
                            reproduciendo -> "Reproduciendo"
                            preparado -> "Presiona para escuchar"
                            else -> "Cargando audio..."
                        },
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