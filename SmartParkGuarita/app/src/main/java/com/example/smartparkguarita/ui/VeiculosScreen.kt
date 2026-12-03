package com.example.smartparkguarita.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartparkguarita.data.entity.Servidor
import com.example.smartparkguarita.data.entity.Veiculo
import com.example.smartparkguarita.domain.Placa
import com.example.smartparkguarita.domain.TipoVeiculo
import com.example.smartparkguarita.viewmodel.AdminViewModel
import com.example.smartparkguarita.viewmodel.AppViewModelProvider
import com.example.smartparkguarita.viewmodel.Aviso

/** US06: cadastrar, editar e excluir os veículos (carros e motos) de cada servidor. */
@Composable
fun VeiculosScreen(
    aoVoltar: () -> Unit,
    viewModel: AdminViewModel = viewModel<AdminViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val veiculos by viewModel.veiculos.collectAsState()
    val servidores by viewModel.servidores.collectAsState()
    val aviso by viewModel.aviso.collectAsState()
    var novo by remember { mutableStateOf(false) }
    var edicao by remember { mutableStateOf<Veiculo?>(null) }
    var exclusao by remember { mutableStateOf<Veiculo?>(null) }
    val formularioAberto = novo || edicao != null
    val nomes = servidores.associate { it.id to it.nome }

    TelaBase(
        titulo = "Veículos",
        aoVoltar = aoVoltar,
        rolavel = false,
        acaoFlutuante = { BotaoNovo("Novo veículo") { viewModel.limparAviso(); novo = true } }
    ) {
        if (!formularioAberto) AvisoTexto(aviso)
        if (veiculos.isEmpty()) EstadoVazio("Nenhum veículo cadastrado.")
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 420.dp),
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(veiculos, key = { it.id }) { veiculo ->
                CartaoItem(
                    avatar = veiculo.tipo.rotulo,
                    titulo = veiculo.placa,
                    linhas = listOf(
                        "${veiculo.tipo.rotulo}: ${veiculo.modelo}, ${veiculo.cor}",
                        "Servidor: ${nomes[veiculo.servidorId] ?: "não encontrado"}"
                    ),
                    acoes = {
                        TextButton(onClick = { viewModel.limparAviso(); edicao = veiculo }) { Text("Editar") }
                        TextButton(onClick = { exclusao = veiculo }) { Text("Excluir") }
                    }
                )
            }
        }
    }

    if (formularioAberto) {
        FormularioVeiculo(
            inicial = edicao,
            servidores = servidores,
            aviso = aviso,
            aoSalvar = { placa, tipo, modelo, cor, servidorId ->
                viewModel.salvarVeiculo(edicao?.id ?: 0L, placa, tipo, modelo, cor, servidorId) {
                    novo = false
                    edicao = null
                }
            },
            aoCancelar = { novo = false; edicao = null }
        )
    }
    exclusao?.let { veiculo ->
        ConfirmarDialogo(
            titulo = "Excluir veículo",
            texto = "Excluir o veículo ${veiculo.placa}?",
            aoConfirmar = { viewModel.excluirVeiculo(veiculo); exclusao = null },
            aoCancelar = { exclusao = null }
        )
    }
}

@Composable
private fun FormularioVeiculo(
    inicial: Veiculo?,
    servidores: List<Servidor>,
    aviso: Aviso?,
    aoSalvar: (String, TipoVeiculo, String, String, Long?) -> Unit,
    aoCancelar: () -> Unit
) {
    var placa by remember { mutableStateOf(inicial?.placa ?: "") }
    var tipo by remember { mutableStateOf(inicial?.tipo ?: TipoVeiculo.CARRO) }
    var modelo by remember { mutableStateOf(inicial?.modelo ?: "") }
    var cor by remember { mutableStateOf(inicial?.cor ?: "") }
    var servidor by remember { mutableStateOf(servidores.firstOrNull { it.id == inicial?.servidorId }) }
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(if (inicial == null) "Novo veículo" else "Editar veículo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(placa, { placa = Placa.normalizar(it).take(7) }, "Placa", letrasMaiusculas = true)
                SeletorTipo(tipo) { tipo = it }
                CampoTexto(modelo, { modelo = it }, "Modelo")
                CampoTexto(cor, { cor = it }, "Cor")
                SeletorServidor(servidores, servidor) { servidor = it }
                AvisoTexto(aviso?.takeIf { it.erro })
            }
        },
        confirmButton = {
            TextButton(onClick = { aoSalvar(placa, tipo, modelo, cor, servidor?.id) }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}
