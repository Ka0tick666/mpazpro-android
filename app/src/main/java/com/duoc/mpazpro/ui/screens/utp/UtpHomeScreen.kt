package com.duoc.mpazpro.ui.screens.utp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.domain.model.Usuario
import com.duoc.mpazpro.ui.theme.*

private data class OpcionUtp(
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector,
    val ruta: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtpHomeScreen(
    usuario: Usuario,
    onNavigate: (String) -> Unit = {},
    onLogout: () -> Unit = {}
) {

    val opciones = listOf(
        OpcionUtp(
            "Asignaturas",
            "Administrar las cuatro asignaturas",
            Icons.Default.MenuBook,
            "utp/asignaturas"
        ),
        OpcionUtp(
            "Unidades",
            "Crear y editar unidades educativas",
            Icons.Default.Folder,
            "utp/unidades"
        ),
        OpcionUtp(
            "Objetivos de aprendizaje",
            "Gestionar objetivos curriculares",
            Icons.Default.TrackChanges,
            "utp/objetivos"
        ),
        OpcionUtp(
            "Cargar material",
            "Agregar textos, imágenes y audios",
            Icons.Default.UploadFile,
            "utp/cargar"
        ),
        OpcionUtp(
            "Revisar material",
            "Autorizar o rechazar contenidos",
            Icons.Default.FactCheck,
            "utp/revision"
        ),
        OpcionUtp(
            "Actividades",
            "Crear actividades educativas",
            Icons.Default.Assignment,
            "utp/actividades"
        ),
        OpcionUtp(
            "Desafíos",
            "Crear desafíos de aprendizaje",
            Icons.Default.Extension,
            "utp/desafios"
        ),
        OpcionUtp(
            "Evaluaciones",
            "Crear y revisar pruebas finales",
            Icons.Default.Quiz,
            "utp/evaluaciones"
        ),
        OpcionUtp(
            "Publicaciones",
            "Publicar o deshabilitar material",
            Icons.Default.Layers,
            "utp/publicaciones"
        ),
        OpcionUtp(
            "Historial",
            "Consultar modificaciones y revisiones",
            Icons.Default.History,
            "utp/historial"
        )
    )

    Scaffold(
        containerColor = AppBackground,

        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    UtpColor,
                                    RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Text("MpazPro")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            onNavigate("utp/perfil")
                        }
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "Mi perfil",
                            tint = UtpColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AppBackground
                )
            )
        },

        bottomBar = {
            NavigationBar(
                containerColor = SurfaceWhite
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = null
                        )
                    },
                    label = { Text("Inicio") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        onNavigate("utp/cargar")
                    },
                    icon = {
                        Icon(
                            Icons.Default.Folder,
                            contentDescription = null
                        )
                    },
                    label = { Text("Material") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        onNavigate("utp/revision")
                    },
                    icon = {
                        Icon(
                            Icons.Default.FactCheck,
                            contentDescription = null
                        )
                    },
                    label = { Text("Revisión") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        onNavigate("utp/perfil")
                    },
                    icon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null
                        )
                    },
                    label = { Text("Perfil") }
                )
            }
        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            item {
                Text(
                    "Hola, ${usuario.nombre}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    "Bienvenido a tu espacio de gestión.",
                    color = TextSecondary
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = UtpColor
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            "Jefatura UTP",
                            color = Color.White
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            "Primero básico",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Gestión curricular y calidad educativa",
                            color = Color.White
                        )
                    }
                }
            }

            item {
                Text(
                    "Gestión pedagógica",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            items(opciones.size) { index ->
                val opcion = opciones[index]

                TarjetaUtp(
                    opcion = opcion,
                    onClick = {
                        onNavigate(opcion.ruta)
                    }
                )
            }

            item {
                OutlinedButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ErrorColor
                    )
                ) {
                    Icon(
                        Icons.Default.Logout,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Cerrar sesión")
                }
            }
        }
    }
}

@Composable
private fun TarjetaUtp(
    opcion: OpcionUtp,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceWhite
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        HistoriaBackground,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    opcion.icono,
                    contentDescription = null,
                    tint = UtpColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    opcion.titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    opcion.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}