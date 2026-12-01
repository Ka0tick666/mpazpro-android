package com.duoc.mpazpro.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.duoc.mpazpro.domain.model.Rol
import com.duoc.mpazpro.domain.model.Usuario
import com.duoc.mpazpro.ui.screens.auth.LoginScreen
import com.duoc.mpazpro.ui.screens.docente.DocenteHomeScreen
import com.duoc.mpazpro.ui.screens.estudiante.EstudianteHomeScreen
import com.duoc.mpazpro.ui.screens.utp.UtpHomeScreen
import com.duoc.mpazpro.ui.theme.*
import com.duoc.mpazpro.viewmodel.AuthViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel = viewModel()
) {
    val uiState by authViewModel.uiState
        .collectAsStateWithLifecycle()

    val usuario = uiState.usuario

    if (usuario == null) {

        LoginScreen(
            onLogin = { correo, password ->
                authViewModel.login(correo, password)
            },
            isLoading = uiState.isLoading,
            errorMessage = uiState.errorMessage
        )

    } else {

        key(usuario.id, usuario.rol) {

            NavegacionAutenticada(
                usuario = usuario,
                onLogout = {
                    authViewModel.logout()
                }
            )
        }
    }
}

@Composable
private fun NavegacionAutenticada(
    usuario: Usuario,
    onLogout: () -> Unit
) {

    val navController = rememberNavController()

    val utpVm = if (usuario.rol == Rol.UTP) {
        recordarUtpViewModel(usuario.id)
    } else {
        null
    }

    val docenteVm = if (usuario.rol == Rol.DOCENTE) {
        recordarDocenteViewModel(usuario.id)
    } else {
        null
    }

    val descargasVm = if (usuario.rol == Rol.ESTUDIANTE) {
        recordarDescargasViewModel(usuario.id)
    } else {
        null
    }

    val estudianteVm = if (usuario.rol == Rol.ESTUDIANTE) {
        recordarEstudianteViewModel(usuario.id)
    } else {
        null
    }

    val inicio = when (usuario.rol) {
        Rol.ESTUDIANTE -> Routes.Estudiante.HOME
        Rol.DOCENTE -> Routes.Docente.HOME
        Rol.UTP -> Routes.Utp.HOME
    }

    NavHost(
        navController = navController,
        startDestination = inicio
    ) {

        when (usuario.rol) {

            Rol.ESTUDIANTE -> {

                estudianteGraph(
                    navController = navController,
                    usuario = usuario,
                    vm = requireNotNull(estudianteVm),
                    descargasVm = requireNotNull(descargasVm),
                    onLogout = onLogout
                )
            }

            Rol.DOCENTE -> {
                docenteGraph(
                    navController = navController,
                    usuario = usuario,
                    vm = requireNotNull(docenteVm),
                    onLogout = onLogout
                )
            }

            Rol.UTP -> {

                utpGraph(
                    navController = navController,
                    usuario = usuario,
                    vm = requireNotNull(utpVm),
                    onLogout = onLogout
                )
            }
        }
    }
}

private fun NavGraphBuilder.registrarDestinos(
    destinos: Map<String, String>,
    onBack: () -> Unit
) {
    destinos.forEach { (ruta, titulo) ->

        composable(ruta) {

            PantallaEnDesarrollo(
                titulo = titulo,
                onBack = onBack
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PantallaEnDesarrollo(
    titulo: String,
    onBack: () -> Unit
) {

    Scaffold(
        containerColor = AppBackground,

        topBar = {
            TopAppBar(
                title = {
                    Text(titulo)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {

            Text(
                "Pantalla en desarrollo",
                color = TextSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PerfilUsuarioScreen(
    usuario: Usuario,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {

    Scaffold(
        containerColor = AppBackground,

        topBar = {
            TopAppBar(
                title = {
                    Text("Mi perfil")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Spacer(Modifier.height(24.dp))

            Text(
                "${usuario.nombre} ${usuario.apellido}",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(usuario.correo)

            Text(
                "Jefe UTP",
                color = UtpColor
            )

            HorizontalDivider()

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Cerrar sesión",
                    color = ErrorColor
                )
            }
        }
    }
}