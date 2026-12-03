package com.example.smartparkguarita.aceitacao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.smartparkguarita.data.AppDatabase
import com.example.smartparkguarita.data.SmartParkRepository
import com.example.smartparkguarita.data.entity.Ocorrencia
import com.example.smartparkguarita.data.entity.RegistroAcesso
import com.example.smartparkguarita.data.entity.Servidor
import com.example.smartparkguarita.data.entity.Veiculo
import com.example.smartparkguarita.domain.Perfil
import com.example.smartparkguarita.domain.ResultadoConsulta
import com.example.smartparkguarita.domain.ResultadoOperacao
import com.example.smartparkguarita.domain.SituacaoTroca
import com.example.smartparkguarita.domain.TipoVeiculo
import com.example.smartparkguarita.domain.Turno
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Testes de aceitação das histórias de usuário (Documentos/Historias_de_Usuario.md).
 * Cada teste leva o número da história e do caso de teste da tabela, por exemplo us01_n03.
 * Rodam no computador, com o banco Room em memória e os dados fictícios de exemplo.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AceitacaoTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: SmartParkRepository

    private val zona = ZoneId.systemDefault()
    private val dia = LocalDate.of(2026, 12, 3)
    private val agora = instante(dia, 10)
    private val umDia = 24L * 60 * 60 * 1000

    private fun instante(data: LocalDate, hora: Int): Long =
        data.atTime(hora, 0).atZone(zona).toInstant().toEpochMilli()

    @Before
    fun preparar() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = SmartParkRepository(db)
        repo.popularDadosDeExemplo()
    }

    @After
    fun encerrar() {
        db.close()
    }

    private suspend fun professor(): Servidor = repo.servidores().first().first { it.matricula == "2020001" }

    private suspend fun usuarioPorLogin(login: String) = repo.usuarios().first().first { it.login == login }

    private suspend fun registrarTroca(placa: String = "BRA2E19") = repo.registrarTrocaDoDia(
        professor().id, placa, TipoVeiculo.CARRO, "Onix", "Prata", "Carro da esposa", agora
    )

    private fun sucesso(r: ResultadoOperacao) = assertTrue("esperava sucesso, veio $r", r is ResultadoOperacao.Sucesso)

    private fun erro(r: ResultadoOperacao) = assertTrue("esperava erro, veio $r", r is ResultadoOperacao.Erro)

    // ---------------------------------------------------------------- US01

    @Test
    fun us01_n01_veiculoCadastradoEAutorizadoComONomeDoServidor() = runBlocking {
        val r = repo.consultarPlaca("ABC1D23", agora)
        assertTrue(r is ResultadoConsulta.Autorizado)
        assertEquals("Prof. Exemplo Silva", (r as ResultadoConsulta.Autorizado).servidor)
    }

    @Test
    fun us01_n02_motoCadastradaEAutorizada() = runBlocking {
        assertTrue(repo.consultarPlaca("MTO1A23", agora) is ResultadoConsulta.Autorizado)
    }

    @Test
    fun us01_n03_placaDesconhecidaNaoEAutorizada() = runBlocking {
        assertTrue(repo.consultarPlaca("AAA0000", agora) is ResultadoConsulta.NaoAutorizado)
    }

    @Test
    fun us01_n04_trocaDoDiaEAutorizada() = runBlocking {
        sucesso(registrarTroca())
        val r = repo.consultarPlaca("BRA2E19", agora)
        assertTrue(r is ResultadoConsulta.AutorizadoTroca)
        assertTrue((r as ResultadoConsulta.AutorizadoTroca).validoAte > agora)
    }

    @Test
    fun us01_n05_trocaSomaSeAoVeiculoCadastrado() = runBlocking {
        registrarTroca()
        assertTrue(repo.consultarPlaca("BRA2E19", agora) is ResultadoConsulta.AutorizadoTroca)
        assertTrue(repo.consultarPlaca("ABC1D23", agora) is ResultadoConsulta.Autorizado)
    }

    @Test
    fun us01_n06_trocaVencidaNaoEAutorizada() = runBlocking {
        registrarTroca()
        assertTrue(repo.consultarPlaca("BRA2E19", agora + umDia) is ResultadoConsulta.NaoAutorizado)
    }

    @Test
    fun us01_n07_placaInvalida() = runBlocking {
        assertEquals(ResultadoConsulta.PlacaInvalida, repo.consultarPlaca("12", agora))
    }

    // ---------------------------------------------------------------- US02

    @Test
    fun us02_n01_entradaDeVeiculoAutorizadoGuardaOPorteiro() = runBlocking {
        sucesso(repo.registrarEntrada("ABC1D23", "Porteiro Exemplo", agora))
        val presentes = repo.presentes().first()
        assertEquals(1, presentes.size)
        assertEquals("Porteiro Exemplo", presentes.first().porteiro)
        assertEquals(agora, presentes.first().entrada)
    }

    @Test
    fun us02_n02_entradaDeVeiculoNaoAutorizadoNaoERegistrada() = runBlocking {
        erro(repo.registrarEntrada("AAA0000", "Porteiro Exemplo", agora))
        assertTrue(repo.presentes().first().isEmpty())
    }

    @Test
    fun us02_n03_entradaDuplicadaEBarrada() = runBlocking {
        repo.registrarEntrada("ABC1D23", "Porteiro Exemplo", agora)
        erro(repo.registrarEntrada("ABC1D23", "Porteiro Exemplo", agora + 1000))
        assertEquals(1, repo.presentes().first().size)
    }

    // ---------------------------------------------------------------- US03

    @Test
    fun us03_n01_saidaDeVeiculoPresente() = runBlocking {
        repo.registrarEntrada("ABC1D23", "Porteiro Exemplo", agora)
        sucesso(repo.registrarSaida("ABC1D23", "Porteiro Exemplo", agora + 3_600_000))
        assertTrue(repo.presentes().first().isEmpty())
    }

    @Test
    fun us03_n02_saidaSemEntradaEBarrada() = runBlocking {
        erro(repo.registrarSaida("ABC1D23", "Porteiro Exemplo", agora))
    }

    @Test
    fun us03_n03_saidaGuardaOPorteiroQueRegistrou() = runBlocking {
        repo.registrarEntrada("ABC1D23", "Porteiro da Manhã", agora)
        sucesso(repo.registrarSaida("ABC1D23", "Porteiro da Tarde", agora + 3_600_000))
        val registro = db.registroAcessoDao().todos().first().single()
        assertEquals("Porteiro da Manhã", registro.porteiro)
        assertEquals("Porteiro da Tarde", registro.porteiroSaida)
    }

    // ---------------------------------------------------------------- US04

    @Test
    fun us04_n01_listaSoTemQuemAindaNaoSaiu() = runBlocking {
        repo.registrarEntrada("ABC1D23", "P", agora)
        repo.registrarEntrada("XYZ9K88", "P", agora + 1000)
        repo.registrarSaida("ABC1D23", "P", agora + 2000)
        val placas = repo.presentes().first().map { it.placa }
        assertEquals(listOf("XYZ9K88"), placas)
    }

    @Test
    fun us04_n02_listaVazia() = runBlocking {
        assertTrue(repo.presentes().first().isEmpty())
    }

    // ---------------------------------------------------------------- US05

    @Test
    fun us05_n01_cadastrarServidor() = runBlocking {
        sucesso(repo.salvarServidor(Servidor(nome = "Maria Teste", matricula = "3030")))
        assertTrue(repo.servidores().first().any { it.matricula == "3030" })
    }

    @Test
    fun us05_n02_campoObrigatorioVazio() = runBlocking {
        erro(repo.salvarServidor(Servidor(nome = " ", matricula = "3031")))
    }

    @Test
    fun us05_n03_matriculaRepetida() = runBlocking {
        erro(repo.salvarServidor(Servidor(nome = "Outro Nome", matricula = "2020001")))
    }

    @Test
    fun us05_n04_editarServidor() = runBlocking {
        val s = professor()
        sucesso(repo.salvarServidor(s.copy(nome = "Prof. Novo Nome")))
        assertEquals("Prof. Novo Nome", professor().nome)
    }

    @Test
    fun us05_n05_excluirServidorExcluiVeiculosETrocas() = runBlocking {
        registrarTroca()
        repo.excluirServidor(professor())
        assertTrue(repo.consultarPlaca("ABC1D23", agora) is ResultadoConsulta.NaoAutorizado)
        assertTrue(repo.consultarPlaca("BRA2E19", agora) is ResultadoConsulta.NaoAutorizado)
    }

    // ---------------------------------------------------------------- US06

    @Test
    fun us06_n01_cadastrarCarro() = runBlocking {
        sucesso(repo.salvarVeiculo(Veiculo(placa = "CAR1A11", tipo = TipoVeiculo.CARRO, modelo = "Uno", cor = "Azul", servidorId = professor().id)))
        assertTrue(repo.consultarPlaca("CAR1A11", agora) is ResultadoConsulta.Autorizado)
    }

    @Test
    fun us06_n02_cadastrarMoto() = runBlocking {
        sucesso(repo.salvarVeiculo(Veiculo(placa = "MOT2B22", tipo = TipoVeiculo.MOTO, modelo = "Biz", cor = "Preta", servidorId = professor().id)))
        val moto = repo.veiculos().first().first { it.placa == "MOT2B22" }
        assertEquals(TipoVeiculo.MOTO, moto.tipo)
    }

    @Test
    fun us06_n03_placaInvalida() = runBlocking {
        erro(repo.salvarVeiculo(Veiculo(placa = "AB-1", modelo = "X", cor = "Y", servidorId = professor().id)))
    }

    @Test
    fun us06_n04_placaRepetida() = runBlocking {
        erro(repo.salvarVeiculo(Veiculo(placa = "ABC1D23", modelo = "X", cor = "Y", servidorId = professor().id)))
    }

    // ---------------------------------------------------------------- US07

    @Test
    fun us07_n01_cadastrarTrocaValeAteAs2359() = runBlocking {
        sucesso(registrarTroca())
        val troca = repo.trocas().first().single()
        assertEquals(agora, troca.inicio)
        val fim = java.time.Instant.ofEpochMilli(troca.fim).atZone(zona)
        assertEquals(23, fim.hour)
        assertEquals(59, fim.minute)
        assertEquals(dia, fim.toLocalDate())
    }

    @Test
    fun us07_n02_motivoObrigatorio() = runBlocking {
        erro(repo.registrarTrocaDoDia(professor().id, "BRA2E19", TipoVeiculo.CARRO, "Onix", "Prata", " ", agora))
    }

    @Test
    fun us07_n03_expiraNoDiaSeguinte() = runBlocking {
        registrarTroca()
        val troca = repo.trocas().first().single()
        assertEquals(SituacaoTroca.ATIVA, SituacaoTroca.de(troca.fim, agora))
        assertEquals(SituacaoTroca.EXPIRADA, SituacaoTroca.de(troca.fim, agora + umDia))
    }

    @Test
    fun us07_n04_excluirTrocaRemoveAAutorizacao() = runBlocking {
        registrarTroca()
        repo.excluirTroca(repo.trocas().first().single())
        assertTrue(repo.consultarPlaca("BRA2E19", agora) is ResultadoConsulta.NaoAutorizado)
    }

    // ---------------------------------------------------------------- US09

    @Test
    fun us09_n01_registroCompletoFicaAtivo() = runBlocking {
        sucesso(registrarTroca())
        val minhas = repo.trocasDoServidor(professor().id).first()
        assertEquals(1, minhas.size)
        assertEquals("Carro da esposa", minhas.first().motivo)
    }

    @Test
    fun us09_n02_campoObrigatorioVazio() = runBlocking {
        erro(repo.registrarTrocaDoDia(professor().id, "BRA2E19", TipoVeiculo.CARRO, " ", "Prata", "Motivo", agora))
    }

    @Test
    fun us09_n03_valeDiretoSemAprovacao() = runBlocking {
        registrarTroca()
        assertTrue(repo.consultarPlaca("BRA2E19", agora) is ResultadoConsulta.AutorizadoTroca)
    }

    // ---------------------------------------------------------------- US10

    @Test
    fun us10_n01_registrosMostramSeAindaValem() = runBlocking {
        registrarTroca()
        val troca = repo.trocasDoServidor(professor().id).first().single()
        assertEquals(SituacaoTroca.ATIVA, SituacaoTroca.de(troca.fim, agora))
        assertEquals(SituacaoTroca.EXPIRADA, SituacaoTroca.de(troca.fim, agora + umDia))
    }

    @Test
    fun us10_n02_servidorSemRegistros() = runBlocking {
        assertTrue(repo.trocasDoServidor(professor().id).first().isEmpty())
    }

    // ---------------------------------------------------------------- US11

    @Test
    fun us11_n01_contagemAtual() = runBlocking {
        repo.registrarEntrada("ABC1D23", "P", agora)
        repo.registrarEntrada("XYZ9K88", "P", agora + 1000)
        repo.registrarEntrada("MTO1A23", "P", agora + 2000)
        repo.registrarSaida("XYZ9K88", "P", agora + 3000)
        assertEquals(2, repo.ocupacaoAtual().first())
    }

    @Test
    fun us11_n02_semRegistros() = runBlocking {
        assertEquals(0, repo.ocupacaoAtual().first())
    }

    // ---------------------------------------------------------------- US12

    @Test
    fun us12_n01_agrupaPorTurno() = runBlocking {
        repo.registrarEntrada("ABC1D23", "P", instante(dia, 8))
        repo.registrarEntrada("XYZ9K88", "P", instante(dia, 14))
        repo.registrarEntrada("MTO1A23", "P", instante(dia, 20))
        val movimento = repo.movimentoPorTurno().first().associateBy { it.turno }
        assertEquals(1, movimento.getValue(Turno.MANHA).entradas)
        assertEquals(1, movimento.getValue(Turno.TARDE).entradas)
        assertEquals(1, movimento.getValue(Turno.NOITE).entradas)
    }

    @Test
    fun us12_n02_turnoSemMovimentoFicaComZero() = runBlocking {
        repo.registrarEntrada("ABC1D23", "P", instante(dia, 8))
        val movimento = repo.movimentoPorTurno().first().associateBy { it.turno }
        assertEquals(0, movimento.getValue(Turno.NOITE).entradas)
        assertEquals(0, movimento.getValue(Turno.NOITE).saidas)
    }

    // ---------------------------------------------------------------- US13

    @Test
    fun us13_n01_loginCorretoDoPorteiro() = runBlocking {
        val usuario = repo.entrar("porteiro", "1234")
        assertNotNull(usuario)
        assertEquals("Porteiro Exemplo", usuario?.nome)
        assertEquals(Perfil.PORTEIRO, usuario?.perfil)
    }

    @Test
    fun us13_n02_senhaErrada() = runBlocking {
        assertNull(repo.entrar("porteiro", "0000"))
    }

    @Test
    fun us13_n03_loginIgnoraMaiusculas() = runBlocking {
        assertNotNull(repo.entrar("  PORTEIRO ", "1234"))
    }

    @Test
    fun us13_n04_registroLevaONomeDoPorteiroLogado() = runBlocking {
        val porteiro = repo.entrar("porteiro", "1234")!!
        repo.registrarEntrada("ABC1D23", porteiro.nome, agora)
        assertEquals("Porteiro Exemplo", repo.presentes().first().single().porteiro)
    }

    @Test
    fun us13_n05_administradorEntraComPerfilAdministrador() = runBlocking {
        assertEquals(Perfil.ADMINISTRADOR, repo.entrar("admin", "admin")?.perfil)
    }

    @Test
    fun us13_n06_servidorEntraVinculadoAoSeuCadastro() = runBlocking {
        val usuario = repo.entrar("professor", "1234")
        assertEquals(Perfil.SERVIDOR, usuario?.perfil)
        assertEquals(professor().id, usuario?.servidorId)
    }

    // ---------------------------------------------------------------- US14

    @Test
    fun us14_n01_cadastrarPorteiroQueJaConsegueEntrar() = runBlocking {
        sucesso(repo.salvarUsuario(0, "Joao Vigia", "joao", "abcd", Perfil.PORTEIRO, null))
        assertEquals(Perfil.PORTEIRO, repo.entrar("joao", "abcd")?.perfil)
    }

    @Test
    fun us14_n02_loginRepetido() = runBlocking {
        erro(repo.salvarUsuario(0, "Outro", "porteiro", "abcd", Perfil.PORTEIRO, null))
    }

    @Test
    fun us14_n03_senhaCurta() = runBlocking {
        erro(repo.salvarUsuario(0, "Joao Vigia", "joao", "12", Perfil.PORTEIRO, null))
    }

    @Test
    fun us14_n04_editarSemTrocarASenhaMantemASenhaAntiga() = runBlocking {
        val atual = usuarioPorLogin("porteiro")
        sucesso(repo.salvarUsuario(atual.id, "Nome Novo", "porteiro", "", Perfil.PORTEIRO, null))
        assertEquals("Nome Novo", repo.entrar("porteiro", "1234")?.nome)
    }

    @Test
    fun us14_n05_excluirUsuarioImpedeOLogin() = runBlocking {
        sucesso(repo.excluirUsuario(usuarioPorLogin("porteiro")))
        assertNull(repo.entrar("porteiro", "1234"))
    }

    @Test
    fun us14_n06_senhaNaoFicaGuardadaEmTexto() = runBlocking {
        val usuario = usuarioPorLogin("porteiro")
        assertNotEquals("1234", usuario.senhaHash)
        assertFalse(usuario.senhaHash.contains("1234"))
    }

    @Test
    fun us14_n07_contaDeServidorPrecisaDeUmServidor() = runBlocking {
        erro(repo.salvarUsuario(0, "Sem Vinculo", "semvinculo", "abcd", Perfil.SERVIDOR, null))
    }

    @Test
    fun us14_n08_naoExcluiOUnicoAdministrador() = runBlocking {
        erro(repo.excluirUsuario(usuarioPorLogin("admin")))
        assertNotNull(repo.entrar("admin", "admin"))
    }

    @Test
    fun us14_n09_excluirServidorExcluiASuaConta() = runBlocking {
        repo.excluirServidor(professor())
        assertNull(repo.entrar("professor", "1234"))
    }
    // ---------------------------------------------------------------- US15

    @Test
    fun us15_n01_liberarServidorNovoRegistraEntradaECadastroTemporario() = runBlocking {
        sucesso(
            repo.liberarServidor("NEW1A11", "Carlos Visitante", "9090", TipoVeiculo.CARRO, "Palio", "Cinza", "Reunião", "P", agora)
        )
        assertEquals(listOf("NEW1A11"), repo.presentes().first().map { it.placa })
        assertTrue(repo.servidores().first().first { it.matricula == "9090" }.temporario)
    }

    @Test
    fun us15_n02_matriculaExistenteReaproveitaOServidor() = runBlocking {
        val antes = repo.servidores().first().size
        sucesso(repo.liberarServidor("NEW1A11", "Prof. Exemplo Silva", "2020001", TipoVeiculo.CARRO, "Palio", "Cinza", "Reunião", "P", agora))
        assertEquals(antes, repo.servidores().first().size)
    }

    @Test
    fun us15_n03_campoObrigatorioVazioNaoRegistraNada() = runBlocking {
        erro(repo.liberarServidor("NEW1A11", "Carlos", " ", TipoVeiculo.CARRO, "Palio", "Cinza", "Reunião", "P", agora))
        assertTrue(repo.presentes().first().isEmpty())
        assertTrue(repo.trocas().first().isEmpty())
    }

    @Test
    fun us15_n04_autorizacaoValeSoHoje() = runBlocking {
        repo.liberarServidor("NEW1A11", "Carlos Visitante", "9090", TipoVeiculo.CARRO, "Palio", "Cinza", "Reunião", "P", agora)
        assertTrue(repo.consultarPlaca("NEW1A11", agora + umDia) is ResultadoConsulta.NaoAutorizado)
    }

    @Test
    fun us15_n05_administradorEfetivaOCadastroTemporario() = runBlocking {
        repo.liberarServidor("NEW1A11", "Carlos Visitante", "9090", TipoVeiculo.CARRO, "Palio", "Cinza", "Reunião", "P", agora)
        val temporario = repo.servidores().first().first { it.matricula == "9090" }
        sucesso(repo.efetivarServidor(temporario))
        assertFalse(repo.servidores().first().first { it.matricula == "9090" }.temporario)
        erro(repo.efetivarServidor(professor()))
    }

    // ---------------------------------------------------------------- US16

    @Test
    fun us16_n01_acionarOSuperiorRegistraAOcorrencia() = runBlocking {
        sucesso(repo.acionarSuperior("AAA0000", "Porteiro Exemplo", agora))
        val ocorrencia = repo.ocorrencias().first().single()
        assertEquals("AAA0000", ocorrencia.placa)
        assertEquals("Porteiro Exemplo", ocorrencia.porteiro)
    }

    @Test
    fun us16_n02_oVeiculoNaoEntra() = runBlocking {
        repo.acionarSuperior("AAA0000", "Porteiro Exemplo", agora)
        assertTrue(repo.presentes().first().isEmpty())
    }

    // ---------------------------------------------------------------- US17

    @Test
    fun us17_n01_ocorrenciaAparecePlacaHoraEPorteiro() = runBlocking {
        repo.acionarSuperior("AAA0000", "Porteiro Exemplo", agora)
        val ocorrencia = repo.ocorrencias().first().single()
        assertEquals(agora, ocorrencia.instante)
    }

    @Test
    fun us17_n02_semOcorrencias() = runBlocking {
        assertTrue(repo.ocorrencias().first().isEmpty())
    }

    // ---------------------------------------------------------------- US18

    @Test
    fun us18_n02_apagaRegistrosEOcorrenciasComMaisDeDoisAnos() = runBlocking {
        val tresAnosAtras = agora - 3 * 365 * umDia
        db.registroAcessoDao().inserir(RegistroAcesso(placa = "OLD1A11", entrada = tresAnosAtras, saida = tresAnosAtras + 1000, porteiro = "P"))
        db.registroAcessoDao().inserir(RegistroAcesso(placa = "NEW1A11", entrada = agora, porteiro = "P"))
        db.ocorrenciaDao().inserir(Ocorrencia(placa = "OLD1A11", instante = tresAnosAtras, porteiro = "P", descricao = "antiga"))
        db.ocorrenciaDao().inserir(Ocorrencia(placa = "NEW1A11", instante = agora, porteiro = "P", descricao = "recente"))

        repo.apagarHistoricoAntigo(agora)

        assertEquals(listOf("NEW1A11"), db.registroAcessoDao().todos().first().map { it.placa })
        assertEquals(listOf("NEW1A11"), repo.ocorrencias().first().map { it.placa })
    }

    @Test
    fun us18_n03_apagaTrocasTemporariasComMaisDeDoisAnos() = runBlocking {
        val tresAnosAtras = agora - 3 * 365 * umDia
        repo.registrarTrocaDoDia(professor().id, "OLD1A11", TipoVeiculo.CARRO, "Uno", "Branco", "Antiga", tresAnosAtras)
        registrarTroca("NEW1A11")

        repo.apagarHistoricoAntigo(agora)

        assertEquals(listOf("NEW1A11"), repo.trocas().first().map { it.placa })
    }
}
