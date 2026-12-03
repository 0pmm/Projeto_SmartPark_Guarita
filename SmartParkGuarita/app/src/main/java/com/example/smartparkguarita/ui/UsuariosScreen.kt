package com.example.smartparkguarita.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartparkguarita.data.entity.Servidor
import com.example.smartparkguarita.data.entity.Usuario
import com.example.smartparkguarita.domain.Perfil
import com.example.smartparkguarita.viewmodel.AdminViewModel
import com.example.smartparkguarita.viewmodel.AppViewModelProvider
import com.example.smartparkguarita.viewmodel.Aviso

/** US14: o administrador cadastra quem entra no aplicativo e define o perfil de cada um. */
@Composable
fun UsuariosScreen(
    aoVoltar: () -> Unit,
    viewModel: AdminViewModel = viewModel<AdminViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val usuarios by viewModel.usuarios.collectAsState()
    val servidores by viewModel.servidores.collectAsState()
    val aviso by viewModel.aviso.collectAsState()
    var novo by remember { mutableStateOf(false) }
    var edicao by remember { mutableStateOf<Usuario?>(null) }
    var exclusao by remember { mutableStateOf<Usuario?>(null) }
    val formularioAberto = novo || edicao != null
    val nomes = servidores.associate { it.id to it.nome }

    TelaBase(
        titulo = "Usuários",
        aoVoltar = aoVoltar,
        rolavel = false,
        acaoFlutuante = { BotaoNovo("Novo usuário") { viewModel.limparAviso(); novo = true } }
    ) {
        if (!formularioAberto) AvisoTexto(aviso)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 420.dp),
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(usuarios, key = { it.id }) { usuario ->
                CartaoItem(
                    avatar = usuario.nome,
                    titulo = usuario.nome,
                    linhas = listOfNotNull(
                        "Login: ${usuario.login}. Perfil: ${usuario.perfil.rotulo}",
                        if (usuario.perfil == Perfil.SERVIDOR) {
                            "Servidor: ${nomes[usuario.servidorId] ?: "não encontrado"}"
                        } else {
                            null
                        }
                    ),
                    acoes = {
                        TextButton(onClick = { viewModel.limparAviso(); edicao = usuario }) { Text("Editar") }
                        TextButton(onClick = { exclusao = usuario }) { Text("Excluir") }
                    }
                )
            }
        }
    }

    if (formularioAberto) {
        FormularioUsuario(
            inicial = edicao,
            servidores = servidores,
            aviso = aviso,
            aoSalvar = { nome, login, senha, perfil, servidorId ->
                viewModel.salvarUsuario(edicao?.id ?: 0L, nome, login, senha, perfil, servidorId) {
                    novo = false
                    edicao = null
                }
            },
            aoCancelar = { novo = false; edicao = null }
        )
    }
    exclusao?.let { usuario ->
        ConfirmarDialogo(
            titulo = "Excluir usuário",
            texto = "Excluir ${usuario.nome}? Ele não poderá mais entrar no aplicativo.",
            aoConfirmar = { viewModel.excluirUsuario(usuario); exclusao = null },
            aoCancelar = { exclusao = null }
        )
    }
}

@Composable
private fun FormularioUsuario(
    inicial: Usuario?,
    servidores: List<Servidor>,
    aviso: Aviso?,
    aoSalvar: (String, String, String, Perfil, Long?) -> Unit,
    aoCancelar: () -> Unit
) {
    var nome by remember { mutableStateOf(inicial?.nome ?: "") }
    var login by remember { mutableStateOf(inicial?.login ?: "") }
    var senha by remember { mutableStateOf("") }
    var perfil by remember { mutableStateOf(inicial?.perfil ?: Perfil.PORTEIRO) }
    var servidor by remember { mutableStateOf(servidores.firstOrNull { it.id == inicial?.servidorId }) }
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(if (inicial == null) "Novo usuário" else "Editar usuário") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampoTexto(nome, { nome = it }, "Nome")
                CampoTexto(login, { login = it }, "Login")
                CampoSenha(senha, { senha = it }, if (inicial == null) "Senha" else "Nova senha (vazio mantém a atual)")
                Text("Perfil", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Perfil.entries.forEach { opcao ->
                        FilterChip(
                            selected = opcao == perfil,
                            onClick = { perfil = opcao },
                            label = { Text(opcao.rotulo) }
                        )
                    }
                }
                if (perfil == Perfil.SERVIDOR) {
                    SeletorServidor(servidores, servidor) { servidor = it }
                }
                AvisoTexto(aviso?.takeIf { it.erro })
            }
        },
        confirmButton = {
            TextButton(onClick = { aoSalvar(nome, login, senha, perfil, servidor?.id) }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}
