package com.example.smartparkguarita.viewmodel

import com.example.smartparkguarita.data.entity.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Usuário que entrou no aplicativo. Cada entrada e saída registrada leva o nome dele. */
class Sessao {
    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    fun entrar(usuario: Usuario) {
        _usuario.value = usuario
    }

    fun sair() {
        _usuario.value = null
    }
}
