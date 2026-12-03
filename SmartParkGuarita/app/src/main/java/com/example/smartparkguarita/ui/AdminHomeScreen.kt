package com.example.smartparkguarita.ui

import androidx.compose.runtime.Composable

@Composable
fun AdminHomeScreen(aoVoltar: () -> Unit, aoNavegar: (String) -> Unit) {
    TelaBase(titulo = "Administrador", aoVoltar = aoVoltar) {
        CartaoMenu("Servidores", "Cadastrar, editar e excluir servidores", { aoNavegar(Rotas.ADMIN_SERVIDORES) })
        CartaoMenu("Veículos", "Carros e motos de cada servidor", { aoNavegar(Rotas.ADMIN_VEICULOS) })
        CartaoMenu("Trocas temporárias", "Autorizar outro veículo para o dia", { aoNavegar(Rotas.ADMIN_TROCAS) })
        CartaoMenu("Porteiros", "Cadastrar quem pode usar a portaria", { aoNavegar(Rotas.ADMIN_PORTEIROS) })
        CartaoMenu("Ocorrências", "Veículos não autorizados registrados na portaria", { aoNavegar(Rotas.ADMIN_OCORRENCIAS) })
        CartaoMenu("Painel", "Ocupação e movimento por turno", { aoNavegar(Rotas.PAINEL) })
    }
}
