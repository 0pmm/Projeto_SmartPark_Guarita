package com.example.smartparkguarita.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartparkguarita.data.entity.Servidor
import com.example.smartparkguarita.data.entity.TrocaTemporaria
import com.example.smartparkguarita.domain.Placa
import com.example.smartparkguarita.domain.SituacaoTroca
import com.example.smartparkguarita.domain.TipoVeiculo
import com.example.smartparkguarita.viewmodel.AdminViewModel
import com.example.smartparkguarita.viewmodel.AppViewModelProvider
import com.example.smartparkguarita.viewmodel.Aviso

/** US07: o administrador cadastra uma troca temporária, que vale só para o dia. */
@Composable
fun TrocasScreen(
    aoVoltar: () -> Unit,
    viewModel: AdminViewModel = viewModel<AdminViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val trocas by viewModel.trocas.collectAsState()
    val servidores by viewModel.servidores.collectAsState()
    val aviso by viewModel.aviso.collectAsState()
    var nova by remember { mutableStateOf(false) }
    var exclusao by remember { mutableStateOf<TrocaTemporaria?>(null) }
    val nomes = servidores.associate { it.id to it.nome }

    TelaBase(titulo = "Trocas temporárias", aoVoltar = aoVoltar, rolavel = false) {
        Button(
            onClick = { viewModel.limparAviso(); nova = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Nova troca temporária")
        }
        if (!nova) AvisoTexto(aviso)
        if (trocas.isEmpty()) EstadoVazio("Nenhuma troca temporária cadastrada.")
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(trocas, key = { it.id }) { troca ->
                CartaoTroca(troca = troca, nomeServidor = nomes[troca.servidorId]) {
                    TextButton(onClick = { exclusao = troca }) { Text("Excluir") }
                }
            }
        }
    }

    if (nova) {
        FormularioTroca(
            titulo = "Nova troca temporária",
            servidores = servidores,
            servidorFixo = null,
            aviso = aviso,
            aoSalvar = { servidorId, placa, tipo, modelo, cor, motivo ->
                viewModel.cadastrarTroca(servidorId, placa, tipo, modelo, cor, motivo) { nova = false }
            },
            aoCancelar = { nova = false }
        )
    }
    exclusao?.let { troca ->
        ConfirmarDialogo(
            titulo = "Excluir troca temporária",
            texto = "Excluir a troca temporária da placa ${troca.placa}?",
            aoConfirmar = { viewModel.excluirTroca(troca); exclusao = null },
            aoCancelar = { exclusao = null }
        )
    }
}

/** Dados de uma troca temporária, usado na lista do administrador e na do servidor. */
@Composable
fun CartaoTroca(
    troca: TrocaTemporaria,
    nomeServidor: String?,
    modifier: Modifier = Modifier,
    acoes: (@Composable RowScope.() -> Unit)? = null
) {
    val situacao = SituacaoTroca.de(troca.fim, System.currentTimeMillis())
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(troca.placa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                EtiquetaSituacao(situacao)
            }
            Text("${troca.tipo.rotulo}: ${troca.modelo}, ${troca.cor}")
            if (nomeServidor != null) {
                Text("Servidor: $nomeServidor", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("Motivo: ${troca.motivo}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Válida até ${formatarDataHora(troca.fim)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (acoes != null) Row(content = acoes)
        }
    }
}

/**
 * Formulário de troca temporária. No administrador o servidor é escolhido na lista;
 * no perfil do servidor ele já vem fixo ([servidorFixo]).
 */
@Composable
fun FormularioTroca(
    titulo: String,
    servidores: List<Servidor>,
    servidorFixo: Servidor?,
    aviso: Aviso?,
    aoSalvar: (Long?, String, TipoVeiculo, String, String, String) -> Unit,
    aoCancelar: () -> Unit
) {
    var servidor by remember { mutableStateOf(servidorFixo) }
    var placa by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf(TipoVeiculo.CARRO) }
    var modelo by remember { mutableStateOf("") }
    var cor by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(titulo) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Vale só hoje, até 23h59, e soma-se ao veículo cadastrado.")
                if (servidorFixo == null) {
                    SeletorServidor(servidores, servidor) { servidor = it }
                }
                CampoTexto(placa, { placa = Placa.normalizar(it).take(7) }, "Placa do veículo", letrasMaiusculas = true)
                SeletorTipo(tipo) { tipo = it }
                CampoTexto(modelo, { modelo = it }, "Modelo")
                CampoTexto(cor, { cor = it }, "Cor")
                CampoTexto(motivo, { motivo = it }, "Motivo (ex.: carro da esposa)")
                AvisoTexto(aviso?.takeIf { it.erro })
            }
        },
        confirmButton = {
            TextButton(onClick = { aoSalvar(servidor?.id, placa, tipo, modelo, cor, motivo) }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}
