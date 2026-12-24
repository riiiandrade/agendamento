package com.chacara.diarias.telas.configuracoes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.configuracoes.EstadoDasConfiguracoes
import com.chacara.diarias.regras.lembretes.NoDiaDaEntrada
import com.chacara.diarias.telas.tema.AgendamentoTheme
import com.chacara.diarias.telas.tema.PaletaClara
import com.chacara.diarias.telas.tema.PaletaEscura
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDeConfiguracoesTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeOpcoesEAcionaExportacaoDeBackup() {
        var exportou = false
        var salvouPrecos = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDeConfiguracoes(
                    estado = EstadoDasConfiguracoes(
                        antecedencia = NoDiaDaEntrada,
                        horasAntesTexto = "2",
                        bloqueioAoAbrir = true,
                        valorDiaDeSemanaTexto = "150,00",
                        valorFimDeSemanaTexto = "250,00",
                    ),
                    acoes = AcoesDasConfiguracoes(
                        aoSelecionarNoDiaDaEntrada = {},
                        aoSalvarHorasAntes = {},
                        aoAlternarBloqueioAoAbrir = {},
                        aoAtualizarValorDiaDeSemana = {},
                        aoAtualizarValorFimDeSemana = {},
                        aoSalvarTabelaDePrecos = { salvouPrecos = true },
                        aoExportarBackup = { exportou = true },
                    ),
                )
            }
        }

        regraCompose.onNodeWithText("No dia da entrada").assertIsDisplayed()
        regraCompose.onNodeWithText("Salvar preços").performClick()
        assertTrue(salvouPrecos)

        regraCompose.onNodeWithText("Exportar backup").performClick()
        assertTrue(exportou)
    }

    @Test
    fun telaDeConfiguracoesUsaFundoDoAppENaoTemDivisoresEntreSecoes() {
        val estiloClaro = estiloDasConfiguracoes(PaletaClara)
        assertEquals(PaletaClara.fundoTela, estiloClaro.fundo)
        assertFalse(estiloClaro.exibeDivisoresEntreSecoes)

        val estiloEscuro = estiloDasConfiguracoes(PaletaEscura)
        assertEquals(PaletaEscura.fundoTela, estiloEscuro.fundo)
        assertFalse(estiloEscuro.exibeDivisoresEntreSecoes)

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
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

        regraCompose.onNodeWithText("Lembretes").assertIsDisplayed()
        regraCompose.onNodeWithText("Tabela de preços").assertIsDisplayed()
        regraCompose.onNodeWithText("Acesso").assertIsDisplayed()
        regraCompose.onNodeWithText("Backup").assertIsDisplayed()
    }
}
