package com.chacara.diarias.telas.clientes

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chacara.diarias.estado.clientes.EstadoDoCadastroDeCliente
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.telas.tema.AgendamentoTheme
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
}
