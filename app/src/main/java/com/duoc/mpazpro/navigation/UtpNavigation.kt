package com.duoc.mpazpro.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.duoc.mpazpro.domain.model.Usuario
import com.duoc.mpazpro.ui.screens.utp.*
import com.duoc.mpazpro.viewmodel.UtpViewModel

@Composable
fun recordarUtpViewModel(
    usuarioId: Long
): UtpViewModel {

    val owner = remember(usuarioId) {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }

    DisposableEffect(owner) {
        onDispose {
            owner.viewModelStore.clear()
        }
    }

    return viewModel(
        viewModelStoreOwner = owner
    )
}

fun NavGraphBuilder.utpGraph(
    navController: NavHostController,
    usuario: Usuario,
    vm: UtpViewModel,
    onLogout: () -> Unit
) {

    val volver: () -> Unit = {
        navController.popBackStack()
    }

    composable(Routes.Utp.HOME) {

        UtpHomeScreen(
            usuario = usuario,
            onNavigate = { ruta ->

                vm.limpiarMensajes()

                if (ruta == Routes.Utp.CARGAR) {
                    vm.prepararNuevoMaterial()
                }

                navController.navigate(ruta) {
                    launchSingleTop = true
                }
            },
            onLogout = onLogout
        )
    }

    composable(Routes.Utp.ASIGNATURAS) {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.cargarAsignaturas()
        }

        GestionAsignaturasScreen(
            state = state,
            vm = vm,
            onUnidades = { asignatura ->

                vm.seleccionarAsignatura(asignatura)

                navController.navigate(
                    Routes.Utp.UNIDADES
                )
            },
            onBack = volver
        )
    }

    composable(Routes.Utp.UNIDADES) {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            if (state.asignaturas.isEmpty()) {
                vm.cargarAsignaturas()
            }
        }

        GestionUnidadesScreen(
            state = state,
            vm = vm,
            onObjetivos = { unidad ->

                vm.seleccionarUnidad(unidad)

                navController.navigate(
                    Routes.Utp.OBJETIVOS
                )
            },
            onBack = volver
        )
    }

    composable(Routes.Utp.OBJETIVOS) {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            if (state.asignaturas.isEmpty()) {
                vm.cargarAsignaturas()
            }
        }

        GestionObjetivosScreen(
            state = state,
            vm = vm,
            onBack = volver
        )
    }

    composable(Routes.Utp.CARGAR) {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.cargarAsignaturas()
        }

        UtpCargarMaterialScreen(
            state = state,
            vm = vm,
            onBack = volver
        )
    }

    composable(
        route = Routes.Utp.EDITAR,
        arguments = listOf(
            navArgument("id") {
                type = NavType.LongType
            }
        )
    ) { entry ->

        val state by vm.uiState.collectAsStateWithLifecycle()

        val id = entry.arguments?.getLong("id")

        val material = state.materialSeleccionado
            ?.takeIf { it.id == id }

        if (material != null) {

            UtpCargarMaterialScreen(
                state = state,
                vm = vm,
                material = material,
                onBack = volver
            )

        } else {

            PantallaEnDesarrollo(
                titulo = "Material no disponible",
                onBack = volver
            )
        }
    }

    composable(Routes.Utp.REVISION) {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.cargarPendientes()
        }

        MaterialPendienteScreen(
            state = state,
            onRevisar = { material ->

                vm.seleccionarMaterial(material)

                navController.navigate(
                    "utp/revision/${material.id}"
                )
            },
            onRecargar = {
                vm.cargarPendientes()
            },
            onBack = volver
        )
    }

    composable(
        route = Routes.Utp.DETALLE_REVISION,
        arguments = listOf(
            navArgument("id") {
                type = NavType.LongType
            }
        )
    ) { entry ->

        val state by vm.uiState.collectAsStateWithLifecycle()

        val id = entry.arguments?.getLong("id")

        val material = state.materialSeleccionado
            ?.takeIf { it.id == id }

        DetalleRevisionScreen(
            state = state.copy(
                materialSeleccionado = material
            ),
            onAutorizar = {

                if (material != null) {
                    vm.limpiarMensajes()

                    navController.navigate(
                        "utp/autorizar/${material.id}"
                    )
                }
            },
            onRechazar = {

                if (material != null) {
                    vm.limpiarMensajes()

                    navController.navigate(
                        "utp/rechazar/${material.id}"
                    )
                }
            },
            onBack = volver
        )
    }

    composable(
        route = Routes.Utp.AUTORIZAR,
        arguments = listOf(
            navArgument("id") {
                type = NavType.LongType
            }
        )
    ) { entry ->

        val state by vm.uiState.collectAsStateWithLifecycle()

        val id = entry.arguments?.getLong("id")

        AutorizarMaterialScreen(
            state = state.copy(
                materialSeleccionado =
                    state.materialSeleccionado
                        ?.takeIf { it.id == id }
            ),
            vm = vm,
            rechazar = false,
            onBack = volver
        )
    }

    composable(
        route = "utp/rechazar/{id}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.LongType
            }
        )
    ) { entry ->

        val state by vm.uiState.collectAsStateWithLifecycle()

        val id = entry.arguments?.getLong("id")

        AutorizarMaterialScreen(
            state = state.copy(
                materialSeleccionado =
                    state.materialSeleccionado
                        ?.takeIf { it.id == id }
            ),
            vm = vm,
            rechazar = true,
            onBack = volver
        )
    }

    composable(Routes.Utp.PUBLICACIONES) {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.cargarMateriales()
        }

        PublicacionesScreen(
            state = state,
            vm = vm,
            onNuevo = {

                vm.prepararNuevoMaterial()

                navController.navigate(
                    Routes.Utp.CARGAR
                )
            },
            onEditar = { material ->

                vm.seleccionarMaterial(material)

                navController.navigate(
                    "utp/editar/${material.id}"
                )
            },
            onRevisar = { material ->

                vm.seleccionarMaterial(material)

                navController.navigate(
                    "utp/revision/${material.id}"
                )
            },
            onBack = volver
        )
    }

    composable(Routes.Utp.ACTIVIDADES) {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            if (state.asignaturas.isEmpty()) {
                vm.cargarAsignaturas()
            }
        }

        CrearActividadScreen(
            state = state,
            vm = vm,
            onBack = volver
        )
    }

    composable(Routes.Utp.DESAFIOS) {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            if (state.asignaturas.isEmpty()) {
                vm.cargarAsignaturas()
            }
        }

        CrearDesafioScreen(
            state = state,
            vm = vm,
            onBack = volver
        )
    }

    composable(Routes.Utp.EVALUACIONES) {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            if (state.asignaturas.isEmpty()) {
                vm.cargarAsignaturas()
            }
        }

        CrearEvaluacionScreen(
            state = state,
            vm = vm,
            onBack = volver
        )
    }

    composable(Routes.Utp.HISTORIAL) {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.cargarHistorial()
        }

        HistorialScreen(
            state = state,
            onRecargar = {
                vm.cargarHistorial()
            },
            onBack = volver
        )
    }

    composable(Routes.Utp.PERFIL) {

        PerfilUsuarioScreen(
            usuario = usuario,
            onBack = volver,
            onLogout = onLogout
        )
    }
}