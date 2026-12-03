package com.example.smartparkguarita.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartparkguarita.data.SmartParkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val login: String = "",
    val senha: String = "",
    val erro: String? = null
) {
    val podeEntrar: Boolean
        get() = login.isNotBlank() && senha.isNotEmpty()
}

/** US13: o porteiro precisa se credenciar antes de usar o aplicativo. */
class LoginViewModel(
    private val repositorio: SmartParkRepository,
    private val sessao: SessaoPorteiro
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun aoMudarLogin(texto: String) {
        _estado.update { it.copy(login = texto, erro = null) }
    }

    fun aoMudarSenha(texto: String) {
        _estado.update { it.copy(senha = texto, erro = null) }
    }

    fun entrar(aoConcluir: () -> Unit) {
        viewModelScope.launch {
            val porteiro = repositorio.entrar(_estado.value.login, _estado.value.senha)
            if (porteiro == null) {
                _estado.update { it.copy(senha = "", erro = "Login ou senha incorretos") }
            } else {
                sessao.entrar(porteiro)
                _estado.value = LoginUiState()
                aoConcluir()
            }
        }
    }
}
