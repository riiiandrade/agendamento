package com.chacara.diarias.telas.componentes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.chacara.diarias.estado.calendario.EstadoDoCalendario
import com.chacara.diarias.estado.clientes.EstadoDaListaDeClientes
import com.chacara.diarias.estado.configuracoes.EstadoDasConfiguracoes
import com.chacara.diarias.estado.resumo.EstadoDoResumoFinanceiro
import com.chacara.diarias.telas.calendario.TelaDoCalendario
import com.chacara.diarias.telas.clientes.TelaDeListaDeClientes
import com.chacara.diarias.telas.configuracoes.AcoesDasConfiguracoes
import com.chacara.diarias.telas.configuracoes.TelaDeConfiguracoes
import com.chacara.diarias.telas.resumo.TelaDoResumoFinanceiro
import com.chacara.diarias.telas.tema.AgendamentoTheme
import com.chacara.diarias.telas.tema.PaletaClara
import com.chacara.diarias.telas.tema.PaletaEscura
import java.time.YearMonth
import org.junit.Assert.assertEquals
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
    }
}
