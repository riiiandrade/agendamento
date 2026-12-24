package com.chacara.diarias.widget

import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.servicos.ReservasDoWidget
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.io.File
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetProximaReservaUnitTest {

    @Test
    fun exibeNomeEPeriodoParaReservaFuturaNosDoisFormatos() = runTest {
        val clientes = RepositorioDeClientesEmMemoria()
        val reservas = RepositorioDeReservasEmMemoria()
        val idCliente = clientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Ricardo Silva"), Telefone("49999990001"), null),
        )
        val periodo = Periodo(
            LocalDateTime.of(2026, 12, 24, 14, 0),
            LocalDateTime.of(2026, 12, 25, 12, 0),
        )
        reservas.salvar(Reserva.nova(idCliente, periodo, Valor.deReais("500"), null))
        val servico = ReservasDoWidget(clientes, reservas)
        val agora = LocalDateTime.of(2026, 12, 24, 10, 0)

        val estado = MontadorDoWidgetProximaReserva.carregar(servico::proximaReservaParaWidget, agora)

        assertEquals("Próxima reserva", estado.titulo)
        assertEquals("Ricardo Silva", estado.textoPrincipal)
        assertEquals("24/12 às 14:00 até 25/12 às 12:00", estado.periodoUmaLinha)
        assertEquals("24/12 às 14:00\naté 25/12 às 12:00", estado.periodoDuasLinhas)
        assertTrue(estado.possuiReserva)
    }

    @Test
    fun exibeEmAndamentoQuandoReservaEstaEmCurso() = runTest {
        val clientes = RepositorioDeClientesEmMemoria()
        val reservas = RepositorioDeReservasEmMemoria()
        val idCliente = clientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("49999990002"), null),
        )
        val periodo = Periodo(
            LocalDateTime.of(2026, 12, 24, 14, 0),
            LocalDateTime.of(2026, 12, 25, 12, 0),
        )
        reservas.salvar(Reserva.nova(idCliente, periodo, Valor.deReais("500"), null))
        val servico = ReservasDoWidget(clientes, reservas)
        val agora = LocalDateTime.of(2026, 12, 24, 18, 0)

        val estado = MontadorDoWidgetProximaReserva.carregar(servico::proximaReservaParaWidget, agora)

        assertEquals("Em andamento", estado.titulo)
        assertEquals("Mariana Silva", estado.textoPrincipal)
        assertEquals("24/12 às 14:00 até 25/12 às 12:00", estado.periodoUmaLinha)
        assertEquals("24/12 às 14:00\naté 25/12 às 12:00", estado.periodoDuasLinhas)
        assertTrue(estado.possuiReserva)
    }

    @Test
    fun exibeNenhumaReservaProximaSemPeriodoQuandoNaoHaDados() = runTest {
        val servico = ReservasDoWidget(
            RepositorioDeClientesEmMemoria(),
            RepositorioDeReservasEmMemoria(),
        )
        val agora = LocalDateTime.of(2026, 12, 24, 10, 0)

        val estado = MontadorDoWidgetProximaReserva.carregar(servico::proximaReservaParaWidget, agora)

        assertEquals("Próxima reserva", estado.titulo)
        assertEquals("Nenhuma reserva próxima", estado.textoPrincipal)
        assertNull(estado.periodoUmaLinha)
        assertNull(estado.periodoDuasLinhas)
        assertFalse(estado.possuiReserva)
    }

    @Test
    fun exibeNenhumaReservaProximaSemQuebrarQuandoFuncaoLancaErro() = runTest {
        val estado = MontadorDoWidgetProximaReserva.carregar(
            buscarProximaReserva = { throw IllegalStateException("erro simulado") },
            agora = LocalDateTime.of(2026, 12, 24, 10, 0),
        )

        assertEquals("Próxima reserva", estado.titulo)
        assertEquals("Nenhuma reserva próxima", estado.textoPrincipal)
        assertNull(estado.periodoUmaLinha)
        assertNull(estado.periodoDuasLinhas)
        assertFalse(estado.possuiReserva)
    }

    @Test
    fun recursosDosWidgetsConfiguramTemasETamanhosEAtualizacaoHoraria() {
        val pastaRecursos = File("src/main/res")
        val coresClaras = File(pastaRecursos, "values/colors.xml").readText()
        val coresEscuras = File(pastaRecursos, "values-night/colors.xml").readText()
        val infoRetangular = File(pastaRecursos, "xml/appwidget_proxima_reserva_retangular.xml").readText()
        val infoQuadrado = File(pastaRecursos, "xml/appwidget_proxima_reserva_quadrado.xml").readText()

        assertTrue(coresClaras.contains("widget_fundo"))
        assertTrue(coresEscuras.contains("#FF07131D"))
        assertTrue(infoRetangular.contains("updatePeriodMillis=\"3600000\""))
        assertTrue(infoRetangular.contains("targetCellWidth=\"2\""))
        assertTrue(infoRetangular.contains("targetCellHeight=\"1\""))
        assertTrue(infoQuadrado.contains("updatePeriodMillis=\"3600000\""))
        assertTrue(infoQuadrado.contains("targetCellWidth=\"2\""))
        assertTrue(infoQuadrado.contains("targetCellHeight=\"2\""))
    }
}
