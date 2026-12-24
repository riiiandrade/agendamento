package com.chacara.diarias.telas.configuracoes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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

    @Test
    fun exibeBotaoImportarAoLadoDeExportarESoImportaAposConfirmacao() {
        var solicitouArquivo = false
        var confirmouImportacao = false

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
                        aoImportarBackup = { solicitouArquivo = true },
                        aoConfirmarImportacao = { confirmouImportacao = true },
                    ),
                )
            }
        }

        regraCompose.onNodeWithText("Exportar backup").assertIsDisplayed()
        regraCompose.onNodeWithText("Importar backup").assertIsDisplayed().performClick()
        assertTrue(solicitouArquivo)
        assertFalse(confirmouImportacao)
    }

    @Test
    fun exibeAvisoDeConfirmacaoAntesDeSubstituirDadosNaImportacao() {
        var confirmouImportacao = false

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                TelaDeConfiguracoes(
                    estado = EstadoDasConfiguracoes(exibindoConfirmacaoDeImportacao = true),
                    acoes = AcoesDasConfiguracoes(
                        aoSelecionarNoDiaDaEntrada = {},
                        aoSalvarHorasAntes = {},
                        aoAlternarBloqueioAoAbrir = {},
                        aoAtualizarValorDiaDeSemana = {},
                        aoAtualizarValorFimDeSemana = {},
                        aoSalvarTabelaDePrecos = {},
                        aoExportarBackup = {},
                        aoConfirmarImportacao = { confirmouImportacao = true },
                    ),
                )
            }
        }

        regraCompose
            .onNodeWithText(
                "Os clientes, os agendamentos, os pagamentos e as configurações atuais serão substituídos pelos do arquivo.",
                substring = true,
            )
            .assertIsDisplayed()
        assertFalse(confirmouImportacao)

        regraCompose.onNodeWithText("Confirmar").performClick()
        assertTrue(confirmouImportacao)
    }

    @Test
    fun rotulosFicamAcimaDosCamposEBlocoDePrecosAgrupaCamposEBotao() {
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                TelaDeConfiguracoes(
                    estado = EstadoDasConfiguracoes(
                        horasAntesTexto = "2",
                        valorDiaDeSemanaTexto = "150,00",
                        valorFimDeSemanaTexto = "250,00",
                    ),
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

        val rotuloHoras = regraCompose.onNodeWithText("Horas antes").getUnclippedBoundsInRoot()
        val campoHoras = regraCompose.onNodeWithTag("campo_horas_antes").getUnclippedBoundsInRoot()
        assertTrue(rotuloHoras.bottom <= campoHoras.top)

        val rotuloSemana = regraCompose.onNodeWithText("Dia de semana (R$)").getUnclippedBoundsInRoot()
        val campoSemana = regraCompose.onNodeWithTag("campo_dia_de_semana").getUnclippedBoundsInRoot()
        assertTrue(rotuloSemana.bottom <= campoSemana.top)

        val rotuloFimDeSemana = regraCompose.onNodeWithText("Fim de semana (R$)").getUnclippedBoundsInRoot()
        val campoFimDeSemana = regraCompose.onNodeWithTag("campo_fim_de_semana").getUnclippedBoundsInRoot()
        assertTrue(rotuloFimDeSemana.bottom <= campoFimDeSemana.top)

        val dentroDoBloco = hasAnyAncestor(hasTestTag("bloco_tabela_de_precos"))
        regraCompose.onNodeWithTag("bloco_tabela_de_precos").assertIsDisplayed()
        regraCompose.onNode(hasText("Tabela de preços") and dentroDoBloco).assertIsDisplayed()
        regraCompose.onNode(hasText("Dia de semana (R$)") and dentroDoBloco).assertIsDisplayed()
        regraCompose.onNode(hasText("Fim de semana (R$)") and dentroDoBloco).assertIsDisplayed()
        regraCompose.onNode(hasText("Salvar preços") and dentroDoBloco).assertIsDisplayed()
    }

    @Test
    fun exibeMensagemPadraoDoWhatsAppSalvaEValidaCampoVazio() {
        var salvouMensagem = false

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                TelaDeConfiguracoes(
                    estado = EstadoDasConfiguracoes(
                        mensagemPadraoWhatsApp = "Olá {nome}, sua reserva é de {entrada} até {saida}.",
                        erroMensagemWhatsApp = "Escreva uma mensagem antes de salvar.",
                    ),
                    acoes = AcoesDasConfiguracoes(
                        aoSelecionarNoDiaDaEntrada = {},
                        aoSalvarHorasAntes = {},
                        aoAlternarBloqueioAoAbrir = {},
                        aoAtualizarValorDiaDeSemana = {},
                        aoAtualizarValorFimDeSemana = {},
                        aoSalvarTabelaDePrecos = {},
                        aoExportarBackup = {},
                        aoSalvarMensagemWhatsApp = { salvouMensagem = true },
                    ),
                )
            }
        }

        regraCompose.onNodeWithText("Mensagem do WhatsApp").assertIsDisplayed()
        regraCompose.onNodeWithText("Olá {nome}, sua reserva é de {entrada} até {saida}.").assertIsDisplayed()
        regraCompose
            .onNodeWithText("Use {nome}, {entrada} e {saida} para preencher com os dados da reserva.")
            .assertIsDisplayed()
        regraCompose.onNodeWithText("Escreva uma mensagem antes de salvar.").assertIsDisplayed()
        regraCompose.onNodeWithText("Salvar mensagem").performClick()
        assertTrue(salvouMensagem)
    }
}
