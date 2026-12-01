package com.duoc.mpazpro.ui.screens.utp

import androidx.compose.runtime.Composable
import com.duoc.mpazpro.viewmodel.UtpUiState
import com.duoc.mpazpro.viewmodel.UtpViewModel

@Composable
fun CrearEvaluacionScreen(
    state: UtpUiState,
    vm: UtpViewModel,
    onBack: () -> Unit
) {
    CrearActividadScreen(
        state = state,
        vm = vm,
        onBack = onBack,
        tipo = "EVALUACION"
    )
}