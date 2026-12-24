package com.chacara.diarias.telas.navegacao

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.telas.componentes.AbaPrincipal
import com.chacara.diarias.telas.tema.AgendamentoTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TransicoesDeTelaTest {
    @get:Rule
    val regraCompose = createComposeRule()

    @Test
    fun escolheDesvanecer200msEntreAbasEDeslizar250msParaTelasSobrepostas() {
        val trocaDeAba = escolherTransicaoDeTela(
            origem = RotaDoApp.Calendario,
            destino = RotaDoApp.ListaDeClientes,
            voltando = false,
            reduzirAnimacoes = false,
        )
        assertEquals(TipoDeTransicaoDeTela.DESVANECER, trocaDeAba.tipo)
        assertEquals(200, trocaDeAba.duracaoEmMilissegundos)

        val abrirNovaReserva = escolherTransicaoDeTela(
            origem = RotaDoApp.Calendario,
            destino = RotaDoApp.FormularioDeReserva(),
            voltando = false,
            reduzirAnimacoes = false,
        )
        assertEquals(TipoDeTransicaoDeTela.DESLIZAR_AVANCAR, abrirNovaReserva.tipo)
        assertEquals(250, abrirNovaReserva.duracaoEmMilissegundos)

        val fecharEditarCliente = escolherTransicaoDeTela(
            origem = RotaDoApp.CadastroDeCliente(idDoCliente = IdDoCliente(1)),
            destino = RotaDoApp.ListaDeClientes,
            voltando = true,
            reduzirAnimacoes = false,
        )
        assertEquals(TipoDeTransicaoDeTela.DESLIZAR_VOLTAR, fecharEditarCliente.tipo)
        assertEquals(250, fecharEditarCliente.duracaoEmMilissegundos)
    }

    @Test
    fun usaTrocaInstantaneaQuandoReduzirAnimacoesEstaAtivo() {
        val instantanea = escolherTransicaoDeTela(
            origem = RotaDoApp.Calendario,
            destino = RotaDoApp.BloqueioDeDatas(),
            voltando = false,
            reduzirAnimacoes = true,
        )
        assertEquals(TipoDeTransicaoDeTela.INSTANTANEA, instantanea.tipo)
        assertEquals(0, instantanea.duracaoEmMilissegundos)
    }

    @Test
    fun transicaoAnimadaRenderizaConteudoAoTrocarDeAbaEAbrirSobreposta() {
        val navegador = NavegadorDoApp()

        regraCompose.setContent {
            AgendamentoTheme {
                ConteudoAnimadoDeRota(
                    rotaAtual = navegador.rotaAtual,
                    voltando = navegador.ultimaAcaoFoiVoltar,
                    reduzirAnimacoes = false,
                ) { rota ->
                    androidx.compose.material3.Text(text = rota.toString())
                }
            }
        }

        regraCompose.onNodeWithText(RotaDoApp.Calendario.toString()).assertIsDisplayed()

        regraCompose.runOnIdle { navegador.selecionarAba(AbaPrincipal.FINANCEIRO) }
        regraCompose.onNodeWithText(RotaDoApp.ResumoFinanceiro.toString()).assertIsDisplayed()

        val bloqueio = RotaDoApp.BloqueioDeDatas()
        regraCompose.runOnIdle { navegador.abrir(bloqueio) }
        regraCompose.onNodeWithText(bloqueio.toString()).assertIsDisplayed()
    }
}
