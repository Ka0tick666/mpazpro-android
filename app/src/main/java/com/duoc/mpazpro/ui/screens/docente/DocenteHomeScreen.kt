
package com.duoc.mpazpro.ui.screens.docente

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.duoc.mpazpro.domain.model.Rol
import com.duoc.mpazpro.domain.model.Usuario
import com.duoc.mpazpro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocenteHomeScreen(
    usuario: Usuario,
    onLogout: () -> Unit = {},
    onMaterialClick: () -> Unit = {},
    onActividadesClick: () -> Unit = {},
    onEvaluacionesClick: () -> Unit = {},
    onUnidadesClick: () -> Unit = {},
    onEstudiantesClick: () -> Unit = {}
) {
    var seleccion by rememberSaveable {
        mutableIntStateOf(0)
    }

    val opciones = listOf(
        "Inicio",
        "Material",
        "Estudiantes",
        "Perfil"
    )

    val iconos = listOf(
        Icons.Default.Home,
        Icons.Default.Folder,
        Icons.Default.Groups,
        Icons.Default.Person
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
                                    DocenteColor,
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

                        Text(
                            "MpazPro",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },

                actions = {
                    IconButton(
                        onClick = { seleccion = 3 }
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "Mi perfil",
                            tint = DocenteColor,
                            modifier = Modifier.size(30.dp)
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
                opciones.forEachIndexed { index, opcion ->
                    NavigationBarItem(
                        selected = seleccion == index,
                        onClick = { seleccion = index },
                        icon = {
                            Icon(
                                iconos[index],
                                contentDescription = opcion
                            )
                        },
                        label = {
                            Text(opcion)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DocenteColor,
                            selectedTextColor = DocenteColor,
                            indicatorColor = MatematicaBackground,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (seleccion) {

                0 -> {
                    item {
                        Text(
                            "Hola, ${usuario.nombre}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            "Bienvenido a tu espacio docente.",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = DocenteColor
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Panel docente",
                                        color = Color.White
                                    )

                                    Icon(
                                        Icons.Default.School,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    "Primero básico",
                                    color = Color.White,
                                    style =
                                        MaterialTheme.typography.headlineLarge
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "Enseña, acompaña y revisa el aprendizaje.",
                                    color = Color.White,
                                    style =
                                        MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            "Herramientas docentes",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    item {
                        TarjetaDocente(
                            titulo = "Crear unidad",
                            descripcion = "Preparar una nueva unidad de aprendizaje",
                            icono = Icons.Default.Add,
                            onClick = onUnidadesClick
                        )
                    }

                    item {
                        TarjetaDocente(
                            titulo = "Material educativo",
                            descripcion = "Crear y cargar recursos",
                            icono = Icons.Default.UploadFile,
                            onClick = { seleccion = 1 }
                        )
                    }

                    item {
                        TarjetaDocente(
                            titulo = "Actividades",
                            descripcion = "Asignar desafíos de aprendizaje",
                            icono = Icons.Default.Assignment,
                            onClick = onActividadesClick
                        )
                    }

                    item {
                        TarjetaDocente(
                            titulo = "Evaluaciones",
                            descripcion = "Configurar pruebas e intentos",
                            icono = Icons.Default.FactCheck,
                            onClick = onEvaluacionesClick
                        )
                    }

                    item {
                        TarjetaDocente(
                            titulo = "Estudiantes",
                            descripcion = "Revisar el avance del curso",
                            icono = Icons.Default.Groups,
                            onClick = { seleccion = 2 }
                        )
                    }
                }

                1 -> {
                    item {
                        Text(
                            "Material educativo",
                            style =
                                MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Crea recursos adecuados para primero básico.",
                            color = TextSecondary
                        )
                    }

                    item {
                        Button(
                            onClick = onMaterialClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DocenteColor
                            )
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null
                            )

                            Spacer(Modifier.width(8.dp))

                            Text("Cargar material")
                        }
                    }

                    item {
                        Text(
                            "Asignaturas del curso",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    item {
                        AsignaturaDocente(
                            "Lenguaje y Comunicación",
                            Icons.Default.MenuBook,
                            LenguajeBackground,
                            LenguajeColor
                        )
                    }

                    item {
                        AsignaturaDocente(
                            "Matemática",
                            Icons.Default.Calculate,
                            MatematicaBackground,
                            MatematicaColor
                        )
                    }

                    item {
                        AsignaturaDocente(
                            "Ciencias Naturales",
                            Icons.Default.Science,
                            CienciasBackground,
                            CienciasColor
                        )
                    }

                    item {
                        AsignaturaDocente(
                            "Historia y Geografía",
                            Icons.Default.Public,
                            HistoriaBackground,
                            HistoriaColor
                        )
                    }

                    item {
                        Text(
                            "El material deberá ser revisado por UTP antes de estar disponible para los estudiantes.",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                2 -> {
                    item {
                        Text(
                            "Estudiantes",
                            style =
                                MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Consulta el progreso y aprendizaje del curso.",
                            color = TextSecondary
                        )
                    }

                    item {
                        TarjetaDocente(
                            titulo = "Progreso del curso",
                            descripcion = "Consultar actividades completadas",
                            icono = Icons.Default.BarChart,
                            onClick = onEstudiantesClick
                        )
                    }

                    item {
                        TarjetaDocente(
                            titulo = "Resultados de evaluaciones",
                            descripcion = "Consultar resultados de aprendizaje",
                            icono = Icons.Default.Assessment,
                            onClick = onEstudiantesClick
                        )
                    }
                }

                3 -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = DocenteColor,
                                modifier = Modifier.size(88.dp)
                            )

                            Spacer(Modifier.height(16.dp))

                            Text(
                                "${usuario.nombre} ${usuario.apellido}",
                                style =
                                    MaterialTheme.typography.titleLarge
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                usuario.correo,
                                color = TextSecondary
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Docente · Primero básico",
                                color = DocenteColor
                            )
                        }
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
    }
}

@Composable
private fun TarjetaDocente(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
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
                        MatematicaBackground,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icono,
                    contentDescription = null,
                    tint = DocenteColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    descripcion,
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

@Composable
private fun AsignaturaDocente(
    nombre: String,
    icono: ImageVector,
    fondo: Color,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = fondo
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icono,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(28.dp)
            )

            Spacer(Modifier.width(14.dp))

            Text(
                nombre,
                color = color,
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DocenteHomePreview() {
    MpazProTheme {
        DocenteHomeScreen(
            usuario = Usuario(
                id = 2,
                nombre = "Camila",
                apellido = "Soto",
                correo = "docente@mpazpro.cl",
                rol = Rol.DOCENTE
            )
        )
    }
}
