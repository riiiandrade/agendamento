package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.lembretes.HorasAntes
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgendamentoDeReservasTest {
    private val clientes = RepositorioDeClientesEmMemoria()
    private val reservas = RepositorioDeReservasEmMemoria()
    private val datas = RepositorioDeDatasBloqueadasEmMemoria()
    private val tabela = PreferenciaDeTabelaEmMemoria()
    private val antecedencia = PreferenciaDeAntecedenciaEmMemoria()
    private val agendador = AgendadorDeLembretesEmMemoria()
    private val relogio = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC)
    private val lembretes = LembretesDeReservas(clientes, antecedencia, agendador, relogio)
    private val agendamento = AgendamentoDeReservas(reservas, datas, SugestaoDePreco(tabela), lembretes)

    private fun periodo(entrada: String, saida: String) =
        Periodo(LocalDateTime.parse(entrada), LocalDateTime.parse(saida))

    private suspend fun clienteCadastrado(): IdDoCliente =
        clientes.salvar(Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("11987654321"), null))

    private fun nova(idDoCliente: IdDoCliente, entrada: String, saida: String, recebido: Valor? = null) =
        Reserva.nova(idDoCliente, periodo(entrada, saida), Valor.deReais("300"), recebido)

    @Test
    fun sugereValorPelaTabela() = runTest {
        val valor = agendamento.sugerirValor(periodo("2026-01-23T14:00", "2026-01-26T12:00"))
        assertEquals(Valor.deReais("500"), valor)
    }

    @Test
    fun salvaNovaReservaEAgendaLembrete() = runTest {
        val cliente = clienteCadastrado()
        val resultado = agendamento.salvar(nova(cliente, "2026-01-23T14:00", "2026-01-24T12:00"))
        val salva = resultado as ResultadoDoAgendamento.Salva
        assertNotNull(reservas.buscarPorId(salva.id))
        val lembrete = agendador.agendados.getValue(salva.id.valor)
        assertEquals("Mariana Silva entra hoje às 14:00", lembrete.texto)
        assertEquals(LocalDateTime.parse("2026-01-23T08:00"), lembrete.horario)
    }

    @Test
    fun naoAgendaLembreteQueJaPassou() = runTest {
        val cliente = clienteCadastrado()
        agendamento.salvar(nova(cliente, "2025-12-30T14:00", "2025-12-31T12:00"))
        assertTrue(agendador.agendados.isEmpty())
    }

    @Test
    fun recusaReservaEmConflito() = runTest {
        val cliente = clienteCadastrado()
        agendamento.salvar(nova(cliente, "2026-01-23T14:00", "2026-01-25T12:00"))
        val resultado = agendamento.salvar(nova(cliente, "2026-01-24T14:00", "2026-01-26T12:00"))
        assertEquals(ResultadoDoAgendamento.Recusada(ResultadoDaValidacao.ConflitoComReserva), resultado)
        assertEquals(1, reservas.listarTodas().quantidade())
    }

    @Test
    fun recusaReservaEncostada() = runTest {
        val cliente = clienteCadastrado()
        agendamento.salvar(nova(cliente, "2026-01-23T14:00", "2026-01-25T12:00"))
        val resultado = agendamento.salvar(nova(cliente, "2026-01-25T12:00", "2026-01-26T12:00"))
        assertEquals(ResultadoDoAgendamento.Recusada(ResultadoDaValidacao.ConflitoComReserva), resultado)
    }

    @Test
    fun recusaReservaEmDiaBloqueado() = runTest {
        val cliente = clienteCadastrado()
        datas.bloquear(DataBloqueada(LocalDate.of(2026, 1, 24), "Manutenção"))
        val resultado = agendamento.salvar(nova(cliente, "2026-01-23T14:00", "2026-01-25T12:00"))
        assertEquals(ResultadoDoAgendamento.Recusada(ResultadoDaValidacao.DiaBloqueado), resultado)
    }

    @Test
    fun editaReservaIgnorandoAPropriaEAtualizaLembrete() = runTest {
        val cliente = clienteCadastrado()
        val salva = agendamento.salvar(nova(cliente, "2026-01-23T14:00", "2026-01-25T12:00"))
        val id = (salva as ResultadoDoAgendamento.Salva).id
        val editada = Reserva(
            id,
            cliente,
            periodo("2026-01-23T16:00", "2026-01-26T12:00"),
            com.chacara.diarias.regras.pagamento.Pagamento(Valor.deReais("300"), null),
        )
        val resultado = agendamento.salvar(editada)
        assertEquals(ResultadoDoAgendamento.Salva(id), resultado)
        assertEquals(1, reservas.listarTodas().quantidade())
        assertEquals("Mariana Silva entra hoje às 16:00", agendador.agendados.getValue(id.valor).texto)
    }

    @Test
    fun editarReservaInexistenteRetornaInexistente() = runTest {
        val cliente = clienteCadastrado()
        val fantasma = nova(cliente, "2026-01-23T14:00", "2026-01-25T12:00").comId(IdDaReserva(42))
        assertEquals(ResultadoDoAgendamento.ReservaInexistente, agendamento.salvar(fantasma))
    }

    @Test
    fun excluiReservaECancelaLembrete() = runTest {
        val cliente = clienteCadastrado()
        val salva = agendamento.salvar(nova(cliente, "2026-01-23T14:00", "2026-01-25T12:00"))
        val id = (salva as ResultadoDoAgendamento.Salva).id
        agendamento.excluir(id)
        assertNull(reservas.buscarPorId(id))
        assertTrue(agendador.agendados.isEmpty())
    }

    @Test
    fun registraPagamento() = runTest {
        val cliente = clienteCadastrado()
        val salva = agendamento.salvar(nova(cliente, "2026-01-23T14:00", "2026-01-25T12:00"))
        val id = (salva as ResultadoDoAgendamento.Salva).id
        agendamento.registrarPagamento(id, Valor.deReais("300"))
        assertEquals(StatusDePagamento.PAGO, reservas.buscarPorId(id)!!.status())
    }

    @Test
    fun registrarPagamentoEmReservaInexistente() = runTest {
        val resultado = agendamento.registrarPagamento(IdDaReserva(5), Valor.deReais("10"))
        assertEquals(ResultadoDoAgendamento.ReservaInexistente, resultado)
    }

    @Test
    fun reagendaTodosOsLembretesQuandoAAntecedenciaMuda() = runTest {
        val cliente = clienteCadastrado()
        val salva = agendamento.salvar(nova(cliente, "2026-01-23T14:00", "2026-01-25T12:00"))
        val id = (salva as ResultadoDoAgendamento.Salva).id
        antecedencia.salvar(HorasAntes(2))
        agendamento.reagendarLembretes()
        val lembrete = agendador.agendados.getValue(id.valor)
        assertEquals(LocalDateTime.parse("2026-01-23T12:00"), lembrete.horario)
    }
}
