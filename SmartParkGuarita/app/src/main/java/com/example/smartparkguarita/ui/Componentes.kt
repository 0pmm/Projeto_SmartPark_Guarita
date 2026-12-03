package com.example.smartparkguarita.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartparkguarita.data.entity.Servidor
import com.example.smartparkguarita.domain.SituacaoTroca
import com.example.smartparkguarita.domain.TipoVeiculo
import com.example.smartparkguarita.ui.theme.Cinza200
import com.example.smartparkguarita.ui.theme.Cinza600
import com.example.smartparkguarita.ui.theme.ErroFundo
import com.example.smartparkguarita.ui.theme.ErroTexto
import com.example.smartparkguarita.ui.theme.SucessoFundo
import com.example.smartparkguarita.ui.theme.SucessoTexto
import com.example.smartparkguarita.viewmodel.Aviso

@Composable
fun AvisoTexto(aviso: Aviso?, modifier: Modifier = Modifier) {
    if (aviso == null) return
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (aviso.erro) ErroFundo else SucessoFundo,
            contentColor = if (aviso.erro) ErroTexto else SucessoTexto
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(aviso.texto, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Medium)
    }
}

/** Círculo colorido com a inicial, usado como "foto" nos cartões. */
@Composable
fun Avatar(inicial: String, modifier: Modifier = Modifier, tamanho: Dp = 48.dp) {
    Box(
        modifier = modifier.size(tamanho).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = inicial.take(1).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

/** Cartão grande e clicável dos menus, pensado para o toque no tablet. */
@Composable
fun Tile(titulo: String, descricao: String, aoClicar: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = aoClicar),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Avatar(titulo, tamanho = 64.dp)
            Text(titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                descricao,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Cartão das listas: avatar, título, linhas de detalhe, um destaque à direita e os botões de ação. */
@Composable
fun CartaoItem(
    avatar: String,
    titulo: String,
    linhas: List<String>,
    modifier: Modifier = Modifier,
    destaque: (@Composable () -> Unit)? = null,
    acoes: (@Composable RowScope.() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Avatar(avatar)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    linhas.forEach {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (destaque != null) destaque()
            }
            if (acoes != null) Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, content = acoes)
        }
    }
}

/** Círculo com um visto (autorizado) ou um xis (não autorizado), desenhado sem depender de fontes de símbolos. */
@Composable
fun IconeResultado(autorizado: Boolean, cor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(64.dp)) {
        drawCircle(color = cor)
        val traco = 7.dp.toPx()
        val l = size.width
        if (autorizado) {
            drawLine(Color.White, Offset(l * 0.28f, l * 0.52f), Offset(l * 0.44f, l * 0.68f), traco, StrokeCap.Round)
            drawLine(Color.White, Offset(l * 0.44f, l * 0.68f), Offset(l * 0.74f, l * 0.34f), traco, StrokeCap.Round)
        } else {
            drawLine(Color.White, Offset(l * 0.32f, l * 0.32f), Offset(l * 0.68f, l * 0.68f), traco, StrokeCap.Round)
            drawLine(Color.White, Offset(l * 0.68f, l * 0.32f), Offset(l * 0.32f, l * 0.68f), traco, StrokeCap.Round)
        }
    }
}
/** Botão flutuante das listas, para criar um item novo. */
@Composable
fun BotaoNovo(texto: String, aoClicar: () -> Unit) {
    ExtendedFloatingActionButton(
        onClick = aoClicar,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Text("+", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(10.dp))
        Text(texto, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}
@Composable
fun EtiquetaSituacao(situacao: SituacaoTroca) {
    val (fundo, texto) = when (situacao) {
        SituacaoTroca.ATIVA -> SucessoFundo to SucessoTexto
        SituacaoTroca.EXPIRADA -> Cinza200 to Cinza600
    }
    Surface(color = fundo, contentColor = texto, shape = RoundedCornerShape(50)) {
        Text(
            situacao.rotulo,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun EstadoVazio(texto: String) {
    Text(texto, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun CampoTexto(
    valor: String,
    aoMudar: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    letrasMaiusculas: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        label = { Text(rotulo) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = if (letrasMaiusculas) KeyboardCapitalization.Characters else KeyboardCapitalization.Sentences
        ),
        modifier = modifier
    )
}

@Composable
fun CampoSenha(
    valor: String,
    aoMudar: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    aoConfirmar: (() -> Unit)? = null,
    visivel: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        label = { Text(rotulo) },
        singleLine = true,
        visualTransformation = if (visivel) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = if (aoConfirmar != null) ImeAction.Done else ImeAction.Default
        ),
        keyboardActions = KeyboardActions(onDone = { aoConfirmar?.invoke() }),
        modifier = modifier
    )
}

@Composable
fun ConfirmarDialogo(
    titulo: String,
    texto: String,
    aoConfirmar: () -> Unit,
    aoCancelar: () -> Unit,
    rotuloConfirmar: String = "Excluir"
) {
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { TextButton(onClick = aoConfirmar) { Text(rotuloConfirmar) } },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}

/** Botão que mostra o servidor escolhido e abre uma lista para trocar. */
@Composable
fun SeletorServidor(
    servidores: List<Servidor>,
    selecionado: Servidor?,
    aoSelecionar: (Servidor) -> Unit
) {
    var aberto by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { aberto = true }, modifier = Modifier.fillMaxWidth()) {
        Text(selecionado?.let { "Servidor: ${it.nome}" } ?: "Escolher servidor")
    }
    if (aberto) {
        AlertDialog(
            onDismissRequest = { aberto = false },
            title = { Text("Escolha o servidor") },
            text = {
                if (servidores.isEmpty()) {
                    Text("Cadastre um servidor primeiro.")
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        items(servidores, key = { it.id }) { servidor ->
                            TextButton(
                                onClick = { aoSelecionar(servidor); aberto = false },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(servidor.nome)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { aberto = false }) { Text("Fechar") } }
        )
    }
}

@Composable
fun SeletorTipo(selecionado: TipoVeiculo, aoSelecionar: (TipoVeiculo) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TipoVeiculo.entries.forEach { tipo ->
            FilterChip(
                selected = tipo == selecionado,
                onClick = { aoSelecionar(tipo) },
                label = { Text(tipo.rotulo) }
            )
        }
    }
}
