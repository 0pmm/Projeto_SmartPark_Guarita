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
import com.example.smartparkguarita.viewmodel.AdminViewModel
import com.example.smartparkguarita.viewmodel.AppViewModelProvider

/** US17: ocorrências registradas pelos porteiros. */
@Composable
fun OcorrenciasScreen(
    aoVoltar: () -> Unit,
    viewModel: AdminViewModel = viewModel<AdminViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val ocorrencias by viewModel.ocorrencias.collectAsState()

    TelaBase(titulo = "Ocorrências", aoVoltar = aoVoltar, rolavel = false) {
        if (ocorrencias.isEmpty()) EstadoVazio("Nenhuma ocorrência registrada.")
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 420.dp),
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(ocorrencias, key = { it.id }) { ocorrencia ->
                CartaoItem(
                    avatar = "!",
                    titulo = ocorrencia.placa,
                    linhas = listOf(
                        ocorrencia.descricao,
                        "${formatarDataHora(ocorrencia.instante)}, porteiro ${ocorrencia.porteiro}"
                    )
                )
            }
        }
    }
}
