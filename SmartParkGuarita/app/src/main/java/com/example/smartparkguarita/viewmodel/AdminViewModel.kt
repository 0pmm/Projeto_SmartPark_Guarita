package com.example.smartparkguarita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartparkguarita.data.SmartParkRepository
import com.example.smartparkguarita.data.entity.Ocorrencia
import com.example.smartparkguarita.data.entity.Servidor
import com.example.smartparkguarita.data.entity.TrocaTemporaria
import com.example.smartparkguarita.data.entity.Usuario
import com.example.smartparkguarita.data.entity.Veiculo
import com.example.smartparkguarita.domain.Perfil
import com.example.smartparkguarita.domain.ResultadoOperacao
import com.example.smartparkguarita.domain.TipoVeiculo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** US05 a US07, US14 e US17: cadastros, trocas temporárias, usuários e ocorrências. */
class AdminViewModel(private val repositorio: SmartParkRepository) : ViewModel() {

    val servidores: StateFlow<List<Servidor>> = repositorio.servidores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val veiculos: StateFlow<List<Veiculo>> = repositorio.veiculos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val trocas: StateFlow<List<TrocaTemporaria>> = repositorio.trocas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val usuarios: StateFlow<List<Usuario>> = repositorio.usuarios()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val ocorrencias: StateFlow<List<Ocorrencia>> = repositorio.ocorrencias()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _aviso = MutableStateFlow<Aviso?>(null)
    val aviso: StateFlow<Aviso?> = _aviso.asStateFlow()

    fun limparAviso() {
        _aviso.value = null
    }

    private fun executar(aoConcluir: () -> Unit = {}, acao: suspend () -> ResultadoOperacao) {
        viewModelScope.launch {
            val resultado = acao()
            _aviso.value = resultado.paraAviso()
            if (resultado is ResultadoOperacao.Sucesso) aoConcluir()
        }
    }

    fun salvarServidor(id: Long, nome: String, matricula: String, aoConcluir: () -> Unit) =
        executar(aoConcluir) {
            val temporario = servidores.value.firstOrNull { it.id == id }?.temporario ?: false
            repositorio.salvarServidor(
                Servidor(id = id, nome = nome.trim(), matricula = matricula.trim(), temporario = temporario)
            )
        }

    fun efetivarServidor(servidor: Servidor) = executar {
        repositorio.efetivarServidor(servidor)
    }

    fun excluirServidor(servidor: Servidor) = executar {
        repositorio.excluirServidor(servidor)
        ResultadoOperacao.Sucesso("Servidor excluído")
    }

    fun salvarVeiculo(
        id: Long, placa: String, tipo: TipoVeiculo, modelo: String, cor: String, servidorId: Long?,
        aoConcluir: () -> Unit
    ) = executar(aoConcluir) {
        if (servidorId == null) {
            ResultadoOperacao.Erro("Escolha o servidor dono do veículo")
        } else {
            repositorio.salvarVeiculo(
                Veiculo(id = id, placa = placa, tipo = tipo, modelo = modelo.trim(), cor = cor.trim(), servidorId = servidorId)
            )
        }
    }

    fun excluirVeiculo(veiculo: Veiculo) = executar {
        repositorio.excluirVeiculo(veiculo)
        ResultadoOperacao.Sucesso("Veículo excluído")
    }

    fun cadastrarTroca(
        servidorId: Long?, placa: String, tipo: TipoVeiculo, modelo: String, cor: String, motivo: String,
        aoConcluir: () -> Unit
    ) = executar(aoConcluir) {
        if (servidorId == null) {
            ResultadoOperacao.Erro("Escolha o servidor")
        } else {
            repositorio.registrarTrocaDoDia(servidorId, placa, tipo, modelo, cor, motivo)
        }
    }

    fun excluirTroca(troca: TrocaTemporaria) = executar {
        repositorio.excluirTroca(troca)
        ResultadoOperacao.Sucesso("Troca temporária excluída")
    }

    fun salvarUsuario(
        id: Long, nome: String, login: String, senha: String, perfil: Perfil, servidorId: Long?,
        aoConcluir: () -> Unit
    ) = executar(aoConcluir) { repositorio.salvarUsuario(id, nome, login, senha, perfil, servidorId) }

    fun excluirUsuario(usuario: Usuario) = executar { repositorio.excluirUsuario(usuario) }
}
