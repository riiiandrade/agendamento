package com.chacara.diarias.telas.clientes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.clientes.EstadoDoCadastroDeCliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.telas.tema.AgendamentoTheme
import com.chacara.diarias.telas.tema.PaletaClara
import com.chacara.diarias.telas.tema.PaletaEscura
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TelaDeCadastroDeClienteTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun exibeCamposErroEAcionaSalvarECancelar() {
        var salvou = false
        var cancelou = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDeCadastroDeCliente(
                    estado = EstadoDoCadastroDeCliente(
                        nome = "Roberto Costa",
                        telefone = "(11) 98765-4321",
                        mensagemDeErro = "Telefone inválido.",
                    ),
                    aoAtualizarNome = {},
                    aoAtualizarTelefone = {},
                    aoAtualizarCpf = {},
                    aoSalvar = { salvou = true },
                    aoCancelar = { cancelou = true },
                )
            }
        }

        regraCompose.onNodeWithText("Roberto Costa").assertIsDisplayed()
        regraCompose.onNodeWithText("Telefone inválido.").assertIsDisplayed()
        regraCompose.onNodeWithText("Salvar").performClick()
        assertTrue(salvou)

        regraCompose.onNodeWithText("Cancelar").performClick()
        assertTrue(cancelou)
    }

    @Test
    fun exibeBotaoExcluirNaEdicaoEAcionaConfirmacao() {
        var solicitouExclusao = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDeCadastroDeCliente(
                    estado = EstadoDoCadastroDeCliente(
                        idEmEdicao = IdDoCliente(1),
                        nome = "Mariana Silva",
                        telefone = "(11) 98765-4321",
                    ),
                    aoAtualizarNome = {},
                    aoAtualizarTelefone = {},
                    aoAtualizarCpf = {},
                    aoSalvar = {},
                    aoCancelar = {},
                    aoSolicitarExclusao = { solicitouExclusao = true },
                )
            }
        }

        regraCompose.onNodeWithText("Excluir cliente").assertIsDisplayed().performClick()
        assertTrue(solicitouExclusao)
    }

    @Test
    fun exibeDialogoDeConfirmacaoAntesDeExcluir() {
        var confirmouExclusao = false

        regraCompose.setContent {
            AgendamentoTheme {
                TelaDeCadastroDeCliente(
                    estado = EstadoDoCadastroDeCliente(
                        idEmEdicao = IdDoCliente(1),
                        nome = "Mariana Silva",
                        telefone = "(11) 98765-4321",
                        exibindoConfirmacaoDeExclusao = true,
                    ),
                    aoAtualizarNome = {},
                    aoAtualizarTelefone = {},
                    aoAtualizarCpf = {},
                    aoSalvar = {},
                    aoCancelar = {},
                    aoConfirmarExclusao = { confirmouExclusao = true },
                )
            }
        }

        regraCompose.onNodeWithText("Tem certeza que deseja excluir este cliente?").assertIsDisplayed()
        regraCompose.onNodeWithText("Excluir").performClick()
        assertTrue(confirmouExclusao)
    }

    @Test
    fun exibeMensagemQuandoClienteTemReservasENaoPodeSerExcluido() {
        regraCompose.setContent {
            AgendamentoTheme {
                TelaDeCadastroDeCliente(
                    estado = EstadoDoCadastroDeCliente(
                        idEmEdicao = IdDoCliente(1),
                        nome = "Mariana Silva",
                        telefone = "(11) 98765-4321",
                        mensagemDeErro = "Este cliente tem reservas e não pode ser excluído",
                    ),
                    aoAtualizarNome = {},
                    aoAtualizarTelefone = {},
                    aoAtualizarCpf = {},
                    aoSalvar = {},
                    aoCancelar = {},
                )
            }
        }

        regraCompose
            .onNodeWithText("Este cliente tem reservas e não pode ser excluído")
            .assertIsDisplayed()
    }

    @Test
    fun barraSuperiorEAreaDeExclusaoUsamFundoDoAppNosTemasClaroEEscuro() {
        val estiloClaro = estiloDaEdicaoDeCliente(PaletaClara)
        assertEquals(PaletaClara.fundoTela, estiloClaro.fundoBarraSuperior)
        assertEquals(PaletaClara.fundoTela, estiloClaro.fundoAreaExclusao)
        assertEquals(PaletaClara.fundoTela, estiloClaro.fundoBarraInferior)
        assertEquals(PaletaClara.textoPrincipal, estiloClaro.conteudoBarraSuperior)

        val estiloEscuro = estiloDaEdicaoDeCliente(PaletaEscura)
        assertEquals(PaletaEscura.fundoTela, estiloEscuro.fundoBarraSuperior)
        assertEquals(PaletaEscura.fundoTela, estiloEscuro.fundoAreaExclusao)
        assertEquals(PaletaEscura.fundoTela, estiloEscuro.fundoBarraInferior)
        assertEquals(PaletaEscura.textoPrincipal, estiloEscuro.conteudoBarraSuperior)

        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = true) {
                TelaDeCadastroDeCliente(
                    estado = EstadoDoCadastroDeCliente(
                        idEmEdicao = IdDoCliente(1),
                        nome = "Mariana Silva",
                        telefone = "(11) 98765-4321",
                    ),
                    aoAtualizarNome = {},
                    aoAtualizarTelefone = {},
                    aoAtualizarCpf = {},
                    aoSalvar = {},
                    aoCancelar = {},
                )
            }
        }

        regraCompose.onNodeWithText("Editar cliente").assertIsDisplayed()
        regraCompose.onNodeWithText("Excluir cliente").assertIsDisplayed()
    }

    @Test
    fun novoClienteUsaFundoDoAppNaBarraSuperiorENaAreaDeBotoes() {
        regraCompose.setContent {
            AgendamentoTheme(temaEscuro = false) {
                TelaDeCadastroDeCliente(
                    estado = EstadoDoCadastroDeCliente(idEmEdicao = IdDoCliente.NOVO),
                    aoAtualizarNome = {},
                    aoAtualizarTelefone = {},
                    aoAtualizarCpf = {},
                    aoSalvar = {},
                    aoCancelar = {},
                )
            }
        }

        regraCompose.onNodeWithText("Novo cliente").assertIsDisplayed()
        regraCompose.onNodeWithText("Salvar").assertIsDisplayed()
    }
}
