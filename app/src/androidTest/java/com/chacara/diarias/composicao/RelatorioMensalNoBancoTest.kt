package com.chacara.diarias.composicao

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.chacara.diarias.dados.BancoEmMemoria
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.relatorio.ResultadoDoRelatorioMensal
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDateTime
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class RelatorioMensalNoBancoTest {
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val composicao = ComposicaoDoApp(contexto, BancoEmMemoria.criar())

    @After
    fun encerrar() = composicao.bancoDeDados.close()

    @Test
    fun relatorioLeClientesEReservasGravados() = runBlocking {
        salvarReserva("Ana", LocalDateTime.of(2030, 3, 10, 14, 0))
        salvarReserva("Bruno", LocalDateTime.of(2030, 4, 10, 14, 0))

        val resultado = composicao.relatorioMensal.dadosDoRelatorioMensal(mes = 3, ano = 2030)

        val dados = (resultado as ResultadoDoRelatorioMensal.RelatorioGerado).dados
        assertEquals(listOf("Ana"), dados.reservas.map { it.cliente.nome })
        assertEquals(Valor.deReais("100"), dados.totalRecebido)
        assertEquals(Valor.deReais("200"), dados.totalAReceber)
        assertEquals(2, dados.quantidadeDeDiasAlugados)
    }

    private suspend fun salvarReserva(nome: String, entrada: LocalDateTime) {
        val cliente = Cliente(IdDoCliente.NOVO, Nome(nome), Telefone("11912345678"), null)
        val id = composicao.repositorioDeClientes.salvar(cliente)
        val periodo = Periodo(entrada, entrada.plusDays(2))
        composicao.repositorioDeReservas.salvar(Reserva.nova(id, periodo, Valor.deReais("300"), Valor.deReais("100")))
    }
}
