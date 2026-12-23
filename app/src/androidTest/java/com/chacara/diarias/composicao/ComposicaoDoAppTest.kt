package com.chacara.diarias.composicao

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.chacara.diarias.dados.BancoEmMemoria
import com.chacara.diarias.lembretes.PendingIntentDoLembrete
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.ResultadoDoCadastro
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.reservas.ResultadoDaValidacao
import com.chacara.diarias.regras.servicos.ResultadoDoAgendamento
import com.chacara.diarias.regras.servicos.SituacaoDoDia
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ComposicaoDoAppTest {
    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val zona = ZoneId.of("America/Sao_Paulo")
    private val relogio = Clock.fixed(Instant.parse("2030-01-10T15:00:00Z"), zona)
    private val nomeDasPreferencias = "preferencias_do_teste_de_composicao"
    private val periodo = Periodo(LocalDateTime.of(2030, 3, 8, 14, 0), LocalDateTime.of(2030, 3, 10, 12, 0))
    private lateinit var composicao: ComposicaoDoApp
    private var idDaReserva = 0L

    @Before
    fun preparar() {
        val preferencias = contexto.getSharedPreferences(nomeDasPreferencias, Context.MODE_PRIVATE)
        preferencias.edit().clear().commit()
        composicao = ComposicaoDoApp(contexto, BancoEmMemoria.criar(), preferencias, zona, relogio)
    }

    @After
    fun encerrar() = runBlocking {
        composicao.agendadorDeLembretes.cancelar(IdDaReserva(idDaReserva))
        composicao.bancoDeDados.close()
    }

    @Test
    fun criaTodosOsServicos() {
        assertNotNull(composicao.cadastroDeClientes)
        assertNotNull(composicao.agendamentoDeReservas)
        assertNotNull(composicao.bloqueioDeDatas)
        assertNotNull(composicao.calendarioDoMes)
        assertNotNull(composicao.resumoFinanceiro)
        assertNotNull(composicao.exportadorDeBackup)
        assertNotNull(composicao.sessaoDeAcesso)
    }

    @Test
    fun politicaDeAcessoSegueAPreferenciaPadraoAtivada() = runBlocking {
        assertTrue(composicao.politicaDeAcesso().precisaAutenticar(autenticadoNaSessao = false))
        assertFalse(composicao.politicaDeAcesso().precisaAutenticar(autenticadoNaSessao = true))
    }

    @Test
    fun politicaDeAcessoAcompanhaAPreferenciaDesativada() = runBlocking {
        composicao.preferenciaDeBloqueioAoAbrir.salvar(false)

        assertFalse(composicao.politicaDeAcesso().precisaAutenticar(autenticadoNaSessao = false))
    }

    @Test
    fun fluxoCadastrarAgendarRecusarConflitoEncostadoELembrete() = runBlocking {
        val idDoCliente = cadastrarCliente()
        val servico = composicao.agendamentoDeReservas

        val id = (servico.salvar(nova(idDoCliente, periodo, null)) as ResultadoDoAgendamento.Salva).id
        idDaReserva = id.valor
        val encostada = Periodo(periodo.saida, periodo.saida.plusDays(1))
        val recusada = servico.salvar(nova(idDoCliente, encostada, null))

        assertEquals(ResultadoDoAgendamento.Recusada(ResultadoDaValidacao.ConflitoComReserva), recusada)
        assertNotNull(PendingIntentDoLembrete.existente(contexto, id.valor))
        assertEquals(1, composicao.cadastroDeClientes.reservasDoCliente(idDoCliente).first().quantidade())
    }

    @Test
    fun excluirReservaCancelaOLembrete() = runBlocking {
        val idDoCliente = cadastrarCliente()
        val id = (composicao.agendamentoDeReservas.salvar(nova(idDoCliente, periodo, null)) as ResultadoDoAgendamento.Salva).id
        idDaReserva = id.valor

        composicao.agendamentoDeReservas.excluir(id)

        assertNull(PendingIntentDoLembrete.existente(contexto, id.valor))
    }

    @Test
    fun dataBloqueadaApareceNoCalendario() = runBlocking {
        val dia = LocalDate.of(2030, 3, 20)

        composicao.bloqueioDeDatas.bloquear(listOf(dia), "Manutenção")

        val dias = composicao.calendarioDoMes.observar(YearMonth.of(2030, 3)).first()
        assertEquals(SituacaoDoDia.BLOQUEADO, dias.situacaoDe(dia))
    }

    @Test
    fun resumoDoMesSomaORecebido() = runBlocking {
        val idDoCliente = cadastrarCliente()
        val salva = composicao.agendamentoDeReservas.salvar(nova(idDoCliente, periodo, Valor.deReais("300.00")))
        idDaReserva = (salva as ResultadoDoAgendamento.Salva).id.valor

        val resumo = composicao.resumoFinanceiro.observar(YearMonth.of(2030, 3)).first()

        assertEquals(Valor.deReais("300.00"), resumo.totalRecebido)
        assertEquals(Valor.deReais("600.00"), resumo.saldoAReceber)
    }

    private suspend fun cadastrarCliente(): IdDoCliente {
        val resultado = composicao.cadastroDeClientes.cadastrar("Mariana Silva", "11912345678", null)
        return (resultado as ResultadoDoCadastro.Cadastrado).id
    }

    private fun nova(idDoCliente: IdDoCliente, periodo: Periodo, recebido: Valor?): Reserva =
        Reserva.nova(idDoCliente, periodo, Valor.deReais("900.00"), recebido)
}
