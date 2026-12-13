package com.duoc.mpazpro.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import com.duoc.mpazpro.domain.model.Usuario
import com.duoc.mpazpro.ui.screens.docente.*
import com.duoc.mpazpro.viewmodel.DocenteViewModel

@Composable
fun recordarDocenteViewModel(
    usuarioId: Long
): DocenteViewModel {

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

    return viewModel(viewModelStoreOwner = owner)
}

fun NavGraphBuilder.docenteGraph(
    navController: NavHostController,
    usuario: Usuario,
    vm: DocenteViewModel,
    onLogout: () -> Unit
) {

    val volver: () -> Unit = {
        navController.popBackStack()
    }

    composable(Routes.Docente.HOME) {

        DocenteHomeScreen(
            usuario = usuario,
            onLogout = onLogout,
            onUnidadesClick = {
                navController.navigate("docente/unidades")
            },
            onMaterialClick = {
                navController.navigate("docente/materiales")
            },
            onActividadesClick = {
                navController.navigate("docente/actividades")
            },
            onEvaluacionesClick = {
                navController.navigate("docente/estudiantes")
            },
            onEstudiantesClick = {
                navController.navigate("docente/estudiantes")
            }
        )
    }

    composable("docente/unidades") {
        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.prepararUnidadCompleta()
        }

        CrearUnidadDocenteScreen(
            state = state,
            vm = vm,
            onBack = volver
        )
    }

    composable("docente/materiales") {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.cargarMisMateriales()
        }

        MisMaterialesScreen(
            state = state,
            onNuevo = {
                vm.prepararNuevoMaterial()
                navController.navigate("docente/cargar")
            },
            onEditar = { material ->
                vm.prepararNuevoMaterial()
                navController.navigate(
                    "docente/editar/${material.id}"
                )
            },
            onEnviarRevision = vm::enviarRevision,
            onRecargar = vm::cargarMisMateriales,
            onBack = volver
        )
    }

    composable("docente/cargar") {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.cargarAsignaturas()
        }

        CargarMaterialScreen(
            state = state,
            vm = vm,
            onBack = volver
        )
    }

    composable(
        route = "docente/editar/{id}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.LongType
            }
        )
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()

        val id = entrada.arguments?.getLong("id") ?: 0L

        val material = state.materiales.find {
            it.id == id
        }

        if (material != null) {
            EditarMaterialScreen(
                material = material,
                state = state,
                vm = vm,
                onBack = volver
            )
        } else {
            DocenteContenidoNoDisponible(volver)
        }
    }

    composable("docente/actividades") {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.prepararAsignacion()
        }

        AsignarActividadesScreen(
            state = state,
            vm = vm,
            onBack = volver
        )
    }

    composable("docente/estudiantes") {

        val state by vm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            vm.cargarPanelEstudiantes()
        }

        EstudiantesScreen(
            state = state,
            onAsignar = {
                navController.navigate("docente/actividades")
            },
            onVerProgreso = { asignacion ->
                vm.seleccionarAsignacion(asignacion)

                navController.navigate(
                    "docente/progreso/${asignacion.id}"
                )
            },
            onEliminar = vm::eliminarAsignacion,
            onRecargar = vm::cargarPanelEstudiantes,
            onBack = volver
        )
    }

    composable(
        route = "docente/progreso/{id}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.LongType
            }
        )
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()

        val id = entrada.arguments?.getLong("id") ?: 0L

        val asignacion = state.asignacionSeleccionada
            ?.takeIf { it.id == id }

        if (asignacion != null || state.isLoading) {

            ProgresoIndividualScreen(
                state = state,
                onResultados = {
                    vm.limpiarMensajes()

                    navController.navigate(
                        "docente/resultados/$id"
                    )
                },
                onInforme = { informeId ->
                    vm.seleccionarInforme(informeId)

                    navController.navigate(
                        "docente/informe/$informeId"
                    )
                },
                onRecargar = {
                    asignacion?.let {
                        vm.seleccionarAsignacion(it)
                    }
                },
                onBack = volver
            )

        } else {
            DocenteContenidoNoDisponible(volver)
        }
    }

    composable(
        route = "docente/resultados/{id}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.LongType
            }
        )
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()

        val id = entrada.arguments?.getLong("id") ?: 0L

        if (state.asignacionSeleccionada?.id == id) {

            ResultadosEvaluacionScreen(
                state = state,
                onGenerarInforme = vm::generarInforme,
                onVerInforme = { informeId ->

                    vm.seleccionarInforme(informeId)

                    navController.navigate(
                        "docente/informe/$informeId"
                    )
                },
                onBack = volver
            )

        } else {
            DocenteContenidoNoDisponible(volver)
        }
    }

    composable(
        route = "docente/informe/{id}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.LongType
            }
        )
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()

        val id = entrada.arguments?.getLong("id") ?: 0L

        InformePedagogicoScreen(
            state = state.copy(
                informeSeleccionado =
                    state.informeSeleccionado
                        ?.takeIf { it.id == id }
            ),
            onValidar = {
                vm.limpiarMensajes()

                navController.navigate(
                    "docente/validar-informe/$id"
                )
            },
            onBack = volver
        )
    }

    composable(
        route = "docente/validar-informe/{id}",
        arguments = listOf(
            navArgument("id") {
                type = NavType.LongType
            }
        )
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()

        val id = entrada.arguments?.getLong("id") ?: 0L

        ValidarInformeScreen(
            state = state.copy(
                informeSeleccionado =
                    state.informeSeleccionado
                        ?.takeIf { it.id == id }
            ),
            vm = vm,
            onBack = volver
        )
    }
}

@Composable
private fun DocenteContenidoNoDisponible(
    onBack: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBack,
        title = {
            Text("Contenido no disponible")
        },
        text = {
            Text(
                "No se pudo encontrar la informacion solicitada."
            )
        },
        confirmButton = {
            TextButton(onClick = onBack) {
                Text("Volver")
            }
        }
    )
}