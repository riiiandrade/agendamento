package com.chacara.diarias.telas.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.chacara.diarias.estado.resumo.EstadoDoResumoFinanceiro
import com.chacara.diarias.regras.resumo.ResumoDoMes
import com.chacara.diarias.regras.valores.Valor
import com.chacara.diarias.telas.resumo.TelaDoResumoFinanceiro
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TipografiaDoAppTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun valoresDeDestaqueUsamPlusJakartaSansNegritoERotulosUsamCorSecundaria() {
        var estiloValorDestaque: TextStyle? = null
        var estiloTituloTela: TextStyle? = null
        var estiloBotaoESecao: TextStyle? = null
        var estiloTextoCorrido: TextStyle? = null
        var estiloRotulo: TextStyle? = null
        var corSecundariaClara = Color.Unspecified

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                estiloValorDestaque = MaterialTheme.typography.headlineSmall
                estiloTituloTela = MaterialTheme.typography.titleLarge
                estiloBotaoESecao = MaterialTheme.typography.labelLarge
                estiloTextoCorrido = MaterialTheme.typography.bodyMedium
                estiloRotulo = MaterialTheme.typography.bodySmall
                corSecundariaClara = TemaDoApp.cores.textoSecundario

                TelaDoResumoFinanceiro(
                    estado = EstadoDoResumoFinanceiro(
                        mesAtual = YearMonth.of(2027, 1),
                        resumo = ResumoDoMes(
                            totalRecebido = Valor.deReais("4250"),
                            saldoAReceber = Valor.deReais("1150"),
                            diasAlugados = 18,
                            reservasSemInformacao = 0,
                        ),
                    ),
                    aoVoltarMes = {},
                    aoAvancarMes = {},
                    aoAbrirReserva = {},
                )
            }
        }

        assertEquals(FontePlusJakartaSans, estiloValorDestaque?.fontFamily)
        assertEquals(FontWeight.Bold, estiloValorDestaque?.fontWeight)
        assertEquals(FontePlusJakartaSans, estiloTituloTela?.fontFamily)
        assertEquals(FontWeight.SemiBold, estiloTituloTela?.fontWeight)
        assertEquals(FonteInter, estiloBotaoESecao?.fontFamily)
        assertEquals(FontWeight.SemiBold, estiloBotaoESecao?.fontWeight)
        assertEquals(FonteInter, estiloTextoCorrido?.fontFamily)
        assertEquals(FontWeight.Normal, estiloTextoCorrido?.fontWeight)
        assertEquals(FonteInter, estiloRotulo?.fontFamily)
        assertEquals(PaletaClara.textoSecundario, corSecundariaClara)
        assertEquals(PaletaClara.textoSecundario, estiloRotulo?.color)

        regraCompose.onNodeWithText("Total Recebido").assertIsDisplayed()
        regraCompose.onNodeWithText("R$ 4250,00").assertIsDisplayed()
    }

    @Test
    fun rotulosNoTemaEscuroUsamCorSecundariaDaPaletaEscura() {
        var estiloRotulo: TextStyle? = null

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                estiloRotulo = MaterialTheme.typography.bodySmall
            }
        }

        assertEquals(FonteInter, estiloRotulo?.fontFamily)
        assertEquals(PaletaEscura.textoSecundario, estiloRotulo?.color)
    }
}
