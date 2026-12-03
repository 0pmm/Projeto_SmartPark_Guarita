package com.example.smartparkguarita.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class Atalho(val titulo: String, val descricao: String, val rota: String)

private val atalhos = listOf(
    Atalho("Servidores", "Cadastrar, editar e excluir servidores", Rotas.ADMIN_SERVIDORES),
    Atalho("Veículos", "Carros e motos de cada servidor", Rotas.ADMIN_VEICULOS),
    Atalho("Trocas temporárias", "Autorizar outro veículo para o dia", Rotas.ADMIN_TROCAS),
    Atalho("Usuários", "Quem entra no aplicativo e com qual perfil", Rotas.ADMIN_USUARIOS),
    Atalho("Ocorrências", "Veículos não autorizados registrados na portaria", Rotas.ADMIN_OCORRENCIAS),
    Atalho("Painel", "Ocupação e movimento por turno", Rotas.PAINEL)
)

@Composable
fun AdminHomeScreen(nome: String, aoSair: () -> Unit, aoNavegar: (String) -> Unit) {
    TelaBase(titulo = "Administrador", aoVoltar = aoSair, rotuloVoltar = "Sair") {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Olá, $nome",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "O que você quer fazer agora?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val colunas = when {
                maxWidth >= 840.dp -> 3
                maxWidth >= 520.dp -> 2
                else -> 1
            }
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                atalhos.chunked(colunas).forEach { linha ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        linha.forEach { atalho ->
                            Tile(
                                titulo = atalho.titulo,
                                descricao = atalho.descricao,
                                aoClicar = { aoNavegar(atalho.rota) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(colunas - linha.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
