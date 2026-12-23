package com.chacara.diarias.estado.configuracoes

import com.chacara.diarias.estado.PreferenciaDeBloqueioEmMemoria
import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.lembretes.NoDiaDaEntrada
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
}
