package com.example.smartparkguarita.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartparkguarita.SmartParkApplication
import com.example.smartparkguarita.domain.Perfil

object Rotas {
    const val LOGIN = "entrar"
    const val PORTEIRO = "porteiro"
    const val PRESENTES = "presentes"
    const val ADMINISTRADOR = "administrador"
    const val ADMIN_SERVIDORES = "administrador/servidores"
    const val ADMIN_VEICULOS = "administrador/veiculos"
    const val ADMIN_TROCAS = "administrador/trocas"
    const val ADMIN_USUARIOS = "administrador/usuarios"
    const val ADMIN_OCORRENCIAS = "administrador/ocorrencias"
    const val SERVIDOR_HOME = "servidor/{servidorId}"
    const val PAINEL = "painel"

    fun servidorHome(servidorId: Long) = "servidor/$servidorId"
}

@Composable
fun SmartParkNavHost() {
    val navegacao = rememberNavController()
    val sessao = (LocalContext.current.applicationContext as SmartParkApplication).sessao
    val voltar: () -> Unit = { navegacao.popBackStack() }
    val sair: () -> Unit = {
        sessao.sair()
        navegacao.navigate(Rotas.LOGIN) { popUpTo(navegacao.graph.id) { inclusive = true } }
    }

    NavHost(navController = navegacao, startDestination = Rotas.LOGIN) {
        composable(Rotas.LOGIN) {
            LoginScreen(
                aoEntrar = { usuario ->
                    val destino = when (usuario.perfil) {
                        Perfil.PORTEIRO -> Rotas.PORTEIRO
                        Perfil.ADMINISTRADOR -> Rotas.ADMINISTRADOR
                        Perfil.SERVIDOR -> Rotas.servidorHome(usuario.servidorId ?: 0L)
                    }
                    navegacao.navigate(destino) { popUpTo(Rotas.LOGIN) { inclusive = true } }
                }
            )
        }

        composable(Rotas.PORTEIRO) {
            PorteiroScreen(aoSair = sair, aoVerPresentes = { navegacao.navigate(Rotas.PRESENTES) })
        }
        composable(Rotas.PRESENTES) { PresentesScreen(aoVoltar = voltar) }

        composable(Rotas.ADMINISTRADOR) {
            AdminHomeScreen(
                nome = sessao.usuario.value?.nome.orEmpty(),
                aoSair = sair,
                aoNavegar = { rota -> navegacao.navigate(rota) }
            )
        }
        composable(Rotas.ADMIN_SERVIDORES) { ServidoresScreen(aoVoltar = voltar) }
        composable(Rotas.ADMIN_VEICULOS) { VeiculosScreen(aoVoltar = voltar) }
        composable(Rotas.ADMIN_TROCAS) { TrocasScreen(aoVoltar = voltar) }
        composable(Rotas.ADMIN_USUARIOS) { UsuariosScreen(aoVoltar = voltar) }
        composable(Rotas.ADMIN_OCORRENCIAS) { OcorrenciasScreen(aoVoltar = voltar) }
        composable(Rotas.PAINEL) { PainelScreen(aoVoltar = voltar) }

        composable(
            route = Rotas.SERVIDOR_HOME,
            arguments = listOf(navArgument("servidorId") { type = NavType.LongType })
        ) { entrada ->
            ServidorHomeScreen(
                servidorId = entrada.arguments?.getLong("servidorId") ?: 0L,
                aoSair = sair
            )
        }
    }
}
