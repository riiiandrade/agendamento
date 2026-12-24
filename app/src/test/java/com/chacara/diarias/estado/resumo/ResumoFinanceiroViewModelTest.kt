package com.chacara.diarias.estado.resumo

import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.servicos.RelatorioMensal
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.servicos.ResumoFinanceiro
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ResumoFinanceiroViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    @Test
    fun exibeTotaisEReservasDoMesSelecionado() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Carlos Andrade"), Telefone("11987654321"), null),
        )
        val periodo = Periodo(LocalDateTime.of(2027, 1, 10, 14, 0), LocalDateTime.of(2027, 1, 12, 12, 0))
        repositorioDeReservas.salvar(Reserva.nova(idCliente, periodo, Valor.deReais("450"), Valor.deReais("200")))

        val viewModel = ResumoFinanceiroViewModel(
            resumoFinanceiro = ResumoFinanceiro(repositorioDeReservas),
            repositorioDeReservas = repositorioDeReservas,
            repositorioDeClientes = repositorioDeClientes,
            mesInicial = YearMonth.of(2027, 1),
        )
        advanceUntilIdle()

        assertEquals(Valor.deReais("200"), viewModel.estado.value.resumo.totalRecebido)
        assertEquals(Valor.deReais("250"), viewModel.estado.value.resumo.saldoAReceber)
        assertEquals(3, viewModel.estado.value.resumo.diasAlugados)
        assertEquals(1, viewModel.estado.value.reservasDoMes.size)
        assertEquals("Carlos Andrade", viewModel.estado.value.reservasDoMes.first().nomeDoCliente)

        viewModel.avancarMes()
        advanceUntilIdle()
        assertEquals(YearMonth.of(2027, 2), viewModel.estado.value.mesAtual)
        assertEquals(0, viewModel.estado.value.reservasDoMes.size)
    }

    @Test
    fun geraRelatorioDoMesAtualETrataErroDeCompartilhamento() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Carlos Andrade"), Telefone("11987654321"), null),
        )
        val periodo = Periodo(LocalDateTime.of(2027, 1, 10, 14, 0), LocalDateTime.of(2027, 1, 12, 12, 0))
        repositorioDeReservas.salvar(Reserva.nova(idCliente, periodo, Valor.deReais("450"), null))

        val relatorio = RelatorioMensal(repositorioDeClientes, repositorioDeReservas)
        var mesCompartilhado: YearMonth? = null
        var falharPdf = false
        val viewModel = ResumoFinanceiroViewModel(
            resumoFinanceiro = ResumoFinanceiro(repositorioDeReservas),
            repositorioDeReservas = repositorioDeReservas,
            repositorioDeClientes = repositorioDeClientes,
            mesInicial = YearMonth.of(2027, 1),
            acaoDeBuscarDadosDoRelatorio = relatorio::dadosDoRelatorioMensal,
            acaoDeGerarECompartilharPdf = { mes, _ ->
                if (falharPdf) error("Falha simulada")
                mesCompartilhado = mes
            },
        )
        advanceUntilIdle()

        viewModel.gerarRelatorioDoMes()
        advanceUntilIdle()
        assertEquals(YearMonth.of(2027, 1), mesCompartilhado)
        assertEquals(null, viewModel.estado.value.erroRelatorio)

        falharPdf = true
        viewModel.gerarRelatorioDoMes()
        advanceUntilIdle()
        assertEquals("Não foi possível gerar o relatório em PDF.", viewModel.estado.value.erroRelatorio)
    }
}
