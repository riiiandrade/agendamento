package com.chacara.diarias.telas.componentes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.chacara.diarias.estado.calendario.EstadoDoCalendario
import com.chacara.diarias.estado.clientes.EstadoDaListaDeClientes
import com.chacara.diarias.estado.clientes.EstadoDoCadastroDeCliente
import com.chacara.diarias.estado.configuracoes.EstadoDasConfiguracoes
import com.chacara.diarias.estado.reserva.EstadoDoFormularioDeReserva
import com.chacara.diarias.estado.resumo.EstadoDoResumoFinanceiro
import com.chacara.diarias.telas.calendario.TelaDoCalendario
import com.chacara.diarias.telas.clientes.TelaDeCadastroDeCliente
import com.chacara.diarias.telas.clientes.TelaDeListaDeClientes
import com.chacara.diarias.telas.configuracoes.AcoesDasConfiguracoes
import com.chacara.diarias.telas.configuracoes.TelaDeConfiguracoes
import com.chacara.diarias.telas.reserva.AcoesDoFormularioDeReserva
import com.chacara.diarias.telas.reserva.TelaDoFormularioDeReserva
import com.chacara.diarias.telas.resumo.TelaDoResumoFinanceiro
import com.chacara.diarias.telas.tema.AgendamentoTheme
import com.chacara.diarias.telas.tema.PaletaClara
import com.chacara.diarias.telas.tema.PaletaEscura
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BarraSuperiorDeTelaTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun barraSuperiorUsaFundoETextoDoAppNosTemasClaroEEscuro() {
        val estiloClaro = estiloDaBarraSuperior(PaletaClara)
        assertEquals(PaletaClara.fundoTela, estiloClaro.fundo)
        assertEquals(PaletaClara.textoPrincipal, estiloClaro.conteudo)

        val estiloEscuro = estiloDaBarraSuperior(PaletaEscura)
        assertEquals(PaletaEscura.fundoTela, estiloEscuro.fundo)
        assertEquals(PaletaEscura.textoPrincipal, estiloEscuro.conteudo)
    }

    @Test
    fun exibeBarraSuperiorNoCalendario() {
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                TelaDoCalendario(
                    estado = EstadoDoCalendario(mesAtual = YearMonth.of(2027, 1)),
                    aoVoltarMes = {},
                    aoAvancarMes = {},
                    aoSelecionarDia = {},
                    aoNovaReserva = {},
                    aoBloquearDatas = {},
                )
            }
        }

        regraCompose.onNodeWithText("Janeiro 2027").assertIsDisplayed()
        regraCompose.onNodeWithContentDescription("Logo do app").assertIsDisplayed()
    }

    @Test
    fun exibeBarraSuperiorEmClientesFinanceiroEConfiguracoes() {
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                TelaDeListaDeClientes(
                    estado = EstadoDaListaDeClientes(),
                    aoAtualizarBusca = {},
                    aoSelecionarCliente = {},
                    aoNovoCliente = {},
                )
            }
        }
        regraCompose.onNodeWithText("Clientes").assertIsDisplayed()
        regraCompose.onNodeWithContentDescription("Logo do app").assertIsDisplayed()
    }

    @Test
    fun exibeBarraSuperiorNoResumoFinanceiro() {
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                TelaDoResumoFinanceiro(
                    estado = EstadoDoResumoFinanceiro(mesAtual = YearMonth.of(2027, 1)),
                    aoVoltarMes = {},
                    aoAvancarMes = {},
                    aoAbrirReserva = {},
                )
            }
        }
        regraCompose.onNodeWithText("Resumo financeiro").assertIsDisplayed()
        regraCompose.onNodeWithContentDescription("Logo do app").assertIsDisplayed()
    }

    @Test
    fun exibeBarraSuperiorEmConfiguracoes() {
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                TelaDeConfiguracoes(
                    estado = EstadoDasConfiguracoes(),
                    acoes = AcoesDasConfiguracoes(
                        aoSelecionarNoDiaDaEntrada = {},
                        aoSalvarHorasAntes = {},
                        aoAlternarBloqueioAoAbrir = {},
                        aoAtualizarValorDiaDeSemana = {},
                        aoAtualizarValorFimDeSemana = {},
                        aoSalvarTabelaDePrecos = {},
                        aoExportarBackup = {},
                    ),
                )
            }
        }
        regraCompose.onNodeWithText("Configurações").assertIsDisplayed()
        regraCompose.onNodeWithContentDescription("Logo do app").assertIsDisplayed()
    }

    @Test
    fun exibeLogoNoTopoDosFormulariosDeReservaECliente() {
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                TelaDoFormularioDeReserva(
                    estado = EstadoDoFormularioDeReserva(),
                    acoes = AcoesDoFormularioDeReserva(
                        aoAtualizarBuscaDeCliente = {},
                        aoSelecionarCliente = {},
                        aoCadastrarNovoCliente = {},
                        aoAtualizarEntrada = { _, _ -> },
                        aoAtualizarSaida = { _, _ -> },
                        aoAtualizarValorTotal = {},
                        aoRestaurarCalculoAutomatico = {},
                        aoAtualizarValorRecebido = {},
                        aoSalvar = {},
                        aoCancelar = {},
                    ),
                )
            }
        }
        regraCompose.onNodeWithContentDescription("Logo do app").assertIsDisplayed()
    }

    @Test
    fun exibeLogoNoTopoDoFormularioDeCliente() {
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                TelaDeCadastroDeCliente(
                    estado = EstadoDoCadastroDeCliente(),
                    aoAtualizarNome = {},
                    aoAtualizarTelefone = {},
                    aoAtualizarCpf = {},
                    aoSalvar = {},
                    aoCancelar = {},
                )
            }
        }
        regraCompose.onNodeWithContentDescription("Logo do app").assertIsDisplayed()
    }

    @Test
    fun logoNoCalendarioFicaNaMesmaPosicaoDasOutrasAbasESetasFicamJuntoAoMes() {
        var exibirCalendario by mutableStateOf(false)

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                if (exibirCalendario) {
                    TelaDoCalendario(
                        estado = EstadoDoCalendario(mesAtual = YearMonth.of(2027, 1)),
                        aoVoltarMes = {},
                        aoAvancarMes = {},
                        aoSelecionarDia = {},
                        aoNovaReserva = {},
                        aoBloquearDatas = {},
                    )
                } else {
                    TelaDeListaDeClientes(
                        estado = EstadoDaListaDeClientes(),
                        aoAtualizarBusca = {},
                        aoSelecionarCliente = {},
                        aoNovoCliente = {},
                    )
                }
            }
        }

        val logoEmClientes = regraCompose
            .onNodeWithContentDescription("Logo do app")
            .getUnclippedBoundsInRoot()

        regraCompose.runOnIdle { exibirCalendario = true }

        val logoNoCalendario = regraCompose
            .onNodeWithContentDescription("Logo do app")
            .getUnclippedBoundsInRoot()
        assertEquals(logoEmClientes.left, logoNoCalendario.left)
        assertEquals(logoEmClientes.top, logoNoCalendario.top)

        val setaAnterior = regraCompose
            .onNodeWithContentDescription("Mês anterior")
            .getUnclippedBoundsInRoot()
        val tituloMes = regraCompose
            .onNodeWithText("Janeiro 2027")
            .getUnclippedBoundsInRoot()
        val setaProxima = regraCompose
            .onNodeWithContentDescription("Próximo mês")
            .getUnclippedBoundsInRoot()

        assertTrue(setaAnterior.right <= tituloMes.left)
        assertTrue(tituloMes.right <= setaProxima.left)
        assertTrue((tituloMes.left - setaAnterior.right) <= 16.dp)
        assertTrue((setaProxima.left - tituloMes.right) <= 16.dp)
    }
}
