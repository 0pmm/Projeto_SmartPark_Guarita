package com.example.smartparkguarita.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartparkguarita.viewmodel.AppViewModelProvider
import com.example.smartparkguarita.viewmodel.ServidorViewModel

/** US09 e US10: registrar uma troca temporária para o dia, que vale direto, e acompanhar os registros. */
@Composable
fun ServidorHomeScreen(
    servidorId: Long,
    aoSair: () -> Unit,
    viewModel: ServidorViewModel = viewModel<ServidorViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    LaunchedEffect(servidorId) { viewModel.selecionar(servidorId) }
    val servidores by viewModel.servidores.collectAsState()
    val trocas by viewModel.trocas.collectAsState()
    val aviso by viewModel.aviso.collectAsState()
    val servidor = servidores.firstOrNull { it.id == servidorId }
    var nova by remember { mutableStateOf(false) }

    TelaBase(titulo = "Servidor/Professor", aoVoltar = aoSair, rolavel = false, rotuloVoltar = "Sair") {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Olá, ${servidor?.nome ?: "servidor"}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Está vindo com outro veículo hoje? Registre aqui. A autorização vale só hoje, até 23h59, " +
                        "e soma-se ao seu veículo cadastrado.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Button(
                    onClick = { viewModel.limparAviso(); nova = true },
                    enabled = servidor != null,
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Registrar troca temporária", fontSize = 18.sp)
                }
            }
        }
        if (!nova) AvisoTexto(aviso)
        Text("Meus registros", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (trocas.isEmpty()) EstadoVazio("Você ainda não registrou nenhuma troca.")
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 420.dp),
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(trocas, key = { it.id }) { troca ->
                CartaoTroca(troca = troca, nomeServidor = null)
            }
        }
    }

    if (nova && servidor != null) {
        FormularioTroca(
            titulo = "Registrar troca temporária",
            servidores = emptyList(),
            servidorFixo = servidor,
            aviso = aviso,
            aoSalvar = { _, placa, tipo, modelo, cor, motivo ->
                viewModel.registrarTroca(servidor.id, placa, tipo, modelo, cor, motivo) { nova = false }
            },
            aoCancelar = { nova = false }
        )
    }
}
