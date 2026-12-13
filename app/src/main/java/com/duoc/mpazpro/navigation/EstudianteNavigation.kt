package com.duoc.mpazpro.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.duoc.mpazpro.domain.model.Usuario
import com.duoc.mpazpro.ui.screens.estudiante.*
import com.duoc.mpazpro.viewmodel.EstudianteViewModel
import com.duoc.mpazpro.viewmodel.DescargasViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import android.app.Application

@Composable
fun recordarEstudianteViewModel(
    usuarioId: Long
): EstudianteViewModel {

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

@Composable
fun recordarDescargasViewModel(
    usuarioId: Long
): DescargasViewModel {

    val application =
        LocalContext.current.applicationContext as Application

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

    val vm: DescargasViewModel = viewModel(
        viewModelStoreOwner = owner,
        factory = ViewModelProvider.AndroidViewModelFactory
            .getInstance(application)
    )

    LaunchedEffect(usuarioId) {
        vm.iniciar(usuarioId)
    }

    return vm
}

fun NavGraphBuilder.estudianteGraph(
    navController: NavHostController,
    usuario: Usuario,
    vm: EstudianteViewModel,
    descargasVm: DescargasViewModel,
    onLogout: () -> Unit
) {

    composable(Routes.Estudiante.HOME) {

        LaunchedEffect(usuario.id) {
            vm.cargarAsignaciones()
        }

        val state by vm.uiState.collectAsStateWithLifecycle()

        val descargasState by descargasVm.uiState.collectAsStateWithLifecycle()

        EstudianteHomeScreen(
            usuario = usuario,
            progreso = state.progresoGeneral,
            asignacionesReales = state.asignaciones,
            descargasState = descargasState,
            onAbrirDescarga = { id ->
                navController.navigate(
                    Routes.Estudiante.descarga(id)
                )
            },
            onEliminarDescarga = descargasVm::eliminar,
            isLoading = state.isLoading,
            errorMessage = state.errorMessage,
            onRecargar = vm::cargarAsignaciones,
            onAsignaturaClick = { id ->
                navController.navigate(
                    Routes.Estudiante.unidades(id)
                )
            },
            onLogout = onLogout
        )
    }

    composable(
        route = Routes.Estudiante.UNIDADES,
        arguments = argumentosId()
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()
        val id = entrada.arguments?.getLong("id") ?: 0L

        LaunchedEffect(id) {
            vm.cargarAsignaciones()
        }

        UnidadesScreen(
            asignaturaId = id,
            asignaciones = state.asignaciones,
            isLoading = state.isLoading,
            errorMessage = state.errorMessage,
            onSeleccionar = { asignacion ->
                vm.seleccionarAsignacion(asignacion)

                navController.navigate(
                    Routes.Estudiante.objetivos(asignacion.id)
                )
            },
            onRecargar = vm::cargarAsignaciones,
            onBack = {
                navController.popBackStack()
            }
        )
    }

    composable(
        route = Routes.Estudiante.OBJETIVOS,
        arguments = argumentosId()
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()
        val id = entrada.arguments?.getLong("id") ?: 0L

        if (state.asignacionSeleccionada?.id == id) {

            ObjetivosScreen(
                state = state,
                onMaterial = { materialId ->
                    vm.limpiarError()

                    navController.navigate(
                        Routes.Estudiante.leccion(materialId)
                    )
                },
                onActividad = { actividadId ->
                    vm.limpiarResultados()
                    vm.limpiarError()

                    navController.navigate(
                        Routes.Estudiante.actividades(actividadId)
                    )
                },
                onDesafio = { desafioId ->
                    vm.limpiarResultados()
                    vm.limpiarError()

                    navController.navigate(
                        Routes.Estudiante.desafios(desafioId)
                    )
                },
                onEvaluacion = { evaluacionId ->
                    vm.limpiarResultados()
                    vm.limpiarError()

                    navController.navigate(
                        Routes.Estudiante.evaluacion(evaluacionId)
                    )
                },
                onRecargar = vm::recargarContenido,
                onBack = {
                    navController.popBackStack()
                }
            )

        } else {
            ContenidoNoDisponible {
                navController.popBackStack()
            }
        }
    }

    composable(
        route = Routes.Estudiante.LECCION,
        arguments = argumentosId()
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()
        val id = entrada.arguments?.getLong("id") ?: 0L

        val material = state.materiales.find {
            it.id == id
        }

        var completando by remember {
            mutableStateOf(false)
        }

        val descargasState by descargasVm.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(
            completando,
            state.isLoading,
            state.errorMessage
        ) {
            if (completando && !state.isLoading) {
                completando = false

                if (state.errorMessage == null) {
                    navController.popBackStack()
                }
            }
        }

        if (material != null) {

            LeccionScreen(
                material = material,
                isLoading = state.isLoading,
                errorMessage = state.errorMessage,
                onCompletar = {
                    vm.completarMaterial(material.id)
                    completando = true
                },
                onDescargar = {
                    state.asignacionSeleccionada?.let { asignacion ->
                        descargasVm.limpiarMensajes()
                        descargasVm.descargar(asignacion, material)
                    }
                },
                onBack = {
                    if (!state.isLoading) {
                        navController.popBackStack()
                    }
                }
            )

            if (
                descargasState.descargando ||
                descargasState.mensaje != null ||
                descargasState.error != null
            ) {
                AlertDialog(
                    onDismissRequest = {
                        if (!descargasState.descargando) {
                            descargasVm.limpiarMensajes()
                        }
                    },
                    title = { Text("Descargar leccion") },
                    text = {
                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {
                            if (descargasState.descargando) {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("Guardando material educativo...")
                            } else {
                                Text(
                                    descargasState.error
                                        ?: descargasState.mensaje.orEmpty()
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            enabled = !descargasState.descargando,
                            onClick = descargasVm::limpiarMensajes
                        ) {
                            Text("Aceptar")
                        }
                    }
                )
            }

        } else {
            ContenidoNoDisponible {
                navController.popBackStack()
            }
        }
    }

    composable(
        route = Routes.Estudiante.DETALLE_DESCARGA,
        arguments = argumentosId()
    ) { entrada ->

        val state by descargasVm.uiState.collectAsStateWithLifecycle()
        val id = entrada.arguments?.getLong("id") ?: 0L

        val material = state.descargas.find {
            it.materialId == id &&
            it.usuarioId == usuario.id
        }

        if (material != null) {
            DetalleDescargaScreen(
                material = material,
                onBack = {
                    navController.popBackStack()
                }
            )
        } else {
            ContenidoNoDisponible {
                navController.popBackStack()
            }
        }
    }

    composable(
        route = Routes.Estudiante.ACTIVIDADES,
        arguments = argumentosId()
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()
        val id = entrada.arguments?.getLong("id") ?: 0L

        val actividad = state.actividades.find {
            it.id == id
        }

        if (actividad != null) {

            val resultado = state.resultadoActividad
                ?.takeIf { it.actividadId == id }

            if (resultado != null) {

                ResultadosScreen(
                    preguntas = actividad.preguntas,
                    resultadoActividad = resultado,
                    resultadoEvaluacion = null,
                    onContinuar = {
                        vm.limpiarResultados()
                        navController.popBackStack()
                    }
                )

            } else {

                ActividadesScreen(
                    actividad = actividad,
                    isLoading = state.isLoading,
                    errorMessage = state.errorMessage,
                    onEnviar = { respuestas ->
                        vm.responderActividad(id, respuestas)
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

        } else {
            ContenidoNoDisponible {
                navController.popBackStack()
            }
        }
    }

    composable(
        route = Routes.Estudiante.DESAFIOS,
        arguments = argumentosId()
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()
        val id = entrada.arguments?.getLong("id") ?: 0L

        val desafio = state.desafios.find {
            it.id == id
        }

        if (desafio != null) {

            val resultado = state.resultadoActividad
                ?.takeIf { it.actividadId == id }

            if (resultado != null) {

                ResultadosScreen(
                    preguntas = desafio.preguntas,
                    resultadoActividad = resultado,
                    resultadoEvaluacion = null,
                    onContinuar = {
                        vm.limpiarResultados()
                        navController.popBackStack()
                    }
                )

            } else {

                DesafiosScreen(
                    desafio = desafio,
                    isLoading = state.isLoading,
                    errorMessage = state.errorMessage,
                    onEnviar = { respuestas ->
                        vm.responderActividad(id, respuestas)
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

        } else {
            ContenidoNoDisponible {
                navController.popBackStack()
            }
        }
    }

    composable(
        route = Routes.Estudiante.EVALUACION,
        arguments = argumentosId()
    ) { entrada ->

        val state by vm.uiState.collectAsStateWithLifecycle()
        val id = entrada.arguments?.getLong("id") ?: 0L

        val disponible = state.evaluaciones.find {
            it.evaluacion.id == id
        }

        if (disponible != null) {

            val resultado = state.resultadoEvaluacion
                ?.takeIf { it.evaluacionId == id }

            if (resultado != null) {

                ResultadosScreen(
                    preguntas = disponible.evaluacion.preguntas,
                    resultadoActividad = null,
                    resultadoEvaluacion = resultado,
                    onContinuar = {
                        vm.limpiarResultados()
                        navController.popBackStack()
                    }
                )

            } else {

                EvaluacionScreen(
                    disponible = disponible,
                    isLoading = state.isLoading,
                    errorMessage = state.errorMessage,
                    onEnviar = { respuestas ->
                        vm.responderEvaluacion(id, respuestas)
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

        } else {
            ContenidoNoDisponible {
                navController.popBackStack()
            }
        }
    }
}

private fun argumentosId() = listOf(
    navArgument("id") {
        type = NavType.LongType
    }
)

@Composable
private fun ContenidoNoDisponible(
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("El contenido no esta disponible.")

            Button(onClick = onBack) {
                Text("Volver")
            }
        }
    }
}