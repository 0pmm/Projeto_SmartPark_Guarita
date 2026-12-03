package com.example.smartparkguarita.data

import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import com.example.smartparkguarita.data.entity.Ocorrencia
import com.example.smartparkguarita.data.entity.RegistroAcesso
import com.example.smartparkguarita.data.entity.Servidor
import com.example.smartparkguarita.data.entity.TrocaTemporaria
import com.example.smartparkguarita.data.entity.Usuario
import com.example.smartparkguarita.data.entity.Veiculo
import com.example.smartparkguarita.domain.MovimentoTurno
import com.example.smartparkguarita.domain.Perfil
import com.example.smartparkguarita.domain.Placa
import com.example.smartparkguarita.domain.ResultadoConsulta
import com.example.smartparkguarita.domain.ResultadoOperacao
import com.example.smartparkguarita.domain.Senha
import com.example.smartparkguarita.domain.TipoVeiculo
import com.example.smartparkguarita.domain.Turno
import com.example.smartparkguarita.domain.Validade
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SmartParkRepository(private val db: AppDatabase) {
    private val servidorDao = db.servidorDao()
    private val veiculoDao = db.veiculoDao()
    private val trocaDao = db.trocaTemporariaDao()
    private val registroDao = db.registroAcessoDao()
    private val usuarioDao = db.usuarioDao()
    private val ocorrenciaDao = db.ocorrenciaDao()

    fun servidores(): Flow<List<Servidor>> = servidorDao.todos()

    fun veiculos(): Flow<List<Veiculo>> = veiculoDao.todos()

    fun trocas(): Flow<List<TrocaTemporaria>> = trocaDao.todas()

    fun trocasDoServidor(servidorId: Long): Flow<List<TrocaTemporaria>> = trocaDao.porServidor(servidorId)

    fun usuarios(): Flow<List<Usuario>> = usuarioDao.todos()

    fun ocorrencias(): Flow<List<Ocorrencia>> = ocorrenciaDao.todas()

    fun presentes(): Flow<List<RegistroAcesso>> = registroDao.presentes()

    fun ocupacaoAtual(): Flow<Int> = registroDao.presentes().map { it.size }

    fun movimentoPorTurno(): Flow<List<MovimentoTurno>> = registroDao.todos().map { registros ->
        Turno.entries.map { turno ->
            MovimentoTurno(
                turno = turno,
                entradas = registros.count { Turno.deInstante(it.entrada) == turno },
                saidas = registros.count { it.saida != null && Turno.deInstante(it.saida) == turno }
            )
        }
    }

    /** Devolve o usuário se o login e a senha conferem, ou nulo se não. O perfil dele decide o que o app abre. */
    suspend fun entrar(login: String, senha: String): Usuario? {
        val usuario = usuarioDao.buscarPorLogin(login.trim().lowercase()) ?: return null
        return usuario.takeIf { Senha.confere(senha, it.sal, it.senhaHash) }
    }

    /**
     * Regra de autorização: vale a troca temporária do dia; senão, vale o veículo cadastrado;
     * senão, a placa não é autorizada. A troca soma-se ao veículo cadastrado, não o substitui.
     */
    suspend fun consultarPlaca(textoPlaca: String, agora: Long = System.currentTimeMillis()): ResultadoConsulta {
        if (!Placa.valida(textoPlaca)) return ResultadoConsulta.PlacaInvalida
        val placa = Placa.normalizar(textoPlaca)

        val troca = trocaDao.validaPara(placa, agora)
        if (troca != null) {
            val nome = servidorDao.buscar(troca.servidorId)?.nome ?: "Servidor"
            return ResultadoConsulta.AutorizadoTroca(placa, nome, troca.fim)
        }

        val veiculo = veiculoDao.buscarPorPlaca(placa)
        if (veiculo != null) {
            val nome = servidorDao.buscar(veiculo.servidorId)?.nome ?: "Servidor"
            return ResultadoConsulta.Autorizado(placa, nome, veiculo.modelo)
        }

        return ResultadoConsulta.NaoAutorizado(placa)
    }

    suspend fun registrarEntrada(
        textoPlaca: String,
        porteiro: String,
        agora: Long = System.currentTimeMillis()
    ): ResultadoOperacao {
        val placa = when (val consulta = consultarPlaca(textoPlaca, agora)) {
            is ResultadoConsulta.Autorizado -> consulta.placa
            is ResultadoConsulta.AutorizadoTroca -> consulta.placa
            is ResultadoConsulta.NaoAutorizado -> return ResultadoOperacao.Erro("Veículo não autorizado: entrada não registrada")
            ResultadoConsulta.PlacaInvalida -> return ResultadoOperacao.Erro("Placa inválida")
        }
        if (registroDao.buscarAberto(placa) != null) {
            return ResultadoOperacao.Erro("O veículo $placa já está dentro do câmpus")
        }
        registroDao.inserir(RegistroAcesso(placa = placa, entrada = agora, porteiro = porteiro))
        return ResultadoOperacao.Sucesso("Entrada registrada: $placa")
    }

    suspend fun registrarSaida(
        textoPlaca: String,
        porteiro: String,
        agora: Long = System.currentTimeMillis()
    ): ResultadoOperacao {
        if (!Placa.valida(textoPlaca)) return ResultadoOperacao.Erro("Placa inválida")
        val placa = Placa.normalizar(textoPlaca)
        val aberto = registroDao.buscarAberto(placa)
            ?: return ResultadoOperacao.Erro("Não há entrada registrada para $placa")
        registroDao.atualizar(aberto.copy(saida = agora, porteiroSaida = porteiro))
        return ResultadoOperacao.Sucesso("Saída registrada: $placa")
    }

    /**
     * Placa não autorizada de um servidor: o porteiro faz um cadastro temporário dele (se a matrícula
     * ainda não existe), registra a autorização do dia para o veículo e já registra a entrada.
     */
    suspend fun liberarServidor(
        textoPlaca: String, nome: String, matricula: String, tipo: TipoVeiculo,
        modelo: String, cor: String, motivo: String, porteiro: String,
        agora: Long = System.currentTimeMillis()
    ): ResultadoOperacao {
        if (nome.isBlank()) return ResultadoOperacao.Erro("Informe o nome do servidor")
        if (matricula.isBlank()) return ResultadoOperacao.Erro("Informe a matrícula")
        validarVeiculoDaTroca(textoPlaca, modelo, cor, motivo)?.let { return ResultadoOperacao.Erro(it) }
        return db.withTransaction {
            val existente = servidorDao.buscarPorMatricula(matricula.trim())
            val servidorId = existente?.id
                ?: servidorDao.inserir(Servidor(nome = nome.trim(), matricula = matricula.trim(), temporario = true))
            inserirTroca(servidorId, textoPlaca, tipo, modelo, cor, motivo, agora)
            registrarEntrada(textoPlaca, porteiro, agora)
        }
    }

    /** Placa não autorizada que não é de servidor: registra a ocorrência e o porteiro aciona o superior. */
    suspend fun acionarSuperior(
        textoPlaca: String,
        porteiro: String,
        agora: Long = System.currentTimeMillis()
    ): ResultadoOperacao {
        if (!Placa.valida(textoPlaca)) return ResultadoOperacao.Erro("Placa inválida")
        val placa = Placa.normalizar(textoPlaca)
        ocorrenciaDao.inserir(
            Ocorrencia(
                placa = placa, instante = agora, porteiro = porteiro,
                descricao = "Veículo não autorizado e sem vínculo com servidor. Superior acionado."
            )
        )
        return ResultadoOperacao.Sucesso("Ocorrência registrada para $placa. Acione o seu superior.")
    }

    suspend fun salvarServidor(servidor: Servidor): ResultadoOperacao {
        if (servidor.nome.isBlank()) return ResultadoOperacao.Erro("Informe o nome do servidor")
        if (servidor.matricula.isBlank()) return ResultadoOperacao.Erro("Informe a matrícula")
        return try {
            if (servidor.id == 0L) servidorDao.inserir(servidor) else servidorDao.atualizar(servidor)
            ResultadoOperacao.Sucesso("Servidor salvo")
        } catch (e: SQLiteConstraintException) {
            ResultadoOperacao.Erro("Já existe um servidor com essa matrícula")
        }
    }

    /** O administrador confirma o cadastro temporário feito pelo porteiro, que passa a ser definitivo. */
    suspend fun efetivarServidor(servidor: Servidor): ResultadoOperacao {
        if (!servidor.temporario) return ResultadoOperacao.Erro("O cadastro de ${servidor.nome} já é definitivo")
        servidorDao.atualizar(servidor.copy(temporario = false))
        return ResultadoOperacao.Sucesso("Cadastro de ${servidor.nome} efetivado")
    }

    suspend fun excluirServidor(servidor: Servidor) = servidorDao.excluir(servidor)

    suspend fun salvarVeiculo(veiculo: Veiculo): ResultadoOperacao {
        if (!Placa.valida(veiculo.placa)) return ResultadoOperacao.Erro("Placa inválida")
        if (veiculo.modelo.isBlank() || veiculo.cor.isBlank()) return ResultadoOperacao.Erro("Informe modelo e cor")
        val ajustado = veiculo.copy(placa = Placa.normalizar(veiculo.placa))
        return try {
            if (ajustado.id == 0L) veiculoDao.inserir(ajustado) else veiculoDao.atualizar(ajustado)
            ResultadoOperacao.Sucesso("Veículo salvo")
        } catch (e: SQLiteConstraintException) {
            ResultadoOperacao.Erro("Já existe um veículo com essa placa")
        }
    }

    suspend fun excluirVeiculo(veiculo: Veiculo) = veiculoDao.excluir(veiculo)

    /**
     * Troca temporária do dia, usada pelo administrador e pelo servidor. Vale direto, sem aprovação,
     * de agora até as 23h59 do mesmo dia.
     */
    suspend fun registrarTrocaDoDia(
        servidorId: Long, placa: String, tipo: TipoVeiculo, modelo: String, cor: String, motivo: String,
        agora: Long = System.currentTimeMillis()
    ): ResultadoOperacao {
        validarVeiculoDaTroca(placa, modelo, cor, motivo)?.let { return ResultadoOperacao.Erro(it) }
        if (servidorDao.buscar(servidorId) == null) return ResultadoOperacao.Erro("Servidor não encontrado")
        inserirTroca(servidorId, placa, tipo, modelo, cor, motivo, agora)
        return ResultadoOperacao.Sucesso("Troca temporária registrada: vale hoje, até 23h59")
    }

    suspend fun excluirTroca(troca: TrocaTemporaria) = trocaDao.excluir(troca)

    suspend fun salvarUsuario(
        id: Long, nome: String, login: String, senha: String, perfil: Perfil, servidorId: Long?
    ): ResultadoOperacao {
        val loginAjustado = login.trim().lowercase()
        if (nome.isBlank()) return ResultadoOperacao.Erro("Informe o nome")
        if (loginAjustado.length < 3) return ResultadoOperacao.Erro("O login precisa ter pelo menos 3 caracteres")
        val atual = if (id == 0L) null else usuarioDao.buscar(id)
        val novaSenha = senha.isNotEmpty()
        if (!novaSenha && atual == null) return ResultadoOperacao.Erro("Informe uma senha")
        if (novaSenha && senha.length < 4) return ResultadoOperacao.Erro("A senha precisa ter pelo menos 4 caracteres")
        if (perfil == Perfil.SERVIDOR && (servidorId == null || servidorDao.buscar(servidorId) == null)) {
            return ResultadoOperacao.Erro("Escolha o servidor a que esta conta pertence")
        }
        val deixaDeSerAdministrador = atual?.perfil == Perfil.ADMINISTRADOR && perfil != Perfil.ADMINISTRADOR
        if (deixaDeSerAdministrador && usuarioDao.quantidadeDeAdministradores() <= 1) {
            return ResultadoOperacao.Erro("O sistema precisa de pelo menos um administrador")
        }

        val sal = if (novaSenha) Senha.novoSal() else atual?.sal.orEmpty()
        val hash = if (novaSenha) Senha.calcular(senha, sal) else atual?.senhaHash.orEmpty()
        val usuario = Usuario(
            id = atual?.id ?: 0L, nome = nome.trim(), login = loginAjustado, sal = sal, senhaHash = hash,
            perfil = perfil, servidorId = if (perfil == Perfil.SERVIDOR) servidorId else null
        )
        return try {
            if (atual == null) usuarioDao.inserir(usuario) else usuarioDao.atualizar(usuario)
            ResultadoOperacao.Sucesso("Usuário salvo")
        } catch (e: SQLiteConstraintException) {
            ResultadoOperacao.Erro("Já existe um usuário com esse login")
        }
    }

    suspend fun excluirUsuario(usuario: Usuario): ResultadoOperacao {
        if (usuario.perfil == Perfil.ADMINISTRADOR && usuarioDao.quantidadeDeAdministradores() <= 1) {
            return ResultadoOperacao.Erro("O sistema precisa de pelo menos um administrador")
        }
        usuarioDao.excluir(usuario)
        return ResultadoOperacao.Sucesso("Usuário excluído")
    }

    /**
     * O histórico de entradas, saídas e ocorrências é guardado por 2 anos (resposta do professor).
     * As trocas temporárias também guardam dados pessoais (placa e motivo) e seguem o mesmo prazo (LGPD).
     */
    suspend fun apagarHistoricoAntigo(agora: Long = System.currentTimeMillis()) {
        val limite = Validade.limiteDoHistorico(agora)
        registroDao.excluirAnterioresA(limite)
        ocorrenciaDao.excluirAnterioresA(limite)
        trocaDao.excluirAnterioresA(limite)
    }

    private fun validarVeiculoDaTroca(placa: String, modelo: String, cor: String, motivo: String): String? = when {
        !Placa.valida(placa) -> "Placa inválida"
        modelo.isBlank() || cor.isBlank() -> "Informe modelo e cor"
        motivo.isBlank() -> "Informe o motivo"
        else -> null
    }

    private suspend fun inserirTroca(
        servidorId: Long, placa: String, tipo: TipoVeiculo, modelo: String, cor: String, motivo: String, agora: Long
    ) {
        trocaDao.inserir(
            TrocaTemporaria(
                servidorId = servidorId, placa = Placa.normalizar(placa), tipo = tipo, modelo = modelo.trim(),
                cor = cor.trim(), motivo = motivo.trim(), inicio = agora, fim = Validade.fimDoDia(agora)
            )
        )
    }

    /** Cria dados fictícios na primeira execução, para testes e para a demonstração. */
    suspend fun popularDadosDeExemplo() {
        if (usuarioDao.quantidade() > 0) return
        val professor = servidorDao.inserir(Servidor(nome = "Prof. Exemplo Silva", matricula = "2020001"))
        val servidor = servidorDao.inserir(Servidor(nome = "Servidor Teste Souza", matricula = "2020002"))
        veiculoDao.inserir(Veiculo(placa = "ABC1D23", modelo = "Gol", cor = "Branco", servidorId = professor))
        veiculoDao.inserir(Veiculo(placa = "XYZ9K88", modelo = "Civic", cor = "Preto", servidorId = servidor))
        veiculoDao.inserir(
            Veiculo(placa = "MTO1A23", tipo = TipoVeiculo.MOTO, modelo = "CG 160", cor = "Vermelha", servidorId = servidor)
        )
        salvarUsuario(0, "Administrador Exemplo", "admin", "admin", Perfil.ADMINISTRADOR, null)
        salvarUsuario(0, "Porteiro Exemplo", "porteiro", "1234", Perfil.PORTEIRO, null)
        salvarUsuario(0, "Prof. Exemplo Silva", "professor", "1234", Perfil.SERVIDOR, professor)
        salvarUsuario(0, "Servidor Teste Souza", "servidor", "1234", Perfil.SERVIDOR, servidor)
    }
}
