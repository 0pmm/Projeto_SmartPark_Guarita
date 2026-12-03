package com.example.smartparkguarita.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartparkguarita.domain.Perfil

object Rotas {
    const val PERFIL = "perfil"
    const val LOGIN_PORTEIRO = "porteiro/entrar"
    const val PORTEIRO = "porteiro"
    const val PRESENTES = "presentes"
    const val ADMINISTRADOR = "administrador"
    const val ADMIN_SERVIDORES = "administrador/servidores"
    const val ADMIN_VEICULOS = "administrador/veiculos"
    const val ADMIN_TROCAS = "administrador/trocas"
    const val ADMIN_PORTEIROS = "administrador/porteiros"
    const val ADMIN_OCORRENCIAS = "administrador/ocorrencias"
    const val SERVIDOR = "servidor"
    const val SERVIDOR_HOME = "servidor/{servidorId}"
    const val PAINEL = "painel"

    fun servidorHome(servidorId: Long) = "servidor/$servidorId"
}

@Composable
fun SmartParkNavHost() {
    val navegacao = rememberNavController()
    val voltar: () -> Unit = { navegacao.popBackStack() }

    NavHost(navController = navegacao, startDestination = Rotas.PERFIL) {
        composable(Rotas.PERFIL) {
            PerfilScreen(
                aoEscolher = { perfil ->
                    navegacao.navigate(
                        when (perfil) {
                            Perfil.PORTEIRO -> Rotas.LOGIN_PORTEIRO
                            Perfil.ADMINISTRADOR -> Rotas.ADMINISTRADOR
                            Perfil.SERVIDOR -> Rotas.SERVIDOR
                        }
                    )
                }
            )
        }

        composable(Rotas.LOGIN_PORTEIRO) {
            LoginScreen(
                aoVoltar = voltar,
                aoEntrar = {
                    navegacao.navigate(Rotas.PORTEIRO) {
                        popUpTo(Rotas.LOGIN_PORTEIRO) { inclusive = true }
                    }
                }
            )
        }
        composable(Rotas.PORTEIRO) {
            PorteiroScreen(aoSair = voltar, aoVerPresentes = { navegacao.navigate(Rotas.PRESENTES) })
        }
        composable(Rotas.PRESENTES) { PresentesScreen(aoVoltar = voltar) }

        composable(Rotas.ADMINISTRADOR) {
            AdminHomeScreen(aoVoltar = voltar, aoNavegar = { rota -> navegacao.navigate(rota) })
        }
        composable(Rotas.ADMIN_SERVIDORES) { ServidoresScreen(aoVoltar = voltar) }
        composable(Rotas.ADMIN_VEICULOS) { VeiculosScreen(aoVoltar = voltar) }
        composable(Rotas.ADMIN_TROCAS) { TrocasScreen(aoVoltar = voltar) }
        composable(Rotas.ADMIN_PORTEIROS) { PorteirosScreen(aoVoltar = voltar) }
        composable(Rotas.ADMIN_OCORRENCIAS) { OcorrenciasScreen(aoVoltar = voltar) }
        composable(Rotas.PAINEL) { PainelScreen(aoVoltar = voltar) }

        composable(Rotas.SERVIDOR) {
            ServidorEscolherScreen(
                aoVoltar = voltar,
                aoEscolher = { id -> navegacao.navigate(Rotas.servidorHome(id)) }
            )
        }
        composable(
            route = Rotas.SERVIDOR_HOME,
            arguments = listOf(navArgument("servidorId") { type = NavType.LongType })
        ) { entrada ->
            ServidorHomeScreen(
                servidorId = entrada.arguments?.getLong("servidorId") ?: 0L,
                aoVoltar = voltar
            )
        }
    }
}
