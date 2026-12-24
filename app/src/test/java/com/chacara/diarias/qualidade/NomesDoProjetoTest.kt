package com.chacara.diarias.qualidade

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NomesDoProjetoTest {
    @Test
    fun todosOsNomesSeguemAConvencao() {
        val arquivos = CodigoDoProjeto.arquivos()
        val violacoes = VerificadorDeNomes().violacoes(arquivos)

        assertTrue("Nenhum arquivo encontrado.", arquivos.isNotEmpty())
        assertTrue(violacoes.joinToString("\n", "\n"), violacoes.isEmpty())
    }

    @Test
    fun acusaNomesErrados() {
        verificarNomes("class reserva", "reserva")
        verificarNomes("fun Calcular() = 1", "Calcular")
        verificarNomes("fun calcular_valor() = 1", "calcular_valor")
        verificarNomes("fun `calcular-valor`() = 1", "`calcular-valor`")
        verificarNomes("val ValorTotal = 1", "ValorTotal")
        verificarNomes("val valor_total = 1", "valor_total")
        verificarNomes("const val textoPadrao = 1", "textoPadrao")
        verificarNomes("fun somar(vlrTotal: Int) = 1", "vlrTotal")
    }

    @Test
    fun aceitaNomesCertos() {
        verificarNomes("class Reserva")
        verificarNomes("fun Valor.calcularValorTotal(dia: Int) = 1")
        verificarNomes("private const val TEXTO_PADRAO = 1")
        verificarNomes("val resultado = valorDoCliente")
        verificarNomes("companion object {")
    }

    @Test
    fun excecaoDoComposeValeSoParaComposableETelas() {
        val pastaDeTelas = "app/src/main/java/com/chacara/diarias/telas/Tela.kt"

        verificarNomes("@Composable\nprivate fun TelaInicial() {}", caminho = pastaDeTelas)
        verificarNomes("val AzulClaro = 1", caminho = pastaDeTelas)
        verificarNomes("fun TelaInicial() {}", "TelaInicial", caminho = pastaDeTelas)
        verificarNomes("val AzulClaro = 1", "AzulClaro")
    }

    private fun verificarNomes(codigo: String, vararg errados: String, caminho: String = "app/A.kt") {
        val violacoes = VerificadorDeNomes().violacoes(listOf(ArquivoDeCodigo(caminho, codigo)))
        assertEquals(errados.map { "nome fora da convenção: \"$it\"" }, violacoes.map { it.descricao })
    }
}
