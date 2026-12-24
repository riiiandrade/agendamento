package com.chacara.diarias.composicao

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.chacara.diarias.dados.BancoEmMemoria
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReservasDoWidgetNoBancoTest {
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val composicao = ComposicaoDoApp(contexto, BancoEmMemoria.criar())
    private val entrada = LocalDateTime.of(2030, 3, 10, 14, 0)

    @After
    fun encerrar() = composicao.bancoDeDados.close()

    @Test
    fun leAReservaGravadaComOClienteEOsHorarios() = runBlocking {
        salvarReservaDaAna()

        val reserva = composicao.reservasDoWidget.proximaReservaParaWidget(entrada.plusHours(1))!!

        assertEquals("Ana", reserva.nomeDoCliente())
        assertEquals(entrada, reserva.entrada())
        assertEquals(entrada.plusDays(1), reserva.saida())
        assertTrue(reserva.estaEmAndamento())
    }

    @Test
    fun bancoSemReservasDevolveVazio() = runBlocking {
        assertNull(composicao.reservasDoWidget.proximaReservaParaWidget(entrada))
    }

    private suspend fun salvarReservaDaAna() {
        val ana = composicao.repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Ana"), Telefone("11912345678"), null),
        )
        val periodo = Periodo(entrada, entrada.plusDays(1))
        composicao.repositorioDeReservas.salvar(Reserva.nova(ana, periodo, Valor.deReais("300"), null))
    }
}
