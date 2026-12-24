package com.chacara.diarias.telas.componentes

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.chacara.diarias.telas.tema.AgendamentoTheme
import com.chacara.diarias.telas.tema.PaletaClara
import com.chacara.diarias.telas.tema.PaletaEscura
import org.junit.Assert.assertEquals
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
        regraCompose.onNodeWithText("Calendário").assertIsNotSelected()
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
        regraCompose.onNodeWithText("Calendário").assertIsNotSelected()
        regraCompose.onNodeWithText("Clientes").assertIsNotSelected()
        regraCompose.onNodeWithText("Configurações").assertIsNotSelected()
    }
}
