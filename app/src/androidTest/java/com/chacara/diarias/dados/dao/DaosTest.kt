package com.chacara.diarias.dados.dao

import android.database.sqlite.SQLiteConstraintException
import com.chacara.diarias.dados.BancoDeDados
import com.chacara.diarias.dados.BancoEmMemoria
import com.chacara.diarias.dados.entidades.ClienteEntidade
import com.chacara.diarias.dados.entidades.DataBloqueadaEntidade
import com.chacara.diarias.dados.entidades.ReservaEntidade
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class DaosTest {
    private lateinit var banco: BancoDeDados

    @Before
    fun preparar() {
        banco = BancoEmMemoria.criar()
    }

    @After
    fun encerrar() = banco.close()

    private fun cliente(nome: String) = ClienteEntidade(0, nome, "11912345678", null, nome.lowercase())

    private fun reserva(clienteId: Long, entrada: Long) = ReservaEntidade(0, clienteId, entrada, entrada + 1000, 100, null)

    @Test
    fun insereEBuscaClientePorId() = runBlocking {
        val id = banco.clienteDao().inserir(cliente("Ana"))

        assertEquals("Ana", banco.clienteDao().buscarPorId(id)?.nome)
        assertNull(banco.clienteDao().buscarPorId(id + 1))
    }

    @Test
    fun buscaPorNomeIgnoraMaiusculasEOrdena() = runBlocking {
        listOf("zelia", "MARIA", "Ana Maria", "Bruno").forEach { banco.clienteDao().inserir(cliente(it)) }

        val nomes = banco.clienteDao().observarPorNome("maria").first().map { it.nome }

        assertEquals(listOf("Ana Maria", "MARIA"), nomes)
    }

    @Test
    fun termoVazioDevolveTodosOrdenadosSemDiferenciarMaiusculas() = runBlocking {
        listOf("zelia", "Bruno", "ana").forEach { banco.clienteDao().inserir(cliente(it)) }

        val nomes = banco.clienteDao().observarPorNome("").first().map { it.nome }

        assertEquals(listOf("ana", "Bruno", "zelia"), nomes)
    }

    @Test
    fun atualizaCliente() = runBlocking {
        val id = banco.clienteDao().inserir(cliente("Ana"))

        banco.clienteDao().atualizar(cliente("Ana Paula").copy(id = id))

        assertEquals("Ana Paula", banco.clienteDao().buscarPorId(id)?.nome)
    }

    @Test
    fun listaReservasOrdenadasPorEntradaEFiltraPorCliente() = runBlocking {
        val ana = banco.clienteDao().inserir(cliente("Ana"))
        val bruno = banco.clienteDao().inserir(cliente("Bruno"))
        banco.reservaDao().inserir(reserva(ana, 5000))
        banco.reservaDao().inserir(reserva(bruno, 1000))

        assertEquals(listOf(1000L, 5000L), banco.reservaDao().listarTodas().map { it.dataHoraEntrada })
        assertEquals(listOf(5000L), banco.reservaDao().observarDoCliente(ana).first().map { it.dataHoraEntrada })
    }

    @Test
    fun excluiReserva() = runBlocking {
        val ana = banco.clienteDao().inserir(cliente("Ana"))
        val id = banco.reservaDao().inserir(reserva(ana, 1000))

        banco.reservaDao().excluir(id)

        assertNull(banco.reservaDao().buscarPorId(id))
    }

    @Test(expected = SQLiteConstraintException::class)
    fun reservaComClienteInexistenteFalha(): Unit = runBlocking {
        banco.reservaDao().inserir(reserva(99, 1000))
        Unit
    }

    @Test
    fun bloquearMesmaDataSubstituiMotivo() = runBlocking {
        banco.dataBloqueadaDao().bloquear(DataBloqueadaEntidade(0, 20000, "A"))
        banco.dataBloqueadaDao().bloquear(DataBloqueadaEntidade(0, 20000, "B"))

        val todas = banco.dataBloqueadaDao().listarTodas()

        assertEquals(listOf("B"), todas.map { it.motivo })
    }

    @Test
    fun desbloqueiaPelaData() = runBlocking {
        banco.dataBloqueadaDao().bloquear(DataBloqueadaEntidade(0, 20000, null))

        banco.dataBloqueadaDao().desbloquear(20000)

        assertEquals(0, banco.dataBloqueadaDao().listarTodas().size)
    }
}
