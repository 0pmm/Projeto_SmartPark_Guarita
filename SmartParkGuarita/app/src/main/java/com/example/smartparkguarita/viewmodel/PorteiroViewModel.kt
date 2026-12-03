package com.example.smartparkguarita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartparkguarita.data.SmartParkRepository
import com.example.smartparkguarita.data.entity.RegistroAcesso
import com.example.smartparkguarita.data.entity.Usuario
import com.example.smartparkguarita.domain.Placa
import com.example.smartparkguarita.domain.ResultadoConsulta
import com.example.smartparkguarita.domain.ResultadoOperacao
import com.example.smartparkguarita.domain.TipoVeiculo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PorteiroUiState(
    val placa: String = "",
    val resultado: ResultadoConsulta? = null,
    val mensagem: String? = null,
    val mensagemEhErro: Boolean = false,
    val erroLiberacao: String? = null
) {
    /** A entrada só pode ser registrada depois de uma consulta que autorizou o veículo. */
    val podeRegistrarEntrada: Boolean
        get() = resultado is ResultadoConsulta.Autorizado || resultado is ResultadoConsulta.AutorizadoTroca

    val naoAutorizado: Boolean
        get() = resultado is ResultadoConsulta.NaoAutorizado

    val podeConsultar: Boolean
        get() = placa.isNotBlank()
}

/** US01 a US04, US15 e US16: consulta, entrada, saída, liberação de servidor e ocorrência. */
class PorteiroViewModel(
    private val repositorio: SmartParkRepository,
    private val sessao: Sessao
) : ViewModel() {

    private val _estado = MutableStateFlow(PorteiroUiState())
    val estado: StateFlow<PorteiroUiState> = _estado.asStateFlow()

    val usuario: StateFlow<Usuario?> = sessao.usuario

    val presentes: StateFlow<List<RegistroAcesso>> = repositorio.presentes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val nomePorteiro: String
        get() = sessao.usuario.value?.nome ?: "Porteiro"

    fun aoMudarPlaca(texto: String) {
        _estado.update {
            it.copy(placa = Placa.normalizar(texto).take(7), resultado = null, mensagem = null)
        }
    }

    fun consultar() {
        viewModelScope.launch {
            val resultado = repositorio.consultarPlaca(_estado.value.placa)
            _estado.update { it.copy(resultado = resultado, mensagem = null) }
        }
    }

    fun registrarEntrada() {
        viewModelScope.launch {
            aplicar(repositorio.registrarEntrada(_estado.value.placa, nomePorteiro))
        }
    }

    fun registrarSaida() {
        viewModelScope.launch {
            aplicar(repositorio.registrarSaida(_estado.value.placa, nomePorteiro))
        }
    }

    fun limparErroLiberacao() {
        _estado.update { it.copy(erroLiberacao = null) }
    }

    fun liberarServidor(
        nome: String, matricula: String, tipo: TipoVeiculo, modelo: String, cor: String, motivo: String,
        aoConcluir: () -> Unit
    ) {
        viewModelScope.launch {
            val resultado = repositorio.liberarServidor(
                _estado.value.placa, nome, matricula, tipo, modelo, cor, motivo, nomePorteiro
            )
            when (resultado) {
                is ResultadoOperacao.Sucesso -> {
                    aplicar(resultado)
                    aoConcluir()
                }
                is ResultadoOperacao.Erro -> _estado.update { it.copy(erroLiberacao = resultado.mensagem) }
            }
        }
    }

    fun acionarSuperior() {
        viewModelScope.launch {
            aplicar(repositorio.acionarSuperior(_estado.value.placa, nomePorteiro))
        }
    }

    fun sair() {
        sessao.sair()
    }

    private fun aplicar(resultado: ResultadoOperacao) {
        when (resultado) {
            is ResultadoOperacao.Sucesso -> _estado.value = PorteiroUiState(
                mensagem = resultado.mensagem, mensagemEhErro = false
            )
            is ResultadoOperacao.Erro -> _estado.update {
                it.copy(mensagem = resultado.mensagem, mensagemEhErro = true)
            }
        }
    }
}
