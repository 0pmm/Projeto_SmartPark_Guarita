package com.example.smartparkguarita.viewmodel

import com.example.smartparkguarita.data.entity.Porteiro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Porteiro que entrou no aplicativo. Cada entrada e saída registrada leva o nome dele. */
class SessaoPorteiro {
    private val _porteiro = MutableStateFlow<Porteiro?>(null)
    val porteiro: StateFlow<Porteiro?> = _porteiro.asStateFlow()

    fun entrar(porteiro: Porteiro) {
        _porteiro.value = porteiro
    }

    fun sair() {
        _porteiro.value = null
    }
}
