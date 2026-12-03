package com.example.smartparkguarita.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartparkguarita.domain.MovimentoTurno
import com.example.smartparkguarita.viewmodel.AppViewModelProvider
import com.example.smartparkguarita.viewmodel.PainelViewModel

/** US11 e US12: ocupação atual e entradas e saídas por turno. */
@Composable
fun PainelScreen(
    aoVoltar: () -> Unit,
    viewModel: PainelViewModel = viewModel<PainelViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val ocupacao by viewModel.ocupacaoAtual.collectAsState()
    val movimento by viewModel.movimentoPorTurno.collectAsState()

    TelaBase(titulo = "Painel", aoVoltar = aoVoltar) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 800.dp) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(modifier = Modifier.weight(1f)) { CartaoOcupacao(ocupacao) }
                    Column(modifier = Modifier.weight(1.5f)) { CartaoTurnos(movimento) }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    CartaoOcupacao(ocupacao)
                    CartaoTurnos(movimento)
                }
            }
        }
    }
}

@Composable
private fun CartaoOcupacao(ocupacao: Int) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(32.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Ocupação atual",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                "$ocupacao",
                fontSize = 120.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                if (ocupacao == 1) "veículo no estacionamento" else "veículos no estacionamento",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun CartaoTurnos(movimento: List<MovimentoTurno>) {
    val maximo = (movimento.maxOfOrNull { maxOf(it.entradas, it.saidas) } ?: 0).coerceAtLeast(1)
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(
                "Entradas e saídas por turno",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            movimento.forEach { item ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.turno.rotulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Barra("Entradas", item.entradas, maximo, MaterialTheme.colorScheme.primary)
                    Barra("Saídas", item.saidas, maximo, Color(0xFF64748B))
                }
            }
        }
    }
}

@Composable
private fun Barra(rotulo: String, valor: Int, maximo: Int, cor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(rotulo, modifier = Modifier.width(88.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(20.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(valor.toFloat() / maximo)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(cor)
            )
        }
        Text("$valor", modifier = Modifier.width(32.dp), fontWeight = FontWeight.Bold)
    }
}
