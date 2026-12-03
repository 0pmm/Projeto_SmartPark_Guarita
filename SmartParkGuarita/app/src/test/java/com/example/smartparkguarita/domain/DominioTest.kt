package com.example.smartparkguarita.domain

import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlacaTest {
    @Test
    fun aceitaPlacaNoFormatoMercosul() {
        assertTrue(Placa.valida("BRA2E19"))
    }

    @Test
    fun aceitaPlacaNoFormatoAntigoComHifen() {
        assertTrue(Placa.valida("abc-1234"))
    }

    @Test
    fun rejeitaPlacaCurta() {
        assertFalse(Placa.valida("12"))
    }

    @Test
    fun rejeitaPlacaSemLetrasNoInicio() {
        assertFalse(Placa.valida("1234567"))
    }

    @Test
    fun normalizaParaMaiusculasESemSeparadores() {
        assertEquals("ABC1234", Placa.normalizar("abc-1234"))
    }
}

class ValidadeTest {
    private val agora = Instant.parse("2026-11-25T10:00:00Z").toEpochMilli()

    @Test
    fun trocaTerminaAs2359DoMesmoDia() {
        val fim = Validade.fimDoDia(agora, ZoneOffset.UTC)
        assertEquals(Instant.parse("2026-11-25T23:59:59Z").toEpochMilli(), fim)
    }

    @Test
    fun historicoEGuardadoPorDoisAnos() {
        val limite = Validade.limiteDoHistorico(agora, ZoneOffset.UTC)
        assertEquals(Instant.parse("2024-11-25T10:00:00Z").toEpochMilli(), limite)
    }

    @Test
    fun trocaFicaAtivaAteOFimEDepoisExpira() {
        val fim = Validade.fimDoDia(agora, ZoneOffset.UTC)
        assertEquals(SituacaoTroca.ATIVA, SituacaoTroca.de(fim, agora))
        assertEquals(SituacaoTroca.EXPIRADA, SituacaoTroca.de(fim, fim + 1))
    }
}

class SenhaTest {
    @Test
    fun confereASenhaCorreta() {
        val sal = Senha.novoSal()
        val hash = Senha.calcular("1234", sal)
        assertTrue(Senha.confere("1234", sal, hash))
    }

    @Test
    fun recusaUmaSenhaErrada() {
        val sal = Senha.novoSal()
        val hash = Senha.calcular("1234", sal)
        assertFalse(Senha.confere("4321", sal, hash))
    }

    @Test
    fun osDoisSaisDiferentesGeramHashesDiferentes() {
        assertNotEquals(
            Senha.calcular("1234", "aaaa"),
            Senha.calcular("1234", "bbbb")
        )
    }

    @Test
    fun aSenhaNaoApareceNoHash() {
        assertFalse(Senha.calcular("1234", Senha.novoSal()).contains("1234"))
    }
}

class TurnoTest {
    @Test
    fun manhaVaiDas6AsOnze() {
        assertEquals(Turno.MANHA, Turno.deHora(6))
        assertEquals(Turno.MANHA, Turno.deHora(11))
    }

    @Test
    fun tardeVaiDas12AsDezessete() {
        assertEquals(Turno.TARDE, Turno.deHora(12))
        assertEquals(Turno.TARDE, Turno.deHora(17))
    }

    @Test
    fun noiteCobreDas18AteAMadrugada() {
        assertEquals(Turno.NOITE, Turno.deHora(18))
        assertEquals(Turno.NOITE, Turno.deHora(0))
        assertEquals(Turno.NOITE, Turno.deHora(5))
    }
}
