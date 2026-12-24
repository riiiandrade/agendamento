package com.chacara.diarias.regras.backup

import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.lembretes.AgendadorDeLembretes
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.servicos.AgendadorDeLembretesEmMemoria
import com.chacara.diarias.regras.servicos.LembretesDeReservas
import com.chacara.diarias.regras.servicos.PreferenciaDeAntecedenciaEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.Clock
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ImportadorDeBackupTest {
    private val clientes = RepositorioDeClientesEmMemoria()
    private val reservas = RepositorioDeReservasEmMemoria()
    private val agendador = AgendadorDeLembretesEmMemoria()
    private val restaurador = RestauradorEmMemoria()

    private fun importador(alarmes: AgendadorDeLembretes = agendador): ImportadorDeBackup {
        val relogio = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC)
        val lembretes = LembretesDeReservas(clientes, PreferenciaDeAntecedenciaEmMemoria(), alarmes, relogio)
        return ImportadorDeBackup(LeitorDeBackup(), restaurador, reservas, lembretes)
    }

    @Test
    fun arquivoValidoSubstituiOsDados() = runTest {
        assertEquals(ResultadoDaImportacao.Importado, importador().importar(BackupDeExemplo.JSON))
        assertEquals(1, restaurador.chamadas)
    }

    @Test
    fun arquivoRecusadoNaoChegaARestauracao() = runTest {
        val outraVersao = BackupDeExemplo.JSON.replace("\"versao\": 1", "\"versao\": 2")

        assertEquals(ResultadoDaImportacao.ArquivoInvalido, importador().importar("{corrompido"))
        assertEquals(ResultadoDaImportacao.VersaoNaoSuportada, importador().importar(outraVersao))
        assertEquals(0, restaurador.chamadas)
    }

    @Test
    fun falhaAoGravarViraResultadoDeErroEMantemLembretes() = runTest {
        cadastrarReservaAntiga()
        restaurador.falha = IllegalStateException("disco cheio")

        assertEquals(ResultadoDaImportacao.FalhaAoRestaurar, importador().importar(BackupDeExemplo.JSON))
        assertEquals(setOf(1L), agendador.agendados.keys)
    }

    @Test
    fun trocaOsLembretesAntigosPelosDoBackup() = runTest {
        cadastrarReservaAntiga()

        importador().importar(BackupDeExemplo.JSON)

        assertEquals(setOf(70L), agendador.agendados.keys)
    }

    @Test
    fun falhaNoLembreteNaoEscondeQueOsDadosForamRestaurados() = runTest {
        val alarmesComFalha = object : AgendadorDeLembretes by agendador {
            override suspend fun agendar(lembrete: com.chacara.diarias.regras.lembretes.DadosDoLembrete) =
                throw IllegalStateException("limite de alarmes")
        }

        assertEquals(ResultadoDaImportacao.Importado, importador(alarmesComFalha).importar(BackupDeExemplo.JSON))
    }

    @Test
    fun cancelamentoNaoViraErroDeImportacao() {
        restaurador.falha = CancellationException("tela fechada")

        assertThrows(CancellationException::class.java) {
            kotlinx.coroutines.runBlocking { importador().importar(BackupDeExemplo.JSON) }
        }
    }

    private suspend fun cadastrarReservaAntiga() {
        val id = clientes.salvar(Cliente(IdDoCliente.NOVO, Nome("Antigo"), Telefone("1133334444"), null))
        val entrada = LocalDateTime.of(2026, 2, 1, 14, 0)
        val periodo = Periodo(entrada, entrada.plusDays(1))
        val idDaReserva = reservas.salvar(Reserva.nova(id, periodo, Valor.deReais("100"), null))
        LembretesDeReservas(
            clientes,
            PreferenciaDeAntecedenciaEmMemoria(),
            agendador,
            Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC),
        ).atualizar(reservas.buscarPorId(idDaReserva)!!)
    }

    private inner class RestauradorEmMemoria : RestauradorDeDados {
        var chamadas = 0
        var falha: Exception? = null

        override suspend fun substituirTudo(conteudo: ConteudoDoBackup) {
            falha?.let { throw it }
            chamadas++
            reservas.listarTodas().forEach { reservas.excluir(it.id) }
            conteudo.clientes.forEach { clientes.salvar(it) }
            conteudo.reservas.forEach { reservas.salvar(it) }
        }
    }
}
