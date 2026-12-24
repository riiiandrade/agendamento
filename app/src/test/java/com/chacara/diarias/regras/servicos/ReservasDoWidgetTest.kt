package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import com.chacara.diarias.regras.widget.ReservaParaWidget
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReservasDoWidgetTest {
    private val clientes = RepositorioDeClientesEmMemoria()
    private val reservas = RepositorioDeReservasEmMemoria()
    private val reservasDoWidget = ReservasDoWidget(clientes, reservas)

    @Test
    fun comReservasFuturasDevolveADeEntradaMaisProxima() = runTest {
        salvarReserva("Bruno", "2026-03-20T14:00", "2026-03-21T12:00")
        salvarReserva("Ana", "2026-03-10T14:00", "2026-03-12T12:00")
        salvarReserva("Carla", "2026-03-01T14:00", "2026-03-02T12:00")

        val proxima = proximaEm("2026-03-05T09:00")!!

        assertEquals("Ana", proxima.nomeDoCliente())
        assertEquals(LocalDateTime.of(2026, 3, 10, 14, 0), proxima.entrada())
        assertEquals(LocalDateTime.of(2026, 3, 12, 12, 0), proxima.saida())
        assertFalse(proxima.estaEmAndamento())
    }

    @Test
    fun semNenhumaReservaDevolveVazio() = runTest {
        assertNull(proximaEm("2026-03-05T09:00"))
    }

    @Test
    fun soComReservasTerminadasDevolveVazio() = runTest {
        salvarReserva("Ana", "2026-03-01T14:00", "2026-03-02T12:00")

        assertNull(proximaEm("2026-03-05T09:00"))
    }

    @Test
    fun reservaEmAndamentoApareceComoAtualAntesDaFutura() = runTest {
        salvarReserva("Bruno", "2026-03-11T14:00", "2026-03-12T12:00")
        salvarReserva("Ana", "2026-03-10T14:00", "2026-03-11T12:00")

        val atual = proximaEm("2026-03-10T20:00")!!

        assertEquals("Ana", atual.nomeDoCliente())
        assertTrue(atual.estaEmAndamento())
    }

    @Test
    fun reservaQueComecaExatamenteAgoraContaComoProxima() = runTest {
        salvarReserva("Ana", "2026-03-10T14:00", "2026-03-11T12:00")

        val proxima = proximaEm("2026-03-10T14:00")!!

        assertEquals("Ana", proxima.nomeDoCliente())
        assertFalse(proxima.estaEmAndamento())
    }

    /** Os extremos do período contam, como na regra de conflito. */
    @Test
    fun reservaContinuaAtualAteOHorarioDaSaida() = runTest {
        salvarReserva("Ana", "2026-03-10T14:00", "2026-03-11T12:00")

        assertTrue(proximaEm("2026-03-11T12:00")!!.estaEmAndamento())
        assertNull(proximaEm("2026-03-11T12:01"))
    }

    /** No app, cancelar uma reserva é excluí-la: não existe status de cancelada. */
    @Test
    fun reservaCanceladaNaoAparece() = runTest {
        val cancelada = salvarReserva("Ana", "2026-03-10T14:00", "2026-03-11T12:00")
        salvarReserva("Bruno", "2026-03-20T14:00", "2026-03-21T12:00")

        reservas.excluir(cancelada)

        assertEquals("Bruno", proximaEm("2026-03-05T09:00")!!.nomeDoCliente())
    }

    @Test
    fun reservaSemClienteNaoAparece() = runTest {
        reservas.salvar(reservaDe(IdDoCliente(99), "2026-03-10T14:00", "2026-03-11T12:00"))
        assertNull(proximaEm("2026-03-05T09:00"))

        salvarReserva("Bruno", "2026-03-20T14:00", "2026-03-21T12:00")
        assertEquals("Bruno", proximaEm("2026-03-05T09:00")!!.nomeDoCliente())
    }

    private suspend fun proximaEm(agora: String): ReservaParaWidget? =
        reservasDoWidget.proximaReservaParaWidget(LocalDateTime.parse(agora))

    private suspend fun salvarReserva(nome: String, entrada: String, saida: String): IdDaReserva {
        val cliente = clientes.salvar(Cliente(IdDoCliente.NOVO, Nome(nome), Telefone("11912345678"), null))
        return reservas.salvar(reservaDe(cliente, entrada, saida))
    }

    private fun reservaDe(cliente: IdDoCliente, entrada: String, saida: String): Reserva {
        val periodo = Periodo(LocalDateTime.parse(entrada), LocalDateTime.parse(saida))
        return Reserva.nova(cliente, periodo, Valor.deReais("300"), null)
    }
}
