package com.example.smartparkguarita.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(ocorrencias, key = { it.id }) { ocorrencia ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(ocorrencia.placa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(ocorrencia.descricao)
                        Text(
                            "${formatarDataHora(ocorrencia.instante)}, porteiro ${ocorrencia.porteiro}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
