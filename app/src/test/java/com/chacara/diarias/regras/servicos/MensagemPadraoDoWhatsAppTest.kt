package com.chacara.diarias.regras.servicos

import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.mensagens.ResultadoDaMensagemPadrao
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class MensagemPadraoDoWhatsAppTest {
    private val mensagem = MensagemPadraoDoWhatsApp(PreferenciaDeMensagemEmMemoria())
    private val textoPadrao =
        "Olá, {nome}! Sua reserva na chácara está confirmada: entrada {entrada}, saída {saida}."
    private val periodo = Periodo(LocalDateTime.of(2026, 3, 6, 14, 0), LocalDateTime.of(2026, 3, 8, 9, 5))
    private val reserva = Reserva.nova(IdDoCliente(1), periodo, Valor.deReais("900"), null)

    @Test
    fun semConfiguracaoDevolveOTextoPadrao() = runTest {
        assertEquals(textoPadrao, mensagem.lerMensagemPadraoDoWhatsApp())
    }

    @Test
    fun salvarELerDevolveOMesmoTexto() = runTest {
        val resultado = mensagem.salvarMensagemPadraoDoWhatsApp(" Oi, {nome}!\nAté {entrada}. ")

        assertEquals(ResultadoDaMensagemPadrao.MensagemSalva, resultado)
        assertEquals(" Oi, {nome}!\nAté {entrada}. ", mensagem.lerMensagemPadraoDoWhatsApp())
    }

    @Test
    fun textoVazioEhRecusadoEMantemOAnterior() = runTest {
        verificarRecusa("")
    }

    @Test
    fun textoSoComEspacosEhRecusadoEMantemOAnterior() = runTest {
        verificarRecusa("  \n\t ")
    }

    @Test
    fun preencheOsTresMarcadoresComOsDadosDaReserva() {
        val esperado = "Olá, Mariana Silva! Sua reserva na chácara está confirmada: " +
            "entrada 06/03/2026 14:00, saída 08/03/2026 09:05."

        assertEquals(esperado, preencher(textoPadrao))
    }

    @Test
    fun marcadorRepetidoEhPreenchidoEmTodasAsPosicoes() {
        assertEquals("Mariana Silva, Mariana Silva", preencher("{nome}, {nome}"))
    }

    @Test
    fun marcadorDesconhecidoFicaComoEsta() {
        assertEquals("Mariana Silva: {tipo} {Nome} {} {", preencher("{nome}: {tipo} {Nome} {} {"))
    }

    @Test
    fun nomeQuePareceMarcadorNaoEhPreenchidoDeNovo() {
        assertEquals("{saida} \$1", preencher("{nome}", clienteChamado("{saida} \$1")))
    }

    private suspend fun verificarRecusa(texto: String) {
        mensagem.salvarMensagemPadraoDoWhatsApp("Texto anterior")

        assertEquals(ResultadoDaMensagemPadrao.TextoVazio, mensagem.salvarMensagemPadraoDoWhatsApp(texto))
        assertEquals("Texto anterior", mensagem.lerMensagemPadraoDoWhatsApp())
    }

    private fun preencher(texto: String, cliente: Cliente = clienteChamado("Mariana Silva")): String =
        mensagem.preencherMensagemPadraoDoWhatsApp(reserva, cliente, texto)

    private fun clienteChamado(nome: String) = Cliente(IdDoCliente(1), Nome(nome), Telefone("11912345678"), null)
}
