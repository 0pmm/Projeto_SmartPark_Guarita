package com.example.smartparkguarita.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartparkguarita.domain.ResultadoConsulta
import com.example.smartparkguarita.domain.TipoVeiculo
import com.example.smartparkguarita.ui.theme.ErroFundo
import com.example.smartparkguarita.ui.theme.ErroTexto
import com.example.smartparkguarita.ui.theme.SucessoFundo
import com.example.smartparkguarita.ui.theme.SucessoTexto
import com.example.smartparkguarita.viewmodel.AppViewModelProvider
import com.example.smartparkguarita.viewmodel.Aviso
import com.example.smartparkguarita.viewmodel.PorteiroUiState
import com.example.smartparkguarita.viewmodel.PorteiroViewModel

/** US01 a US03, US15 e US16: consultar a placa, registrar entrada e saída e tratar placa não autorizada. */
@Composable
fun PorteiroScreen(
    aoSair: () -> Unit,
    aoVerPresentes: () -> Unit,
    viewModel: PorteiroViewModel = viewModel<PorteiroViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val estado by viewModel.estado.collectAsState()
    val presentes by viewModel.presentes.collectAsState()
    val usuario by viewModel.usuario.collectAsState()
    var liberando by remember { mutableStateOf(false) }
    var acionandoSuperior by remember { mutableStateOf(false) }

    TelaBase(
        titulo = "Porteiro: ${usuario?.nome.orEmpty()}",
        aoVoltar = { viewModel.sair(); aoSair() },
        rotuloVoltar = "Sair"
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val consulta: @Composable () -> Unit = {
                PainelConsulta(
                    estado = estado,
                    viewModel = viewModel,
                    aoLiberar = { viewModel.limparErroLiberacao(); liberando = true },
                    aoAcionarSuperior = { acionandoSuperior = true }
                )
            }
            val portaria: @Composable () -> Unit = {
                PainelPortaria(
                    estado = estado,
                    viewModel = viewModel,
                    quantidadePresentes = presentes.size,
                    aoVerPresentes = aoVerPresentes
                )
            }
            if (maxWidth >= 800.dp) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(modifier = Modifier.weight(1.2f)) { consulta() }
                    Column(modifier = Modifier.weight(1f)) { portaria() }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    consulta()
                    portaria()
                }
            }
        }
    }

    if (liberando) {
        FormularioLiberacao(
            placa = estado.placa,
            erro = estado.erroLiberacao,
            aoSalvar = { nome, matricula, tipo, modelo, cor, motivo ->
                viewModel.liberarServidor(nome, matricula, tipo, modelo, cor, motivo) { liberando = false }
            },
            aoCancelar = { liberando = false }
        )
    }
    if (acionandoSuperior) {
        ConfirmarDialogo(
            titulo = "Acionar o superior",
            texto = "Registrar a ocorrência da placa ${estado.placa}? Depois, avise o seu superior.",
            aoConfirmar = { viewModel.acionarSuperior(); acionandoSuperior = false },
            aoCancelar = { acionandoSuperior = false },
            rotuloConfirmar = "Registrar"
        )
    }
}

@Composable
private fun PainelConsulta(
    estado: PorteiroUiState,
    viewModel: PorteiroViewModel,
    aoLiberar: () -> Unit,
    aoAcionarSuperior: () -> Unit
) {
    Card(shape = RoundedCornerShape(24.dp), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Column(modifier = Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("Consulta de placa", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = estado.placa,
                onValueChange = viewModel::aoMudarPlaca,
                label = { Text("Placa") },
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 6.sp
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(onSearch = { viewModel.consultar() }),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = viewModel::consultar,
                enabled = estado.podeConsultar,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Consultar", fontSize = 18.sp)
            }

            AnimatedVisibility(visible = estado.resultado != null) {
                estado.resultado?.let { CartaoResultado(it) }
            }

            if (estado.naoAutorizado) {
                Button(onClick = aoLiberar, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("É servidor: cadastrar e liberar")
                }
                OutlinedButton(onClick = aoAcionarSuperior, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("Não é servidor: acionar o superior")
                }
            }
        }
    }
}

@Composable
private fun PainelPortaria(
    estado: PorteiroUiState,
    viewModel: PorteiroViewModel,
    quantidadePresentes: Int,
    aoVerPresentes: () -> Unit
) {
    Card(shape = RoundedCornerShape(24.dp), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Column(modifier = Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Portaria", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            estado.mensagem?.let { AvisoTexto(Aviso(it, estado.mensagemEhErro)) }
            Button(
                onClick = viewModel::registrarEntrada,
                enabled = estado.podeRegistrarEntrada,
                modifier = Modifier.fillMaxWidth().height(64.dp)
            ) {
                Text("Registrar entrada", fontSize = 18.sp)
            }
            FilledTonalButton(
                onClick = viewModel::registrarSaida,
                enabled = estado.podeConsultar,
                modifier = Modifier.fillMaxWidth().height(64.dp)
            ) {
                Text("Registrar saída", fontSize = 18.sp)
            }
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    "$quantidadePresentes",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    if (quantidadePresentes == 1) "veículo no câmpus" else "veículos no câmpus",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = aoVerPresentes, modifier = Modifier.fillMaxWidth()) {
                Text("Veículos presentes ($quantidadePresentes)")
            }
        }
    }
}

@Composable
private fun CartaoResultado(resultado: ResultadoConsulta) {
    val (titulo, detalhe, autorizado) = when (resultado) {
        is ResultadoConsulta.Autorizado ->
            Triple("AUTORIZADO", "${resultado.servidor} - ${resultado.modelo}", true)
        is ResultadoConsulta.AutorizadoTroca ->
            Triple(
                "AUTORIZADO - TROCA TEMPORÁRIA",
                "${resultado.servidor}. Válida até ${formatarDataHora(resultado.validoAte)}",
                true
            )
        is ResultadoConsulta.NaoAutorizado ->
            Triple("NÃO AUTORIZADO", "A placa ${resultado.placa} não consta no cadastro", false)
        ResultadoConsulta.PlacaInvalida ->
            Triple("PLACA INVÁLIDA", "Use o formato ABC1234 ou ABC1D23", false)
    }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (autorizado) SucessoFundo else ErroFundo,
            contentColor = if (autorizado) SucessoTexto else ErroTexto
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            IconeResultado(autorizado = autorizado, cor = if (autorizado) SucessoTexto else ErroTexto)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(detalhe, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun FormularioLiberacao(
    placa: String,
    erro: String?,
    aoSalvar: (String, String, TipoVeiculo, String, String, String) -> Unit,
    aoCancelar: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var matricula by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf(TipoVeiculo.CARRO) }
    var modelo by remember { mutableStateOf("") }
    var cor by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text("Liberar servidor: $placa") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Cadastro temporário do servidor e autorização do veículo só para hoje.")
                CampoTexto(nome, { nome = it }, "Nome do servidor")
                CampoTexto(matricula, { matricula = it }, "Matrícula")
                SeletorTipo(tipo) { tipo = it }
                CampoTexto(modelo, { modelo = it }, "Modelo")
                CampoTexto(cor, { cor = it }, "Cor")
                CampoTexto(motivo, { motivo = it }, "Motivo")
                AvisoTexto(erro?.let { Aviso(it, erro = true) })
            }
        },
        confirmButton = {
            TextButton(onClick = { aoSalvar(nome, matricula, tipo, modelo, cor, motivo) }) {
                Text("Liberar entrada")
            }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}
