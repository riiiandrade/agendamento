package com.chacara.diarias.qualidade

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalisteniaDoDominioTest {
    private val verificador = VerificadorDeCalistenia(RegistroDeExcecoes(""))

    @Test
    fun dominioNaoTemViolacaoSemExcecao() {
        val arquivos = CodigoDoProjeto.arquivosDoDominio()
        val violacoes = VerificadorDeCalistenia(CodigoDoProjeto.registroDeExcecoes()).violacoesSemExcecao(arquivos)

        assertTrue("Nenhum arquivo de domínio encontrado.", arquivos.isNotEmpty())
        assertTrue(violacoes.joinToString("\n", "\n"), violacoes.isEmpty())
    }

    @Test
    fun acusaElse() = verificarRegras("fun f() {\n    if (a) b() else c()\n}", 2 to 2)

    @Test
    fun acusaGetESet() {
        verificarRegras("class A(private val b: B) {\n    private val c: C get() = b.c()\n}", 9 to 2)
        verificarRegras("fun getNome(): Nome = nome", 9 to 1)
    }

    @Test
    fun acusaMaisDeDuasVariaveisDeInstancia() {
        verificarRegras("class A(\n    private val b: B,\n    private val c: C,\n) {\n    private val d = D()\n}", 8 to 1)
        verificarRegras("class A(private val b: B, private val c: C, d: D) {\n    fun e() {\n        val f = 1\n    }\n}")
    }

    @Test
    fun acusaPropriedadeExposta() = verificarRegras("\ndata class A(val b: B)", 9 to 2)

    @Test
    fun acusaAbreviacao() = verificarRegras("fun calcular(qtdDias: Int) = 1", 6 to 1)

    @Test
    fun ignoraTextosEComentarios() = verificarRegras("// if else\nfun f() = \"else\"")

    @Test
    fun excecaoRegistradaCobreSoARegraEOArquivoDela() {
        val registro = RegistroDeExcecoes("## EXC-007\n- **Regra violada:** 2\n- **Arquivo e local:** `app/A.kt`\n")
        val codigo = "fun f() = if (a) b else getC() // EXC-007\nfun getC() = 1 // EXC-007"

        val restantes = VerificadorDeCalistenia(registro).violacoesSemExcecao(listOf(ArquivoDeCodigo("app/A.kt", codigo)))

        assertEquals(listOf(9 to 2), restantes.map { it.regra to it.linha })
    }

    private fun verificarRegras(codigo: String, vararg esperadas: Pair<Int, Int>) {
        val violacoes = verificador.violacoesSemExcecao(listOf(ArquivoDeCodigo("app/A.kt", codigo)))
        assertEquals(esperadas.toList(), violacoes.map { it.regra to it.linha })
    }
}
