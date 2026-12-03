package com.example.smartparkguarita.domain

import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.time.ZoneId

enum class Perfil(val rotulo: String, val descricao: String) {
    PORTEIRO("Porteiro", "Entrar com o seu login, consultar placas e registrar entradas e saídas"),
    ADMINISTRADOR("Administrador", "Cadastros, trocas temporárias, ocorrências e painel"),
    SERVIDOR("Servidor/Professor", "Pedir uma troca temporária de veículo para o dia")
}

enum class TipoVeiculo(val rotulo: String) {
    CARRO("Carro"),
    MOTO("Moto")
}

/**
 * Turnos usados no painel.
 * Horários provisórios (a equipe não perguntou ao professor): manhã 6h às 12h, tarde 12h às 18h e noite 18h às 6h.
 */
enum class Turno(val rotulo: String) {
    MANHA("Manhã"),
    TARDE("Tarde"),
    NOITE("Noite");

    companion object {
        fun deHora(hora: Int): Turno = when (hora) {
            in 6..11 -> MANHA
            in 12..17 -> TARDE
            else -> NOITE
        }

        fun deInstante(milissegundos: Long): Turno {
            val hora = Instant.ofEpochMilli(milissegundos).atZone(ZoneId.systemDefault()).hour
            return deHora(hora)
        }
    }
}

/** Validação e normalização de placas (formato antigo ABC1234 e Mercosul ABC1D23). */
object Placa {
    private val padrao = Regex("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$")

    fun normalizar(texto: String): String = texto.uppercase().filter { it.isLetterOrDigit() }

    fun valida(texto: String): Boolean = padrao.matches(normalizar(texto))
}

/** Prazos do sistema: a troca temporária vale só para o dia, e o histórico é guardado por 2 anos. */
object Validade {
    fun fimDoDia(agora: Long, zona: ZoneId = ZoneId.systemDefault()): Long =
        Instant.ofEpochMilli(agora).atZone(zona).toLocalDate()
            .atTime(23, 59, 59).atZone(zona).toInstant().toEpochMilli()

    fun limiteDoHistorico(agora: Long, zona: ZoneId = ZoneId.systemDefault()): Long =
        Instant.ofEpochMilli(agora).atZone(zona).minusYears(2).toInstant().toEpochMilli()
}

enum class SituacaoTroca(val rotulo: String) {
    ATIVA("Ativa"),
    EXPIRADA("Expirada");

    companion object {
        fun de(fim: Long, agora: Long): SituacaoTroca = if (agora <= fim) ATIVA else EXPIRADA
    }
}

/** Senhas dos porteiros: guardadas como hash SHA-256 com um sal aleatório, nunca em texto. */
object Senha {
    private val aleatorio = SecureRandom()

    fun novoSal(): String {
        val bytes = ByteArray(16)
        aleatorio.nextBytes(bytes)
        return bytes.paraHexadecimal()
    }

    fun calcular(senha: String, sal: String): String =
        MessageDigest.getInstance("SHA-256").digest((sal + senha).toByteArray(Charsets.UTF_8)).paraHexadecimal()

    fun confere(senha: String, sal: String, hash: String): Boolean = calcular(senha, sal) == hash

    private fun ByteArray.paraHexadecimal(): String = joinToString("") { "%02x".format(it) }
}

sealed interface ResultadoConsulta {
    data class Autorizado(val placa: String, val servidor: String, val modelo: String) : ResultadoConsulta

    data class AutorizadoTroca(val placa: String, val servidor: String, val validoAte: Long) : ResultadoConsulta

    data class NaoAutorizado(val placa: String) : ResultadoConsulta

    data object PlacaInvalida : ResultadoConsulta
}

sealed interface ResultadoOperacao {
    data class Sucesso(val mensagem: String) : ResultadoOperacao

    data class Erro(val mensagem: String) : ResultadoOperacao
}

data class MovimentoTurno(val turno: Turno, val entradas: Int, val saidas: Int)
