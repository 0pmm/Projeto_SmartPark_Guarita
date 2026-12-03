package com.example.smartparkguarita.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartparkguarita.data.entity.Porteiro
import com.example.smartparkguarita.viewmodel.AdminViewModel
import com.example.smartparkguarita.viewmodel.AppViewModelProvider
import com.example.smartparkguarita.viewmodel.Aviso

/** US14: o administrador cadastra os porteiros que podem entrar no aplicativo. */
@Composable
fun PorteirosScreen(
    aoVoltar: () -> Unit,
    viewModel: AdminViewModel = viewModel<AdminViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val porteiros by viewModel.porteiros.collectAsState()
    val aviso by viewModel.aviso.collectAsState()
    var novo by remember { mutableStateOf(false) }
    var edicao by remember { mutableStateOf<Porteiro?>(null) }
    var exclusao by remember { mutableStateOf<Porteiro?>(null) }
    val formularioAberto = novo || edicao != null

    TelaBase(titulo = "Porteiros", aoVoltar = aoVoltar, rolavel = false) {
        Button(
            onClick = { viewModel.limparAviso(); novo = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Novo porteiro")
        }
        if (!formularioAberto) AvisoTexto(aviso)
        if (porteiros.isEmpty()) EstadoVazio("Nenhum porteiro cadastrado.")
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(porteiros, key = { it.id }) { porteiro ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(porteiro.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Login: ${porteiro.login}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row {
                            TextButton(onClick = { viewModel.limparAviso(); edicao = porteiro }) { Text("Editar") }
                            TextButton(onClick = { exclusao = porteiro }) { Text("Excluir") }
                        }
                    }
                }
            }
        }
    }

    if (formularioAberto) {
        FormularioPorteiro(
            inicial = edicao,
            aviso = aviso,
            aoSalvar = { nome, login, senha ->
                viewModel.salvarPorteiro(edicao?.id ?: 0L, nome, login, senha) { novo = false; edicao = null }
            },
            aoCancelar = { novo = false; edicao = null }
        )
    }
    exclusao?.let { porteiro ->
        ConfirmarDialogo(
            titulo = "Excluir porteiro",
            texto = "Excluir ${porteiro.nome}? Ele não poderá mais entrar no aplicativo.",
            aoConfirmar = { viewModel.excluirPorteiro(porteiro); exclusao = null },
            aoCancelar = { exclusao = null }
        )
    }
}

@Composable
private fun FormularioPorteiro(
    inicial: Porteiro?,
    aviso: Aviso?,
    aoSalvar: (String, String, String) -> Unit,
    aoCancelar: () -> Unit
) {
    var nome by remember { mutableStateOf(inicial?.nome ?: "") }
    var login by remember { mutableStateOf(inicial?.login ?: "") }
    var senha by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(if (inicial == null) "Novo porteiro" else "Editar porteiro") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(nome, { nome = it }, "Nome")
                CampoTexto(login, { login = it }, "Login")
                CampoSenha(senha, { senha = it }, if (inicial == null) "Senha" else "Nova senha (vazio mantém a atual)")
                AvisoTexto(aviso?.takeIf { it.erro })
            }
        },
        confirmButton = { TextButton(onClick = { aoSalvar(nome, login, senha) }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}
