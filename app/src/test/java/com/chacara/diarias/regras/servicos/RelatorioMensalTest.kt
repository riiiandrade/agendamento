package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.DadosDoCliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.relatorio.DadosDoRelatorioMensal
import com.chacara.diarias.regras.relatorio.ReservaDoRelatorio
import com.chacara.diarias.regras.relatorio.ResultadoDoRelatorioMensal
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RelatorioMensalTest {
    private val clientes = RepositorioDeClientesEmMemoria()
    private val reservas = RepositorioDeReservasEmMemoria()
    private val relatorioMensal = RelatorioMensal(clientes, reservas)
    private val relatorioVazio = DadosDoRelatorioMensal(emptyList(), Valor.ZERO, Valor.ZERO, 0)

    @Test
    fun reservaDoMesTrazClientePeriodoEValores() = runTest {
        salvarReserva("Ana", "2026-03-10T14:00", "2026-03-12T12:00", "100")

        val esperada = ReservaDoRelatorio(
            cliente = DadosDoCliente(1, "Ana", "(11) 91234-5678", null),
            entrada = LocalDateTime.of(2026, 3, 10, 14, 0),
            saida = LocalDateTime.of(2026, 3, 12, 12, 0),
            valorTotal = Valor.deReais("300"),
            valorRecebido = Valor.deReais("100"),
            saldoAReceber = Valor.deReais("200"),
            status = StatusDePagamento.PENDENTE,
        )
        assertEquals(listOf(esperada), relatorioDe(3, 2026).reservas)
    }

    @Test
    fun soTrazReservasDoMesEDoAnoEmOrdemDeEntrada() = runTest {
        salvarReserva("Bruno", "2026-03-20T14:00", "2026-03-21T12:00", null)
        salvarReserva("Ana", "2026-03-10T14:00", "2026-03-11T12:00", null)
        salvarReserva("Carla", "2026-04-10T14:00", "2026-04-11T12:00", null)
        salvarReserva("Davi", "2025-03-10T14:00", "2025-03-11T12:00", null)

        assertEquals(listOf("Ana", "Bruno"), relatorioDe(3, 2026).reservas.map { it.cliente.nome })
    }

    @Test
    fun totaisBatemComASomaDasReservas() = runTest {
        salvarReserva("Ana", "2026-03-10T14:00", "2026-03-11T12:00", "100.10")
        salvarReserva("Bruno", "2026-03-20T14:00", "2026-03-21T12:00", "300")

        assertEquals(Valor.deReais("400.10"), relatorioDe(3, 2026).totalRecebido)
        assertEquals(Valor.deReais("199.90"), relatorioDe(3, 2026).totalAReceber)
    }

    @Test
    fun reservaSemInformacaoApareceMasFicaForaDosTotais() = runTest {
        salvarReserva("Ana", "2026-03-10T14:00", "2026-03-11T12:00", "100")
        salvarReserva("Bruno", "2026-03-20T14:00", "2026-03-21T12:00", null)

        val relatorio = relatorioDe(3, 2026)

        val semInformacao = relatorio.reservas.last()
        assertEquals(StatusDePagamento.SEM_INFORMACAO, semInformacao.status)
        assertEquals(null, semInformacao.valorRecebido)
        assertEquals(null, semInformacao.saldoAReceber)
        assertEquals(Valor.deReais("100"), relatorio.totalRecebido)
        assertEquals(Valor.deReais("200"), relatorio.totalAReceber)
    }

    @Test
    fun reservaQueAtravessaMesesApareceSoNoMesDaEntrada() = runTest {
        salvarReserva("Ana", "2026-01-30T14:00", "2026-02-02T12:00", "100")

        assertEquals(1, relatorioDe(1, 2026).reservas.size)
        assertEquals(3, relatorioDe(1, 2026).quantidadeDeDiasAlugados)
        assertEquals(relatorioVazio, relatorioDe(2, 2026))
    }

    @Test
    fun diasAlugadosContamPernoitesEUsoNoMesmoDiaComoUm() = runTest {
        salvarReserva("Ana", "2026-03-10T14:00", "2026-03-12T12:00", null)
        salvarReserva("Bruno", "2026-03-20T09:00", "2026-03-20T18:00", null)

        assertEquals(3, relatorioDe(3, 2026).quantidadeDeDiasAlugados)
    }

    @Test
    fun duasReservasNoMesmoDiaContamUmDiaAlugado() = runTest {
        salvarReserva("Ana", "2026-03-10T08:00", "2026-03-10T12:00", null)
        salvarReserva("Bruno", "2026-03-10T14:00", "2026-03-10T18:00", null)

        assertEquals(1, relatorioDe(3, 2026).quantidadeDeDiasAlugados)
    }

    @Test
    fun mesSemReservasDevolveListaVaziaETotaisZerados() = runTest {
        assertEquals(relatorioVazio, relatorioDe(3, 2026))
    }

    @Test
    fun mesInvalidoDevolveErro() = runTest {
        listOf(13, 0, -1).forEach { mes ->
            assertEquals(ResultadoDoRelatorioMensal.MesInvalido, relatorioMensal.dadosDoRelatorioMensal(mes, 2026))
        }
    }

    private suspend fun relatorioDe(mes: Int, ano: Int): DadosDoRelatorioMensal {
        val resultado = relatorioMensal.dadosDoRelatorioMensal(mes, ano)
        return (resultado as ResultadoDoRelatorioMensal.RelatorioGerado).dados
    }

    private suspend fun salvarReserva(nome: String, entrada: String, saida: String, recebido: String?) {
        val cliente = clientes.salvar(Cliente(IdDoCliente.NOVO, Nome(nome), Telefone("11912345678"), null))
        val periodo = Periodo(LocalDateTime.parse(entrada), LocalDateTime.parse(saida))
        reservas.salvar(Reserva.nova(cliente, periodo, Valor.deReais("300"), recebido?.let { Valor.deReais(it) }))
    }
}
