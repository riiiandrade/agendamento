package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.historico.HistoricoDoCliente
import com.chacara.diarias.regras.historico.ReservaDoHistorico
import com.chacara.diarias.regras.historico.ResultadoDoHistorico
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoricoDeReservasTest {
    private val clientes = RepositorioDeClientesEmMemoria()
    private val reservas = RepositorioDeReservasEmMemoria()
    private val historicoDeReservas = HistoricoDeReservas(clientes, reservas)

    @Test
    fun reservasVoltamDaMaisRecenteParaAMaisAntiga() = runTest {
        val ana = salvarCliente("Ana")
        salvarReserva(ana, dia = 10, recebido = "100")
        salvarReserva(ana, dia = 20, recebido = "300")
        salvarReserva(ana, dia = 5, recebido = "0")

        assertEquals(listOf(20, 10, 5), historicoDe(ana).reservas.map { it.entrada.dayOfMonth })
    }

    @Test
    fun cadaReservaTrazPeriodoEValores() = runTest {
        val ana = salvarCliente("Ana")
        salvarReserva(ana, dia = 10, recebido = "100")

        val esperada = ReservaDoHistorico(
            entrada = LocalDateTime.of(2026, 3, 10, 14, 0),
            saida = LocalDateTime.of(2026, 3, 11, 12, 0),
            valorTotal = Valor.deReais("300"),
            valorRecebido = Valor.deReais("100"),
            saldoAReceber = Valor.deReais("200"),
            status = StatusDePagamento.PENDENTE,
        )
        assertEquals(listOf(esperada), historicoDe(ana).reservas)
    }

    @Test
    fun totaisBatemComASomaDasReservas() = runTest {
        val ana = salvarCliente("Ana")
        salvarReserva(ana, dia = 10, recebido = "100.10")
        salvarReserva(ana, dia = 20, recebido = "300")

        assertEquals(Valor.deReais("400.10"), historicoDe(ana).totalPago)
        assertEquals(Valor.deReais("199.90"), historicoDe(ana).totalEmAberto)
    }

    @Test
    fun reservaSemInformacaoFicaForaDosTotais() = runTest {
        val ana = salvarCliente("Ana")
        salvarReserva(ana, dia = 10, recebido = "100")
        salvarReserva(ana, dia = 20, recebido = null)

        val historico = historicoDe(ana)

        val semInformacao = historico.reservas.first()
        assertEquals(StatusDePagamento.SEM_INFORMACAO, semInformacao.status)
        assertEquals(null, semInformacao.valorRecebido)
        assertEquals(null, semInformacao.saldoAReceber)
        assertEquals(Valor.deReais("100"), historico.totalPago)
        assertEquals(Valor.deReais("200"), historico.totalEmAberto)
    }

    @Test
    fun clienteSemReservasDevolveVazioEZero() = runTest {
        val ana = salvarCliente("Ana")

        assertEquals(HistoricoDoCliente(emptyList(), Valor.ZERO, Valor.ZERO), historicoDe(ana))
    }

    @Test
    fun reservasDeOutroClienteNaoAparecem() = runTest {
        val ana = salvarCliente("Ana")
        val bruno = salvarCliente("Bruno")
        salvarReserva(ana, dia = 10, recebido = "100")
        salvarReserva(bruno, dia = 20, recebido = "300")

        val historico = historicoDe(ana)

        assertEquals(listOf(10), historico.reservas.map { it.entrada.dayOfMonth })
        assertEquals(Valor.deReais("100"), historico.totalPago)
    }

    @Test
    fun clienteInexistenteDevolveErro() = runTest {
        assertEquals(ResultadoDoHistorico.ClienteInexistente, historicoDeReservas.historicoDoCliente(IdDoCliente(99)))
    }

    private suspend fun historicoDe(id: IdDoCliente): HistoricoDoCliente {
        val resultado = historicoDeReservas.historicoDoCliente(id)
        return (resultado as ResultadoDoHistorico.HistoricoEncontrado).historico
    }

    private suspend fun salvarCliente(nome: String): IdDoCliente =
        clientes.salvar(Cliente(IdDoCliente.NOVO, Nome(nome), Telefone("11912345678"), null))

    private suspend fun salvarReserva(cliente: IdDoCliente, dia: Int, recebido: String?) {
        val periodo = Periodo(LocalDateTime.of(2026, 3, dia, 14, 0), LocalDateTime.of(2026, 3, dia + 1, 12, 0))
        reservas.salvar(Reserva.nova(cliente, periodo, Valor.deReais("300"), recebido?.let { Valor.deReais(it) }))
    }
}
