package com.example.smartparkguarita.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartparkguarita.viewmodel.AppViewModelProvider
import com.example.smartparkguarita.viewmodel.PorteiroViewModel

/** US04: veículos que entraram e ainda não saíram. */
@Composable
fun PresentesScreen(
    aoVoltar: () -> Unit,
    viewModel: PorteiroViewModel = viewModel<PorteiroViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val presentes by viewModel.presentes.collectAsState()

    TelaBase(titulo = "Veículos presentes (${presentes.size})", aoVoltar = aoVoltar, rolavel = false) {
        if (presentes.isEmpty()) {
            EstadoVazio("Não há veículos no câmpus no momento.")
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 380.dp),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(presentes, key = { it.id }) { registro ->
                    CartaoItem(
                        avatar = registro.placa,
                        titulo = registro.placa,
                        linhas = listOf("Entrada: ${formatarDataHora(registro.entrada)}", "Porteiro: ${registro.porteiro}")
                    )
                }
            }
        }
    }
}
