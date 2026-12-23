package com.chacara.diarias.dados.repositorios

import android.database.sqlite.SQLiteConstraintException
import com.chacara.diarias.dados.BancoDeDados
import com.chacara.diarias.dados.BancoEmMemoria
import com.chacara.diarias.dados.conversores.ConversorDeCliente
import com.chacara.diarias.dados.conversores.ConversorDeDataBloqueada
import com.chacara.diarias.dados.conversores.ConversorDeMomento
import com.chacara.diarias.dados.conversores.ConversorDeReserva
import com.chacara.diarias.regras.bloqueio.DataBloqueada
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RepositoriosTest {
    private lateinit var banco: BancoDeDados
    private lateinit var clientes: RoomRepositorioDeClientes
    private lateinit var reservas: RoomRepositorioDeReservas
    private lateinit var datasBloqueadas: RoomRepositorioDeDatasBloqueadas

    @Before
    fun preparar() {
        val momento = ConversorDeMomento(ZoneId.of("America/Sao_Paulo"))
        banco = BancoEmMemoria.criar()
        clientes = RoomRepositorioDeClientes(banco.clienteDao(), ConversorDeCliente())
        reservas = RoomRepositorioDeReservas(banco.reservaDao(), ConversorDeReserva(momento))
        datasBloqueadas = RoomRepositorioDeDatasBloqueadas(
            banco.dataBloqueadaDao(), ConversorDeDataBloqueada(momento), momento,
        )
    }

    @After
    fun encerrar() = banco.close()

    private fun cliente(nome: String, id: IdDoCliente = IdDoCliente.NOVO) =
        Cliente(id, Nome(nome), Telefone("11912345678"), null)

    private fun periodo(dia: Int) =
        Periodo(LocalDateTime.of(2026, 1, dia, 14, 0), LocalDateTime.of(2026, 1, dia + 1, 12, 0))

    private fun reservaNova(idDoCliente: IdDoCliente, dia: Int) =
        Reserva.nova(idDoCliente, periodo(dia), Valor.deReais("450.00"), null)

    private fun nomes(grupo: com.chacara.diarias.regras.clientes.Clientes) =
        grupo.map { it.paraExibicao().nome }

    @Test
    fun salvarClienteNovoInsereEDevolveIdGerado() = runBlocking {
        val id = clientes.salvar(cliente("Ana"))

        assertNotEquals(IdDoCliente.NOVO, id)
        assertEquals("Ana", clientes.buscarPorId(id)?.paraExibicao()?.nome)
    }

    @Test
    fun salvarClienteExistenteAtualizaSemCriarOutro() = runBlocking {
        val id = clientes.salvar(cliente("Ana"))

        clientes.salvar(cliente("Ana Paula", id))

        assertEquals(listOf("Ana Paula"), nomes(clientes.observarPorNome("").first()))
    }

    @Test
    fun buscaPorNomeIgnoraMaiusculasEOrdena() = runBlocking {
        listOf("zelia", "MARIA", "Ana Maria").forEach { clientes.salvar(cliente(it)) }

        assertEquals(listOf("Ana Maria", "MARIA"), nomes(clientes.observarPorNome("maria").first()))
    }

    @Test
    fun buscaIgnoraAcentosEMaiusculas() = runBlocking {
        listOf("Érica", "José", "Ângela", "Bruno").forEach { clientes.salvar(cliente(it)) }

        assertEquals(listOf("Érica"), nomes(clientes.observarPorNome("érica").first()))
        assertEquals(listOf("Érica"), nomes(clientes.observarPorNome("erica").first()))
        assertEquals(listOf("José"), nomes(clientes.observarPorNome("jose").first()))
        assertEquals(listOf("Ângela"), nomes(clientes.observarPorNome("ANGELA").first()))
    }

    @Test
    fun ordenaSemConsiderarAcentos() = runBlocking {
        listOf("Bruno", "Ângela", "Zélia").forEach { clientes.salvar(cliente(it)) }

        assertEquals(listOf("Ângela", "Bruno", "Zélia"), nomes(clientes.observarPorNome("").first()))
    }

    @Test
    fun fluxoDeClientesEmiteAposEscrita() = runBlocking {
        val fluxo = clientes.observarPorNome("")
        assertEquals(0, fluxo.first().quantidade())

        clientes.salvar(cliente("Ana"))

        assertEquals(1, fluxo.first().quantidade())
    }

    @Test
    fun buscarClienteInexistenteDevolveNulo() = runBlocking {
        assertNull(clientes.buscarPorId(IdDoCliente(99)))
    }

    @Test
    fun excluirClienteSemReservasRemoveSomenteEle() = runBlocking {
        val ana = clientes.salvar(cliente("Ana"))
        clientes.salvar(cliente("Bruno"))

        clientes.excluir(ana)

        assertEquals(listOf("Bruno"), nomes(clientes.observarPorNome("").first()))
    }

    @Test
    fun bancoRecusaExcluirClienteComReservasSemApagarNada() = runBlocking {
        val ana = clientes.salvar(cliente("Ana"))
        reservas.salvar(reservaNova(ana, 10))

        val resultado = runCatching { clientes.excluir(ana) }

        assertTrue(resultado.exceptionOrNull() is SQLiteConstraintException)
        assertEquals("Ana", clientes.buscarPorId(ana)?.paraExibicao()?.nome)
        assertEquals(1, reservas.listarTodas().quantidade())
    }

    @Test
    fun salvarReservaNovaInsereEExistenteAtualiza() = runBlocking {
        val idDoCliente = clientes.salvar(cliente("Ana"))
        val id = reservas.salvar(reservaNova(idDoCliente, 10))
        assertNotEquals(IdDaReserva.NOVA, id)

        val alterada = reservaNova(idDoCliente, 20).comId(id)
        assertEquals(id, reservas.salvar(alterada))

        assertEquals(1, reservas.listarTodas().quantidade())
        assertEquals(alterada, reservas.buscarPorId(id))
    }

    @Test
    fun observaReservasDoClienteEEmiteAposEscrita() = runBlocking {
        val ana = clientes.salvar(cliente("Ana"))
        val bruno = clientes.salvar(cliente("Bruno"))
        reservas.salvar(reservaNova(ana, 10))
        reservas.salvar(reservaNova(bruno, 15))

        val doCliente = reservas.observarDoCliente(ana)
        assertEquals(1, doCliente.first().quantidade())
        reservas.salvar(reservaNova(ana, 20))

        assertEquals(2, doCliente.first().quantidade())
        assertEquals(3, reservas.observarTodas().first().quantidade())
    }

    @Test
    fun excluirReservaRemove() = runBlocking {
        val ana = clientes.salvar(cliente("Ana"))
        val id = reservas.salvar(reservaNova(ana, 10))

        reservas.excluir(id)

        assertTrue(reservas.listarTodas().estaVazia())
    }

    @Test
    fun reservaDeClienteInexistenteViolaChaveEstrangeira() {
        val resultado = runCatching { runBlocking { reservas.salvar(reservaNova(IdDoCliente(99), 10)) } }

        assertTrue(resultado.exceptionOrNull() is SQLiteConstraintException)
    }

    @Test
    fun bloquearDataDuasVezesMantemUmaSoComNovoMotivo() = runBlocking {
        val data = LocalDate.of(2026, 3, 1)
        datasBloqueadas.bloquear(DataBloqueada(data, "A"))
        datasBloqueadas.bloquear(DataBloqueada(data, "B"))

        val todas = datasBloqueadas.listarTodas().paraExibicao()

        assertEquals(listOf(DataBloqueada(data, "B")), todas)
    }

    @Test
    fun fluxoDeDatasBloqueadasEmiteAposBloquearEDesbloquear() = runBlocking {
        val data = LocalDate.of(2026, 3, 1)
        val fluxo = datasBloqueadas.observarTodas()

        datasBloqueadas.bloquear(DataBloqueada(data, null))
        assertTrue(fluxo.first().contem(data))

        datasBloqueadas.desbloquear(data)
        assertTrue(!fluxo.first().contem(data))
    }
}
