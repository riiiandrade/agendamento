package com.chacara.diarias.composicao

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.chacara.diarias.dados.BancoEmMemoria
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.historico.ResultadoDoHistorico
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoricoDeReservasNoBancoTest {
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val composicao = ComposicaoDoApp(contexto, BancoEmMemoria.criar())

    @After
    fun encerrar() = composicao.bancoDeDados.close()

    @Test
    fun historicoLeAsReservasGravadasDoCliente() = runBlocking {
        val ana = salvarClienteComReservas("Ana", listOf(10, 20))
        salvarClienteComReservas("Bruno", listOf(25))

        val resultado = composicao.historicoDeReservas.historicoDoCliente(ana)

        val historico = (resultado as ResultadoDoHistorico.HistoricoEncontrado).historico
        assertEquals(listOf(20, 10), historico.reservas.map { it.entrada.dayOfMonth })
        assertEquals(Valor.deReais("200"), historico.totalPago)
        assertEquals(Valor.deReais("400"), historico.totalEmAberto)
    }

    private suspend fun salvarClienteComReservas(nome: String, dias: List<Int>): IdDoCliente {
        val id = composicao.repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome(nome), Telefone("11912345678"), null),
        )
        dias.forEach { composicao.repositorioDeReservas.salvar(reservaDe(id, it)) }
        return id
    }

    private fun reservaDe(cliente: IdDoCliente, dia: Int): Reserva {
        val entrada = LocalDateTime.of(2030, 3, dia, 14, 0)
        return Reserva.nova(cliente, Periodo(entrada, entrada.plusDays(1)), Valor.deReais("300"), Valor.deReais("100"))
    }
}
