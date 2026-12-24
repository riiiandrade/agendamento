package com.chacara.diarias.estado.configuracoes

import com.chacara.diarias.estado.PreferenciaDeBloqueioEmMemoria
import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.backup.ResultadoDaImportacao
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.lembretes.NoDiaDaEntrada
import com.chacara.diarias.regras.mensagens.ResultadoDaMensagemPadrao
import com.chacara.diarias.regras.servicos.AgendadorDeLembretesEmMemoria
import com.chacara.diarias.regras.servicos.AgendamentoDeReservas
import com.chacara.diarias.regras.servicos.LembretesDeReservas
import com.chacara.diarias.regras.servicos.PreferenciaDeAntecedenciaEmMemoria
import com.chacara.diarias.regras.servicos.PreferenciaDeTabelaEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeDatasBloqueadasEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.servicos.SugestaoDePreco
import com.chacara.diarias.regras.valores.Valor
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConfiguracoesViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    @Test
    fun atualizaAntecedenciaBloqueioPrecosEExportaBackup() = runTest {
        val preferenciaAntecedencia = PreferenciaDeAntecedenciaEmMemoria()
        val preferenciaBloqueio = PreferenciaDeBloqueioEmMemoria(true)
        val preferenciaTabela = PreferenciaDeTabelaEmMemoria()
        val agendamento = AgendamentoDeReservas(
            RepositorioDeReservasEmMemoria(),
            RepositorioDeDatasBloqueadasEmMemoria(),
            SugestaoDePreco(preferenciaTabela),
            LembretesDeReservas(
                RepositorioDeClientesEmMemoria(),
                preferenciaAntecedencia,
                AgendadorDeLembretesEmMemoria(),
                Clock.fixed(Instant.parse("2027-01-01T10:00:00Z"), ZoneOffset.UTC),
            ),
        )
        var backupExportado = false
        val viewModel = ConfiguracoesViewModel(
            preferenciaDeAntecedencia = preferenciaAntecedencia,
            preferenciaDeBloqueio = preferenciaBloqueio,
            preferenciaDeTabela = preferenciaTabela,
            agendamento = agendamento,
            acaoDeExportarBackup = { backupExportado = true },
        )
        advanceUntilIdle()

        viewModel.salvarHorasAntes("4")
        advanceUntilIdle()
        assertEquals(HorasAntes(4), preferenciaAntecedencia.observar().first())

        viewModel.selecionarNoDiaDaEntrada()
        advanceUntilIdle()
        assertEquals(NoDiaDaEntrada, preferenciaAntecedencia.observar().first())

        viewModel.alternarBloqueioAoAbrir(false)
        advanceUntilIdle()
        assertFalse(preferenciaBloqueio.observar().first())

        viewModel.atualizarValorDiaDeSemana("150,00")
        viewModel.atualizarValorFimDeSemana("280,00")
        viewModel.salvarTabelaDePrecos()
        advanceUntilIdle()
        assertEquals(Valor.deReais("150"), preferenciaTabela.observar().first().valorDoDiaDeSemana())
        assertEquals(Valor.deReais("280"), preferenciaTabela.observar().first().valorDoFimDeSemana())

        viewModel.exportarBackup()
        advanceUntilIdle()
        assertTrue(backupExportado)
    }

    @Test
    fun soImportaBackupAposConfirmacaoEExibeSucessoOuErro() = runTest {
        val preferenciaAntecedencia = PreferenciaDeAntecedenciaEmMemoria()
        val preferenciaBloqueio = PreferenciaDeBloqueioEmMemoria(true)
        val preferenciaTabela = PreferenciaDeTabelaEmMemoria()
        val agendamento = AgendamentoDeReservas(
            RepositorioDeReservasEmMemoria(),
            RepositorioDeDatasBloqueadasEmMemoria(),
            SugestaoDePreco(preferenciaTabela),
            LembretesDeReservas(
                RepositorioDeClientesEmMemoria(),
                preferenciaAntecedencia,
                AgendadorDeLembretesEmMemoria(),
                Clock.fixed(Instant.parse("2027-01-01T10:00:00Z"), ZoneOffset.UTC),
            ),
        )
        var conteudoImportado: String? = null
        var proximoResultado: ResultadoDaImportacao = ResultadoDaImportacao.Importado
        val viewModel = ConfiguracoesViewModel(
            preferenciaDeAntecedencia = preferenciaAntecedencia,
            preferenciaDeBloqueio = preferenciaBloqueio,
            preferenciaDeTabela = preferenciaTabela,
            agendamento = agendamento,
            acaoDeExportarBackup = {},
            acaoDeImportarBackup = { texto ->
                conteudoImportado = texto
                proximoResultado
            },
        )
        advanceUntilIdle()

        viewModel.solicitarConfirmacaoDeImportacao("""{"versao":1}""")
        assertTrue(viewModel.estado.value.exibindoConfirmacaoDeImportacao)
        assertEquals(null, conteudoImportado)

        viewModel.confirmarImportacao()
        advanceUntilIdle()
        assertFalse(viewModel.estado.value.exibindoConfirmacaoDeImportacao)
        assertEquals("""{"versao":1}""", conteudoImportado)
        assertEquals("Backup importado com sucesso.", viewModel.estado.value.mensagemDeFeedback)

        proximoResultado = ResultadoDaImportacao.ArquivoInvalido
        viewModel.solicitarConfirmacaoDeImportacao("invalido")
        viewModel.confirmarImportacao()
        advanceUntilIdle()
        assertEquals("Arquivo de backup inválido.", viewModel.estado.value.mensagemDeErro)
    }

    @Test
    fun carregaESalvaMensagemPadraoDoWhatsAppERecusaTextoVazio() = runTest {
        val preferenciaAntecedencia = PreferenciaDeAntecedenciaEmMemoria()
        val preferenciaBloqueio = PreferenciaDeBloqueioEmMemoria(true)
        val preferenciaTabela = PreferenciaDeTabelaEmMemoria()
        val agendamento = AgendamentoDeReservas(
            RepositorioDeReservasEmMemoria(),
            RepositorioDeDatasBloqueadasEmMemoria(),
            SugestaoDePreco(preferenciaTabela),
            LembretesDeReservas(
                RepositorioDeClientesEmMemoria(),
                preferenciaAntecedencia,
                AgendadorDeLembretesEmMemoria(),
                Clock.fixed(Instant.parse("2027-01-01T10:00:00Z"), ZoneOffset.UTC),
            ),
        )
        var mensagemSalva = "Mensagem inicial {nome}"
        val viewModel = ConfiguracoesViewModel(
            preferenciaDeAntecedencia = preferenciaAntecedencia,
            preferenciaDeBloqueio = preferenciaBloqueio,
            preferenciaDeTabela = preferenciaTabela,
            agendamento = agendamento,
            acaoDeExportarBackup = {},
            acaoDeLerMensagemWhatsApp = { mensagemSalva },
            acaoDeSalvarMensagemWhatsApp = { texto ->
                if (texto.isBlank()) {
                    ResultadoDaMensagemPadrao.TextoVazio
                } else {
                    mensagemSalva = texto
                    ResultadoDaMensagemPadrao.MensagemSalva
                }
            },
        )
        advanceUntilIdle()
        assertEquals("Mensagem inicial {nome}", viewModel.estado.value.mensagemPadraoWhatsApp)

        viewModel.atualizarMensagemWhatsApp("   ")
        viewModel.salvarMensagemWhatsApp()
        advanceUntilIdle()
        assertEquals("Escreva uma mensagem antes de salvar.", viewModel.estado.value.erroMensagemWhatsApp)
        assertEquals("Mensagem inicial {nome}", mensagemSalva)

        viewModel.atualizarMensagemWhatsApp("Oi {nome}, entrada {entrada} e saída {saida}")
        viewModel.salvarMensagemWhatsApp()
        advanceUntilIdle()
        assertEquals("Oi {nome}, entrada {entrada} e saída {saida}", mensagemSalva)
        assertEquals("Mensagem salva.", viewModel.estado.value.mensagemDeFeedback)
    }
}
