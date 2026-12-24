package com.chacara.diarias.telas.navegacao

import com.chacara.diarias.regras.clientes.IdDoCliente
import com.chacara.diarias.regras.reservas.IdDaReserva
import com.chacara.diarias.telas.componentes.AbaPrincipal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavegadorDoAppTest {

    @Test
    fun iniciaNoCalendarioENavegaEntreAbasEPilha() {
        val navegador = NavegadorDoApp()
        assertEquals(RotaDoApp.Calendario, navegador.rotaAtual)
        assertTrue(navegador.exibeBarraInferior())

        val dia = LocalDate.of(2027, 1, 23)
        navegador.abrir(RotaDoApp.DetalheDoDia(dia))
        assertEquals(RotaDoApp.DetalheDoDia(dia), navegador.rotaAtual)
        assertFalse(navegador.exibeBarraInferior())

        navegador.abrir(RotaDoApp.DetalheDaReserva(IdDaReserva(5)))
        assertTrue(navegador.voltar())
        assertEquals(RotaDoApp.DetalheDoDia(dia), navegador.rotaAtual)

        navegador.selecionarAba(AbaPrincipal.FINANCEIRO)
        assertEquals(RotaDoApp.ResumoFinanceiro, navegador.rotaAtual)
        assertTrue(navegador.exibeBarraInferior())

        navegador.selecionarAba(AbaPrincipal.CLIENTES)
        navegador.abrir(RotaDoApp.FichaDoCliente(IdDoCliente(2)))
        assertEquals(AbaPrincipal.CLIENTES, navegador.abaAtual)
    }

    @Test
    fun escolheTransicoesCorretasERespeitaReducaoDeAnimacoes() {
        val entreAbas = escolherTransicaoDeTela(
            origem = RotaDoApp.Calendario,
            destino = RotaDoApp.Configuracoes,
            voltando = false,
            reduzirAnimacoes = false,
        )
        assertEquals(TipoDeTransicaoDeTela.DESVANECER, entreAbas.tipo)
        assertEquals(200, entreAbas.duracaoEmMilissegundos)

        val abrirSobreposta = escolherTransicaoDeTela(
            origem = RotaDoApp.ListaDeClientes,
            destino = RotaDoApp.CadastroDeCliente(),
            voltando = false,
            reduzirAnimacoes = false,
        )
        assertEquals(TipoDeTransicaoDeTela.DESLIZAR_AVANCAR, abrirSobreposta.tipo)
        assertEquals(250, abrirSobreposta.duracaoEmMilissegundos)

        val voltarDeSobreposta = escolherTransicaoDeTela(
            origem = RotaDoApp.CadastroDeCliente(),
            destino = RotaDoApp.ListaDeClientes,
            voltando = true,
            reduzirAnimacoes = false,
        )
        assertEquals(TipoDeTransicaoDeTela.DESLIZAR_VOLTAR, voltarDeSobreposta.tipo)
        assertEquals(250, voltarDeSobreposta.duracaoEmMilissegundos)

        val reduzida = escolherTransicaoDeTela(
            origem = RotaDoApp.Calendario,
            destino = RotaDoApp.FormularioDeReserva(),
            voltando = false,
            reduzirAnimacoes = true,
        )
        assertEquals(TipoDeTransicaoDeTela.INSTANTANEA, reduzida.tipo)
        assertEquals(0, reduzida.duracaoEmMilissegundos)
    }
}
