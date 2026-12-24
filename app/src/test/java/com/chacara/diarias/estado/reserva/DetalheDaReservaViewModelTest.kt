package com.chacara.diarias.estado.reserva

import com.chacara.diarias.estado.RegraDeDispatcherPrincipal
import com.chacara.diarias.regras.clientes.Cliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.clientes.Nome
import com.chacara.diarias.regras.clientes.Telefone
import com.chacara.diarias.regras.pagamento.StatusDePagamento
import com.chacara.diarias.regras.reservas.Reserva
import com.chacara.diarias.regras.servicos.AgendadorDeLembretesEmMemoria
import com.chacara.diarias.regras.servicos.AgendamentoDeReservas
import com.chacara.diarias.regras.servicos.LembretesDeReservas
import com.chacara.diarias.regras.servicos.PreferenciaDeAntecedenciaEmMemoria
import com.chacara.diarias.regras.servicos.PreferenciaDeTabelaEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeClientesEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeDatasBloqueadasEmMemoria
import com.chacara.diarias.regras.servicos.RepositorioDeReservasEmMemoria
import com.chacara.diarias.regras.servicos.SugestaoDePreco
import com.chacara.diarias.regras.valores.Periodo
import com.chacara.diarias.regras.valores.Valor
import java.time.Clock
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetalheDaReservaViewModelTest {
    @get:Rule
    val regraDeDispatcher = RegraDeDispatcherPrincipal()

    private val relogio = Clock.fixed(Instant.parse("2027-01-01T10:00:00Z"), ZoneOffset.UTC)

    @Test
    fun registraPagamentoEExcluiReserva() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("11987654321"), null),
        )
        val periodo = Periodo(LocalDateTime.of(2027, 1, 23, 14, 0), LocalDateTime.of(2027, 1, 24, 12, 0))
        val idReserva = repositorioDeReservas.salvar(
            Reserva.nova(idCliente, periodo, Valor.deReais("450"), Valor.deReais("200")),
        )
        val agendamento = AgendamentoDeReservas(
            repositorioDeReservas,
            RepositorioDeDatasBloqueadasEmMemoria(),
            SugestaoDePreco(PreferenciaDeTabelaEmMemoria()),
            LembretesDeReservas(
                repositorioDeClientes,
                PreferenciaDeAntecedenciaEmMemoria(),
                AgendadorDeLembretesEmMemoria(),
                relogio,
            ),
        )

        val viewModel = DetalheDaReservaViewModel(idReserva, repositorioDeReservas, repositorioDeClientes, agendamento)
        advanceUntilIdle()

        assertEquals(StatusDePagamento.PENDENTE, viewModel.estado.value.reserva?.status)
        assertEquals("Mariana Silva", viewModel.estado.value.cliente?.nome)

        viewModel.abrirRegistroDePagamento()
        viewModel.atualizarValorDoPagamento("250,00")
        viewModel.confirmarPagamento()
        advanceUntilIdle()

        assertEquals(StatusDePagamento.PAGO, viewModel.estado.value.reserva?.status)

        viewModel.excluir()
        advanceUntilIdle()

        assertTrue(viewModel.estado.value.excluida)
        assertEquals(0, repositorioDeReservas.listarTodas().quantidade())
    }

    @Test
    fun preencheMensagemEEnviaNoWhatsAppOuMostraErroQuandoNaoAbre() = runTest {
        val repositorioDeClientes = RepositorioDeClientesEmMemoria()
        val repositorioDeReservas = RepositorioDeReservasEmMemoria()
        val idCliente = repositorioDeClientes.salvar(
            Cliente(IdDoCliente.NOVO, Nome("Mariana Silva"), Telefone("11987654321"), null),
        )
        val periodo = Periodo(LocalDateTime.of(2027, 1, 23, 14, 0), LocalDateTime.of(2027, 1, 24, 12, 0))
        val idReserva = repositorioDeReservas.salvar(
            Reserva.nova(idCliente, periodo, Valor.deReais("450"), null),
        )
        val agendamento = AgendamentoDeReservas(
            repositorioDeReservas,
            RepositorioDeDatasBloqueadasEmMemoria(),
            SugestaoDePreco(PreferenciaDeTabelaEmMemoria()),
            LembretesDeReservas(
                repositorioDeClientes,
                PreferenciaDeAntecedenciaEmMemoria(),
                AgendadorDeLembretesEmMemoria(),
                relogio,
            ),
        )
        var linkAberto: String? = null
        var deveAbrir = true
        val viewModel = DetalheDaReservaViewModel(
            idDaReserva = idReserva,
            repositorioDeReservas = repositorioDeReservas,
            repositorioDeClientes = repositorioDeClientes,
            agendamento = agendamento,
            acaoDeLerMensagemWhatsApp = { "Olá {nome}" },
            acaoDePreencherMensagemWhatsApp = { _, cliente, modelo ->
                modelo.replace("{nome}", cliente.nome().emTexto())
            },
            acaoDeAbrirWhatsApp = { telefone, texto ->
                linkAberto = montarLinkDoWhatsApp(telefone, texto)
                deveAbrir
            },
        )
        advanceUntilIdle()

        viewModel.enviarMensagemNoWhatsApp()
        advanceUntilIdle()
        assertEquals("https://wa.me/5511987654321?text=Ol%C3%A1%20Mariana%20Silva", linkAberto)
        assertEquals(null, viewModel.estado.value.erroWhatsApp)

        deveAbrir = false
        viewModel.enviarMensagemNoWhatsApp()
        advanceUntilIdle()
        assertEquals("Não foi possível abrir o WhatsApp.", viewModel.estado.value.erroWhatsApp)
    }
}
