package com.example.smartparkguarita.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartparkguarita.viewmodel.AppViewModelProvider
import com.example.smartparkguarita.viewmodel.Aviso
import com.example.smartparkguarita.viewmodel.LoginViewModel

/** US13: login do porteiro. */
@Composable
fun LoginScreen(
    aoVoltar: () -> Unit,
    aoEntrar: () -> Unit,
    viewModel: LoginViewModel = viewModel<LoginViewModel>(factory = AppViewModelProvider.Fabrica)
) {
    val estado by viewModel.estado.collectAsState()

    TelaBase(titulo = "Entrar como porteiro", aoVoltar = aoVoltar) {
        Text(
            "Identifique-se para registrar entradas e saídas.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        CampoTexto(estado.login, viewModel::aoMudarLogin, "Login")
        CampoSenha(estado.senha, viewModel::aoMudarSenha, "Senha")
        estado.erro?.let { AvisoTexto(Aviso(it, erro = true)) }
        Button(
            onClick = { viewModel.entrar(aoEntrar) },
            enabled = estado.podeEntrar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Entrar")
        }
    }
}
