package com.chacara.diarias.telas.componentes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.telas.tema.AgendamentoTheme
import com.chacara.diarias.telas.tema.PaletaClara
import com.chacara.diarias.telas.tema.PaletaEscura
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BarraInferiorDeNavegacaoTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun barraUsaFundoDoAppEDestacaApenasItemSelecionadoNoTemaClaro() {
        val estilo = estiloDaBarraInferior(PaletaClara)
        assertEquals(PaletaClara.fundoTela, estilo.fundo)
        assertEquals(PaletaClara.primariaSuave, estilo.destaqueSelecionado)
        assertEquals(PaletaClara.primaria, estilo.conteudoSelecionado)
        assertEquals(PaletaClara.textoSecundario, estilo.conteudoNaoSelecionado)

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                BarraInferiorDeNavegacao(
                    abaAtual = AbaPrincipal.CLIENTES,
                    aoSelecionarAba = {},
                )
            }
        }

        regraCompose.onNodeWithText("Clientes").assertIsSelected()
        regraCompose.onNodeWithText("Agendamentos").assertIsNotSelected()
        regraCompose.onNodeWithText("Financeiro").assertIsNotSelected()
        regraCompose.onNodeWithText("Configurações").assertIsNotSelected()
    }

    @Test
    fun barraUsaFundoDoAppEDestacaApenasItemSelecionadoNoTemaEscuro() {
        val estilo = estiloDaBarraInferior(PaletaEscura)
        assertEquals(PaletaEscura.fundoTela, estilo.fundo)
        assertEquals(PaletaEscura.primariaSuave, estilo.destaqueSelecionado)
        assertEquals(PaletaEscura.primaria, estilo.conteudoSelecionado)
        assertEquals(PaletaEscura.textoSecundario, estilo.conteudoNaoSelecionado)

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                BarraInferiorDeNavegacao(
                    abaAtual = AbaPrincipal.FINANCEIRO,
                    aoSelecionarAba = {},
                )
            }
        }

        regraCompose.onNodeWithText("Financeiro").assertIsSelected()
        regraCompose.onNodeWithText("Agendamentos").assertIsNotSelected()
        regraCompose.onNodeWithText("Clientes").assertIsNotSelected()
        regraCompose.onNodeWithText("Configurações").assertIsNotSelected()
    }

    @Test
    fun capsulaFlutuaParaNovaAbaSemEfeitoDeToqueERespeitaReducaoDeAnimacoes() {
        val normal = configuracaoDaCapsula(reduzirAnimacoes = false)
        assertTrue(normal.animada)
        assertEquals(250, normal.duracaoDeslizeMs)
        assertFalse(normal.exibirOndaDeToque)

        val reduzida = configuracaoDaCapsula(reduzirAnimacoes = true)
        assertFalse(reduzida.animada)
        assertEquals(0, reduzida.duracaoDeslizeMs)
        assertFalse(reduzida.exibirOndaDeToque)

        var abaAtual by mutableStateOf(AbaPrincipal.CALENDARIO)
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                BarraInferiorDeNavegacao(
                    abaAtual = abaAtual,
                    aoSelecionarAba = { abaAtual = it },
                    reduzirAnimacoes = false,
                )
            }
        }

        val posicaoInicial = regraCompose.onNodeWithTag("capsula_aba_selecionada").getUnclippedBoundsInRoot()
        regraCompose.onNodeWithText("Financeiro").performClick()
        regraCompose.waitForIdle()

        val posicaoNova = regraCompose.onNodeWithTag("capsula_aba_selecionada").getUnclippedBoundsInRoot()
        assertTrue(posicaoNova.left > posicaoInicial.left)
        regraCompose.onNodeWithText("Financeiro").assertIsSelected()
        regraCompose.onNodeWithText("Agendamentos").assertIsNotSelected()
        assertEquals(PaletaEscura.fundoTela, estiloDaBarraInferior(PaletaEscura).fundo)
    }

    @Test
    fun tocarEmAgendamentosDisparaQuedaDaFolhaEMudaNumeroApenasQuandoODiaMuda() {
        val ativa = especificacaoDeTrocaDeFolha(reduzirAnimacoes = false)
        assertTrue(ativa.ativa)
        assertEquals(90f, ativa.anguloFinalGraus)
        assertEquals(250, ativa.duracaoMs)

        val reduzida = especificacaoDeTrocaDeFolha(reduzirAnimacoes = true)
        assertFalse(reduzida.ativa)
        assertEquals(0, reduzida.duracaoMs)

        var diaAtualDoAparelho = 24
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                BarraInferiorDeNavegacao(
                    abaAtual = AbaPrincipal.CALENDARIO,
                    aoSelecionarAba = {},
                    reduzirAnimacoes = false,
                    obterDiaAtual = { diaAtualDoAparelho },
                )
            }
        }

        val textoAntes = regraCompose.onNodeWithText("Agendamentos").getUnclippedBoundsInRoot()
        val capsulaAntes = regraCompose.onNodeWithTag("capsula_aba_selecionada").getUnclippedBoundsInRoot()
        regraCompose.onNodeWithTag("numero_folha_agendamentos", useUnmergedTree = true).assertTextEquals("24")

        regraCompose.onNodeWithText("Agendamentos").performClick()
        regraCompose.waitForIdle()

        val textoDepois = regraCompose.onNodeWithText("Agendamentos").getUnclippedBoundsInRoot()
        val capsulaDepois = regraCompose.onNodeWithTag("capsula_aba_selecionada").getUnclippedBoundsInRoot()
        assertEquals(textoAntes, textoDepois)
        assertEquals(capsulaAntes, capsulaDepois)
        regraCompose.onNodeWithTag("numero_folha_agendamentos", useUnmergedTree = true).assertTextEquals("24")

        diaAtualDoAparelho = 25
        regraCompose.onNodeWithText("Agendamentos").performClick()
        regraCompose.waitForIdle()

        regraCompose.onNodeWithTag("numero_folha_agendamentos", useUnmergedTree = true).assertTextEquals("25")
    }

    @Test
    fun tocarEmClientesDisparaPulinhoSemMoverTextoOuCapsula() {
        val ativa = especificacaoDePulinho(reduzirAnimacoes = false)
        assertTrue(ativa.ativa)
        assertEquals(4f, ativa.alturaDp)
        assertEquals(250, ativa.duracaoMs)

        val reduzida = especificacaoDePulinho(reduzirAnimacoes = true)
        assertFalse(reduzida.ativa)
        assertEquals(0, reduzida.duracaoMs)

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                BarraInferiorDeNavegacao(
                    abaAtual = AbaPrincipal.CLIENTES,
                    aoSelecionarAba = {},
                    reduzirAnimacoes = false,
                )
            }
        }

        val textoAntes = regraCompose.onNodeWithText("Clientes").getUnclippedBoundsInRoot()
        val capsulaAntes = regraCompose.onNodeWithTag("capsula_aba_selecionada").getUnclippedBoundsInRoot()

        regraCompose.onNodeWithText("Clientes").performClick()
        regraCompose.waitForIdle()

        val textoDepois = regraCompose.onNodeWithText("Clientes").getUnclippedBoundsInRoot()
        val capsulaDepois = regraCompose.onNodeWithTag("capsula_aba_selecionada").getUnclippedBoundsInRoot()
        assertEquals(textoAntes, textoDepois)
        assertEquals(capsulaAntes, capsulaDepois)
    }

    @Test
    fun tocarEmFinanceiroDisparaBarrasEmSequenciaSemMoverTextoOuCapsula() {
        val ativa = especificacaoDeBarrasFinanceiro(reduzirAnimacoes = false)
        assertTrue(ativa.ativa)
        assertEquals(120, ativa.atrasoEntreBarrasMs)
        assertEquals(250, ativa.duracaoPorBarraMs)

        val reduzida = especificacaoDeBarrasFinanceiro(reduzirAnimacoes = true)
        assertFalse(reduzida.ativa)
        assertEquals(0, reduzida.duracaoPorBarraMs)

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                BarraInferiorDeNavegacao(
                    abaAtual = AbaPrincipal.FINANCEIRO,
                    aoSelecionarAba = {},
                    reduzirAnimacoes = false,
                )
            }
        }

        val textoAntes = regraCompose.onNodeWithText("Financeiro").getUnclippedBoundsInRoot()
        val capsulaAntes = regraCompose.onNodeWithTag("capsula_aba_selecionada").getUnclippedBoundsInRoot()

        regraCompose.onNodeWithText("Financeiro").performClick()
        regraCompose.waitForIdle()

        val textoDepois = regraCompose.onNodeWithText("Financeiro").getUnclippedBoundsInRoot()
        val capsulaDepois = regraCompose.onNodeWithTag("capsula_aba_selecionada").getUnclippedBoundsInRoot()
        assertEquals(textoAntes, textoDepois)
        assertEquals(capsulaAntes, capsulaDepois)
    }

    @Test
    fun tocarEmConfiguracoesDisparaVoltaDaEngrenagemSemMoverTextoOuCapsula() {
        val ativa = especificacaoDeGiroEngrenagem(reduzirAnimacoes = false)
        assertTrue(ativa.ativa)
        assertEquals(360f, ativa.anguloTotalGraus)
        assertEquals(400, ativa.duracaoMs)

        val reduzida = especificacaoDeGiroEngrenagem(reduzirAnimacoes = true)
        assertFalse(reduzida.ativa)
        assertEquals(0, reduzida.duracaoMs)

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                BarraInferiorDeNavegacao(
                    abaAtual = AbaPrincipal.CONFIGURACOES,
                    aoSelecionarAba = {},
                    reduzirAnimacoes = false,
                )
            }
        }

        val textoAntes = regraCompose.onNodeWithText("Configurações").getUnclippedBoundsInRoot()
        val capsulaAntes = regraCompose.onNodeWithTag("capsula_aba_selecionada").getUnclippedBoundsInRoot()

        regraCompose.onNodeWithText("Configurações").performClick()
        regraCompose.waitForIdle()

        val textoDepois = regraCompose.onNodeWithText("Configurações").getUnclippedBoundsInRoot()
        val capsulaDepois = regraCompose.onNodeWithTag("capsula_aba_selecionada").getUnclippedBoundsInRoot()
        assertEquals(textoAntes, textoDepois)
        assertEquals(capsulaAntes, capsulaDepois)
    }
}
