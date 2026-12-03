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
import com.example.smartparkguarita.viewmodel.AdminViewModel
import com.example.smartparkguarita.viewmodel.AppViewModelProvider
import com.example.smartparkguarita.viewmodel.Aviso

/** US05: cadastrar, editar, excluir servidores e efetivar o cadastro temporário feito pelo porteiro. */
@Composable
fun ServidoresScreen(
    aoVoltar: () -> Unit,
    viewModel: AdminViewModel = viewModel<AdminViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val servidores by viewModel.servidores.collectAsState()
    val aviso by viewModel.aviso.collectAsState()
    var novo by remember { mutableStateOf(false) }
    var edicao by remember { mutableStateOf<Servidor?>(null) }
    var exclusao by remember { mutableStateOf<Servidor?>(null) }
    val formularioAberto = novo || edicao != null

    TelaBase(
        titulo = "Servidores",
        aoVoltar = aoVoltar,
        rolavel = false,
        acaoFlutuante = { BotaoNovo("Novo servidor") { viewModel.limparAviso(); novo = true } }
    ) {
        if (!formularioAberto) AvisoTexto(aviso)
        if (servidores.isEmpty()) EstadoVazio("Nenhum servidor cadastrado.")
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 420.dp),
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(servidores, key = { it.id }) { servidor ->
                CartaoItem(
                    avatar = servidor.nome,
                    titulo = servidor.nome,
                    linhas = listOfNotNull(
                        "Matrícula: ${servidor.matricula}",
                        if (servidor.temporario) "Cadastro temporário feito pelo porteiro" else null
                    ),
                    acoes = {
                        if (servidor.temporario) {
                            TextButton(onClick = { viewModel.efetivarServidor(servidor) }) { Text("Efetivar") }
                        }
                        TextButton(onClick = { viewModel.limparAviso(); edicao = servidor }) { Text("Editar") }
                        TextButton(onClick = { exclusao = servidor }) { Text("Excluir") }
                    }
                )
            }
        }
    }

    if (formularioAberto) {
        FormularioServidor(
            inicial = edicao,
            aviso = aviso,
            aoSalvar = { nome, matricula ->
                viewModel.salvarServidor(edicao?.id ?: 0L, nome, matricula) { novo = false; edicao = null }
            },
            aoCancelar = { novo = false; edicao = null }
        )
    }
    exclusao?.let { servidor ->
        ConfirmarDialogo(
            titulo = "Excluir servidor",
            texto = "Excluir ${servidor.nome}? Os veículos e as trocas temporárias dele também serão excluídos.",
            aoConfirmar = { viewModel.excluirServidor(servidor); exclusao = null },
            aoCancelar = { exclusao = null }
        )
    }
}

@Composable
private fun FormularioServidor(
    inicial: Servidor?,
    aviso: Aviso?,
    aoSalvar: (String, String) -> Unit,
    aoCancelar: () -> Unit
) {
    var nome by remember { mutableStateOf(inicial?.nome ?: "") }
    var matricula by remember { mutableStateOf(inicial?.matricula ?: "") }
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(if (inicial == null) "Novo servidor" else "Editar servidor") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(nome, { nome = it }, "Nome")
                CampoTexto(matricula, { matricula = it }, "Matrícula")
                AvisoTexto(aviso?.takeIf { it.erro })
            }
        },
        confirmButton = { TextButton(onClick = { aoSalvar(nome, matricula) }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}
